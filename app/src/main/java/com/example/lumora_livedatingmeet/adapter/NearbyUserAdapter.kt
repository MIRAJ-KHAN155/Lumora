package com.example.lumora_livedatingmeet.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lumora_livedatingmeet.data.UserModel
import com.example.lumora_livedatingmeet.databinding.ItemNearbyUserBinding

class NearbyUserAdapter (private val onAddClick: (UserModel) -> Unit): RecyclerView.Adapter<NearbyUserAdapter.ViewHolder>() {
    private val users = mutableListOf<UserModel>()

    fun addUser(user: UserModel) {
        if (users.none { it.uid == user.uid }) {
            users.add(user)
            notifyItemInserted(users.size - 1)
        }
    }

    fun removeUser(uid: String) {
        val index = users.indexOfFirst { it.uid == uid }
        if (index!= -1) {
            users.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun getUserAt(position: Int): UserModel? {
        return  if ( position in 0 until users.size) users[position] else null
    }
    inner class ViewHolder(val binding: ItemNearbyUserBinding): RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
       val binding = ItemNearbyUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
      val user = users[position]
        holder.binding.tvName.text = user.name?: "Unknow"

        holder.binding.btnAdd.setOnClickListener {
            onAddClick(user)
        }
    }

    override fun getItemCount(): Int = users.size
}