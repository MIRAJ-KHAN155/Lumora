package com.example.lumora_livedatingmeet.adapter

import java.util.Calendar
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lumora_livedatingmeet.data.ChatPreview
import com.example.lumora_livedatingmeet.databinding.ItemChatBinding
import com.example.lumora_livedatingmeet.other.ChatUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatListAdapter(
    private  val onClick: (ChatPreview) -> Unit
) : RecyclerView.Adapter<ChatListAdapter.ViewHolder>() {

    private val chats = mutableListOf<ChatPreview>()
    inner class ViewHolder(val binding: ItemChatBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemChatBinding.inflate(LayoutInflater.from(parent.context),parent,false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val chat = chats[position]
        val b = holder.binding

        b.tvUserName.text = chat.otherUser.name ?: "Unknown"
        b.tvLastMessage.text = if (chat.lastMessageType == "image") "photo" else chat.lastMessage
        b.tvTimeAgo.text = formatTime(chat.timestamp)

        if (chat.unreadCount > 0 ) {
            b.tvMessageCount.visibility = View.VISIBLE
            b.tvMessageCount.text = if (chat.unreadCount > 99 ) "99+" else chat.unreadCount.toString()
        }else{
            b.tvMessageCount.visibility = View.GONE
        }
        b.viewActiveStatus.visibility = if (chat.isOnline) View.VISIBLE else View.GONE

        val bitmap = ChatUtils.decodeBase64ToBitmap(chat.otherUser.profileImage)
        if (bitmap != null) b.profileImage.setImageBitmap(bitmap)
        else b.profileImage.setImageResource(com.example.lumora_livedatingmeet.R.drawable.profileview)

        b.root.setOnClickListener { onClick(chat) }
    }
    fun updateList(newChats: List<ChatPreview>) {
        chats.clear()
        chats.addAll(newChats.sortedByDescending { it.timestamp })
        notifyDataSetChanged()
    }
    private fun formatTime(timestamp: Long): String {
        if (timestamp == 0L) return ""
        val msgCal = Calendar.getInstance().apply { timeInMillis = timestamp }
        val today = Calendar.getInstance()
        return if (msgCal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) &&
            msgCal.get(Calendar.YEAR) == today.get(Calendar.YEAR)
            ){
            SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(timestamp))
        }else {
            SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(timestamp))
        }
    }

    override fun getItemCount() = chats.size
}