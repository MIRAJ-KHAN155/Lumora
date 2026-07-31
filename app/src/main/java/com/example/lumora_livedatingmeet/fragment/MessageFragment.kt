package com.example.lumora_livedatingmeet.fragment

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lumora_livedatingmeet.adapter.ChatListAdapter
import com.example.lumora_livedatingmeet.data.ChatPreview
import com.example.lumora_livedatingmeet.data.UserModel
import com.example.lumora_livedatingmeet.databinding.FragmentMessageBinding
import com.example.lumora_livedatingmeet.other.ChatActivity
import com.example.lumora_livedatingmeet.other.ChatUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener


class MessageFragment : Fragment() {

    private var _binding: FragmentMessageBinding? = null
    private val binding get() = _binding!!

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseDatabase
    private lateinit var adapter: ChatListAdapter

    private val allPreviews = mutableMapOf<String, ChatPreview>()
    private  var connectionsListener: ValueEventListener? = null
    private val chatListeners = mutableMapOf<String, ValueEventListener>()
    private  val statusListeners = mutableMapOf<String, ValueEventListener>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMessageBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        db = FirebaseDatabase.getInstance()

        adapter = ChatListAdapter { chat ->
            startActivity(Intent(requireContext(), ChatActivity::class.java).apply {
                putExtra("OTHER_UID", chat.otherUser.uid)
                putExtra("OTHER_NAME", chat.otherUser.name)
                putExtra("OTHER_IMAGE", chat.otherUser.profileImage)
            })
        }
        binding.tvMessageList.layoutManager = LinearLayoutManager(requireContext())
        binding.tvMessageList.adapter = adapter

      binding.etSearch.addTextChangedListener(object : TextWatcher {
          override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

          override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
              val q = s.toString().trim().lowercase()
              val filtered = if (q.isEmpty()) {
                  allPreviews.values.toList()
              }else {
                  allPreviews.values.filter {
                      it.otherUser.name?.lowercase()?.contains(q) == true
                  }
              }
              adapter.updateList(filtered)
              updateEmptyState(filtered.isEmpty())
          }
          override fun afterTextChanged(s: Editable?) {}
      })
        loadConnections()
    }

    private fun loadConnections(){
        val myUid = auth.currentUser?.uid ?: return

        connectionsListener = object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                if (!isAdded || _binding == null) return
                val uids = snap.children.mapNotNull { it.key }.toSet()

                if (uids.isEmpty()) {
                    allPreviews.clear()
                    adapter.updateList(emptyList())
                    updateEmptyState(true)
                    return
                }
                uids.forEach { uid ->
                    if (!chatListeners.containsKey(uid)) attachChatListener(myUid, uid)
                    if (!statusListeners.containsKey(uid)) attachStatusListener(uid)
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        db.getReference("connections").child(myUid)
            .addValueEventListener(connectionsListener!!)
    }

    private fun attachChatListener(myUid: String, otherUid: String) {
        val chatId = ChatUtils.getChatId(myUid, otherUid)

        val listener = object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                if (!isAdded || _binding == null) return

                db.getReference("users").child(otherUid).get().addOnSuccessListener { userSnap ->
                    if (!isAdded || _binding == null) return@addOnSuccessListener

                    val user = userSnap.getValue(UserModel::class.java)?.copy(uid = otherUid)
                        ?: UserModel(uid = otherUid, name = "Unknown")

                    val lastMsg = snap.child("lastMessage").getValue(String::class.java) ?: ""
                    val lastType = snap.child("lastMessageType").getValue(String::class.java) ?: "text"
                    val lastTs = snap.child("lastTimestamp").getValue(Long::class.java) ?: 0L

                    val unread = snap.child("messages").children.count {
                        it.child("receiverId").getValue(String::class.java) == myUid &&
                                it.child("seen").getValue(Boolean::class.java) == false
                    }

                    val isOnline = allPreviews[otherUid]?.isOnline ?: (user.status == "Online")

                    allPreviews[otherUid] = ChatPreview(
                        chatId = chatId,
                        otherUser = user,
                        lastMessage = lastMsg,
                        lastMessageType = lastType,
                        timestamp = lastTs,
                        unreadCount = unread,
                        isOnline = isOnline
                    )
                    refreshList()
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        }

        db.getReference("chats").child(chatId).addValueEventListener(listener)
        chatListeners[otherUid] = listener
    }

    private fun attachStatusListener(otherUid: String) {
        val listener = object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                if (!isAdded || _binding == null) return
                val isOnline = snap.getValue(String::class.java) == "Online"
                allPreviews[otherUid]?.let {
                    allPreviews[otherUid] = it.copy(isOnline = isOnline)
                    refreshList()
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        db.getReference("users").child(otherUid).child("status").addValueEventListener(listener)
        statusListeners[otherUid] = listener
    }

    private fun refreshList() {
        val list = allPreviews.values.toList()
        val q = binding.etSearch.text.toString().trim().lowercase()
        val filtered = if (q.isEmpty()) list
        else list.filter { it.otherUser.name?.lowercase()?.contains(q) == true }
        adapter.updateList(filtered)
        updateEmptyState(filtered.isEmpty())
    }

    private fun updateEmptyState(empty: Boolean) {
        if (_binding == null || !isAdded) return
        binding.layoutEmptyChat.visibility = if (empty) View.VISIBLE else View.GONE
        binding.tvMessageList.visibility = if (empty) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        val myUid = auth.currentUser?.uid
        connectionsListener?.let {
            if (myUid != null) db.getReference("connections").child(myUid).removeEventListener(it)
        }
        chatListeners.forEach { (uid, l) ->
            if (myUid != null) db.getReference("chats").child(ChatUtils.getChatId(myUid, uid)).removeEventListener(l)
        }
        statusListeners.forEach { (uid, l) ->
            db.getReference("users").child(uid).child("status").removeEventListener(l)
        }
        _binding = null
    }
}