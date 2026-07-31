package com.example.lumora_livedatingmeet.adapter

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lumora_livedatingmeet.R
import com.example.lumora_livedatingmeet.data.UserModel
import com.example.lumora_livedatingmeet.databinding.ItemNearbyUserBinding
import android.util.Base64
class NearbyUserAdapter (private val onAddClick: (UserModel) -> Unit): RecyclerView.Adapter<NearbyUserAdapter.ViewHolder>() {
    private val users = mutableListOf<UserModel>()

    fun addUser(user: UserModel) {
        val uid = user.uid ?: return
        if (users.any {it.uid == uid }) return
        users.add(user)
        notifyItemInserted(users.size - 1)
    }

    fun removeUser(uid: String) {
        val index = users.indexOfFirst { it.uid == uid }
        if (index!= -1) {
            users.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun getUserAt(position: Int): UserModel? = users.getOrNull(position)
    inner class ViewHolder(val binding: ItemNearbyUserBinding): RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
       val binding = ItemNearbyUserBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
      val user = users[position]
     val binding = holder.binding

        binding.tvName.text = user.name ?: "Unknown"
        binding.tvDistance.text = "Nearby"

        setProfileImageFromBase64(binding.profileImage, user.profileImage?: "")

        binding.onlineDot.visibility = if (user.status == "Online") View.VISIBLE else View.GONE

        binding.btnAdd.setOnClickListener { onAddClick(user) }
    }

    override fun getItemCount(): Int = users.size

    private fun setProfileImageFromBase64(imageView: de.hdodenhof.circleimageview.CircleImageView, base64Str: String) {
        if (base64Str.isNotEmpty()) {
            try {
                val bytes = Base64.decode(base64Str, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                imageView.setImageBitmap(bitmap)
            } catch (e: Exception) {
                imageView.setImageResource(R.drawable.profileview)
            }
        }else{
            imageView.setImageResource(R.drawable.profileview)
        }
    }
}