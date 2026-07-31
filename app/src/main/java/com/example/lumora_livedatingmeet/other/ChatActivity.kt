package com.example.lumora_livedatingmeet.other

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lumora_livedatingmeet.adapter.MessageAdapter
import com.example.lumora_livedatingmeet.data.Message
import com.example.lumora_livedatingmeet.databinding.ActivityChatBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseDatabase
    private lateinit var adapter: MessageAdapter

    private var otherUid = ""
    private var chatId = ""
    private var msgListener: ValueEventListener? = null
    private var statusListener: ValueEventListener? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri!= null) sendImage(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseDatabase.getInstance()

        otherUid = intent.getStringExtra("OTHER_UID")?: run { finish(); return }
        val otherName = intent.getStringExtra("OTHER_NAME")?: "User"
        val otherImage = intent.getStringExtra("OTHER_IMAGE")?: ""

        val myUid = auth.currentUser?.uid?: run { finish(); return }
        chatId = ChatUtils.getChatId(myUid, otherUid)

        binding.tvToolbarTitle.text = otherName
        ChatUtils.decodeBase64ToBitmap(otherImage)?.let { binding.ivOtherProfile.setImageBitmap(it) }

        adapter = MessageAdapter(myUid)
        binding.rvMessages.layoutManager = LinearLayoutManager(this).apply { stackFromEnd = true }
        binding.rvMessages.adapter = adapter

        binding.backButton.setOnClickListener { finish() }
        binding.btnSend.setOnClickListener { sendText() }

        binding.btnAttach.setOnClickListener {
            pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        binding.btnVideoCall.setOnClickListener {
            startCall(isVideo = true)
        }
        binding.btnVoiceCall.setOnClickListener {
            startCall(isVideo = false)
        }

        listenMessage()
        listenStatus()

        binding.rvMessages.addOnLayoutChangeListener { _, _, _, _, bottom, _, _, _, oldBottom ->
            if (bottom < oldBottom) {
                binding.etMessage.postDelayed({
                    if (adapter.itemCount > 0) {
                        binding.rvMessages.smoothScrollToPosition(adapter.itemCount - 1)
                    }
                }, 100)
            }
        }

        adapter.onLongClick = { msg ->
            showMessageOptions(msg)
        }
    }

    private fun sendText() {
        val text = binding.etMessage.text.toString().trim()
        if (text.isEmpty()) return
        val myUid = auth.currentUser?.uid?: return

        val ref = db.getReference("chats").child(chatId).child("message").push()
        val msg = Message(
            messageId = ref.key,
            senderId = myUid,
            receiverId = otherUid,
            type = "text",
            text = text,
            timestamp = System.currentTimeMillis(),
            seen = false
        )
        saveMessage(ref, msg, text, "text")
        binding.etMessage.setText("")
    }

    private fun sendImage(uri: Uri) {
        val myUid = auth.currentUser?.uid?: return
        val base64 = ChatUtils.encodeImageToBase64(this, uri, 600, 60)
        if (base64.isEmpty()) {
            Toast.makeText(this, "Image failed", Toast.LENGTH_LONG).show()
            return
        }
        val ref = db.getReference("chats").child(chatId).child("message").push()
        val msg = Message(
            messageId = ref.key,
            senderId = myUid,
            receiverId = otherUid,
            type = "image",
            imageBase64 = base64,
            timestamp = System.currentTimeMillis(),
            seen = false
        )
        saveMessage(ref, msg, "photo", "image")
    }

    private fun saveMessage(ref: DatabaseReference, msg: Message, preview: String, type: String) {
        ref.setValue(msg)
        val chatRef = db.getReference("chats").child(chatId)
        chatRef.child("lastMessage").setValue(preview)
        chatRef.child("lastMessageType").setValue(type)
        chatRef.child("lastTimestamp").setValue(ServerValue.TIMESTAMP)
    }

    private fun listenMessage() {
        msgListener = object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                val myUid = auth.currentUser?.uid?: return
                val msgs = snap.children.mapNotNull {
                    it.getValue(Message::class.java)?.let { msg ->
                        // deletedFor chack
                        if (msg.deletedFor?.get(myUid) == true) null else msg
                    }
                }
                adapter.setMessage(msgs)
                if (msgs.isNotEmpty()) binding.rvMessages.scrollToPosition(msgs.size - 1)
                markSeen()
            }
            override fun onCancelled(e: DatabaseError) {}
        }
        db.getReference("chats").child(chatId).child("message")
            .addValueEventListener(msgListener!!)
    }

    private fun listenStatus() {
        statusListener = object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                val status = snap.getValue(String::class.java)?: "Offline"
                binding.tvOtherStatus.text = status
                binding.tvOtherStatus.setTextColor(
                    if (status == "Online")
                        android.graphics.Color.parseColor("#4CAF50")
                    else
                        android.graphics.Color.parseColor("#AAAAAA")
                )
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        db.getReference("users").child(otherUid).child("status")
            .addValueEventListener(statusListener!!)
    }

    private fun markSeen() {
        val myUid = auth.currentUser?.uid?: return
        db.getReference("chats").child(chatId).child("message")
            .get().addOnSuccessListener { snap ->
                snap.children.forEach { child ->
                    if (child.child("receiverId").getValue(String::class.java) == myUid &&
                        child.child("seen").getValue(Boolean::class.java) == false
                    ) {
                        child.ref.child("seen").setValue(true)
                    }
                }
            }
    }

    private fun showMessageOptions(msg: Message) {
        val myUid = auth.currentUser?.uid?: return
        val isMyMessage = msg.senderId == myUid

        val opts = mutableListOf("👍 Like", "❤️ Love", "😂 Haha", "😢 Sad", "😮 Wow", "😡 Angry")
        opts.add("I Info")
        if (isMyMessage) {
            opts.add("🗑 Delete for Everyone")
        } else {
            opts.add("🗑 Delete for Me")
        }

        AlertDialog.Builder(this).setItems(opts.toTypedArray()) { _, i ->
            when (opts[i]) {
                "👍 Like" -> addReaction(msg, "Like")
                "❤️ Love" -> addReaction(msg, "Love")
                "😂 Haha" -> addReaction(msg, "Haha")
                "😢 Sad" -> addReaction(msg, "Sad")
                "😮 Wow" -> addReaction(msg, "Wow")
                "😡 Angry" -> addReaction(msg, "Angry")
                "I Info" -> showInfo(msg)
                "🗑 Delete for Everyone" -> deleteEveryone(msg)
                "🗑 Delete for Me" -> deleteForMe(msg)
            }
        }.show()
    }

    private fun addReaction(msg: Message, reaction: String) {
        val myUid = auth.currentUser?.uid?: return
        val msgRef = db.getReference("chats")
            .child(chatId)
            .child("message")
            .child(msg.messageId?: return)

        val currentReaction = msg.reactions?.get(myUid)
        if (currentReaction == reaction) {
            msgRef.child("reactions").child(myUid).removeValue()
        } else {
            msgRef.child("reactions").child(myUid).setValue(reaction)
        }
    }

    private fun showInfo(msg: Message) {
        val timeFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val sentTime = timeFormat.format(Date(msg.timestamp ?: 0))
        val seenStatus = if (msg.seen == true) "Seen" else "Delivered"

        AlertDialog.Builder(this)
            .setTitle("Message Info")
            .setMessage("Type: ${msg.type}\nSent: $sentTime\nStatus: $seenStatus")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun deleteEveryone(msg: Message) {
        val msgRef = db.getReference("chats")
            .child(chatId)
            .child("message")
            .child(msg.messageId!!)

        msgRef.removeValue().addOnSuccessListener {
            val chatRef = db.getReference("chats").child(chatId)
            chatRef.child("lastMessage").setValue("This message was deleted")
            chatRef.child("lastMessageType").setValue("text")
            chatRef.child("lastTimestamp").setValue(ServerValue.TIMESTAMP)
            Toast.makeText(this, "Deleted for everyone", Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteForMe(msg: Message) {
        val myUid = auth.currentUser?.uid?: return
        val msgRef = db.getReference("chats")
            .child(chatId)
            .child("message")
            .child(msg.messageId!!)

        msgRef.child("deletedFor").child(myUid).setValue(true)
        Toast.makeText(this, "Deleted for you", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        msgListener?.let {
            db.getReference("chats").child(chatId).child("message").removeEventListener(it)
        }
        statusListener?.let {
            db.getReference("users").child(otherUid).child("status").removeEventListener(it)
        }
    }

    private fun startCall(isVideo: Boolean) {
        val myUid = auth.currentUser?.uid ?: return
        val callId = ChatUtils.getChatId(myUid, otherUid)

        val callData = mapOf(
            "callId" to callId,
            "callerId" to myUid,
            "receiverId" to otherUid,
            "type" to if (isVideo) "video" else "voice",
            "status" to "ringing",
            "timestamp" to System.currentTimeMillis()
        )

        // Firebase-এ call data সেভ করো (receiver সেখান থেকে pick করবে)
        db.getReference("calls").child(myUid).child(otherUid).setValue(callData)
        db.getReference("calls").child(otherUid).child(myUid).setValue(callData)

        startActivity(Intent(this, CallActivity::class.java).apply {
            putExtra("CALL_ID", callId)
            putExtra("OTHER_UID", otherUid)
            putExtra("OTHER_NAME", binding.tvToolbarTitle.text.toString())
            putExtra("OTHER_IMAGE", intent.getStringExtra("OTHER_IMAGE") ?: "")
            putExtra("IS_VIDEO", isVideo)
            putExtra("IS_INCOMING", false)
        })
    }
}