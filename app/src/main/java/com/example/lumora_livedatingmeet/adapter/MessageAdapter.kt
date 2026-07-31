package com.example.lumora_livedatingmeet.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lumora_livedatingmeet.data.Message // <-- FIX: এটা হতে হবে, Notification না
import com.example.lumora_livedatingmeet.databinding.ItemMessageBinding
import com.example.lumora_livedatingmeet.other.ChatUtils

class MessageAdapter(private val myUid: String) : RecyclerView.Adapter<MessageAdapter.Holder>() {

    // --- FIX: তোমার data/Message হতে হবে ---
    private val list = mutableListOf<Message>()
    var onLongClick: (Message) -> Unit = {}

    // ViewHolder
    class Holder(val binding: ItemMessageBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val msg = list[position]
        val b = holder.binding

        if (msg.type == "image") {
            b.tvMessage.text = "📷 Photo"
            // base64 image decode
            if (!msg.imageBase64.isNullOrEmpty()) {
                ChatUtils.decodeBase64ToBitmap(msg.imageBase64)?.let {
                    b.ivMessageImage.setImageBitmap(it)
                }
            }
        } else {
            b.tvMessage.text = msg.text
        }

        // long press
        b.root.setOnLongClickListener {
            onLongClick(msg)
            true
        }
    }

    override fun getItemCount(): Int = list.size

    // --- FIX: ChatActivity থেকে এই function call হয় ---
    fun setMessage(newList: List<Message>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}