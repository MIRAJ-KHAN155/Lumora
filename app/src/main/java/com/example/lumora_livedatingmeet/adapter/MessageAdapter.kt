package com.example.lumora_livedatingmeet.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lumora_livedatingmeet.data.Message
import com.example.lumora_livedatingmeet.databinding.ItemMessageBinding
import com.example.lumora_livedatingmeet.other.ChatUtils

class MessageAdapter(private val myUid: String) : RecyclerView.Adapter<MessageAdapter.Holder>() {

    private val list = mutableListOf<Message>()
    var onLongClick: (Message) -> Unit = {}

    class Holder(val binding: ItemMessageBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val msg = list[position]
        val b = holder.binding
        val isMe = msg.senderId == myUid

        if (isMe) {
            b.layoutSent.visibility = View.VISIBLE
            b.layoutReceived.visibility = View.GONE

            if (msg.type == "image" &&!msg.imageBase64.isNullOrEmpty()) {
                b.tvSentMessage.text = ""
                b.tvSentMessage.visibility = View.GONE
                ChatUtils.decodeBase64ToBitmap(msg.imageBase64)?.let {
                    b.ivSentImage.setImageBitmap(it)
                    b.ivSentImage.visibility = View.VISIBLE
                }
            } else {
                b.tvSentMessage.text = msg.text
                b.tvSentMessage.visibility = View.VISIBLE
                b.ivSentImage.visibility = View.GONE
            }
        } else {
            b.layoutReceived.visibility = View.VISIBLE
            b.layoutSent.visibility = View.GONE

            if (msg.type == "image" &&!msg.imageBase64.isNullOrEmpty()) {
                b.tvReceivedMessage.text = ""
                b.tvReceivedMessage.visibility = View.GONE
                ChatUtils.decodeBase64ToBitmap(msg.imageBase64)?.let {
                    b.ivReceivedImage.setImageBitmap(it)
                    b.ivReceivedImage.visibility = View.VISIBLE
                }
            } else {
                b.tvReceivedMessage.text = msg.text
                b.tvReceivedMessage.visibility = View.VISIBLE
                b.ivReceivedImage.visibility = View.GONE
            }
        }

        b.root.setOnLongClickListener {
            onLongClick(msg)
            true
        }
    }

    override fun getItemCount() = list.size

    fun setMessage(newList: List<Message>) {
        list.clear()
        list.addAll(newList.sortedBy { it.timestamp })
        notifyDataSetChanged()
    }
}