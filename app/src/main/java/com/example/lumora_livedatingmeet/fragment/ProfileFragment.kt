package com.example.lumora_livedatingmeet.fragment

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.example.lumora_livedatingmeet.R
import com.example.lumora_livedatingmeet.databinding.FragmentProfileBinding
import com.example.lumora_livedatingmeet.other.EditProfileActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import android.graphics.BitmapFactory
import android.util.Base64

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private  lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
       _binding = FragmentProfileBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

     loadProfileDataFromFirebase()

        binding.btnPersonalDetails.setOnClickListener {
            val intent = Intent(requireContext(), EditProfileActivity::class.java)
            startActivity(intent)
        }
        binding.tvEditProfile.setOnClickListener {
            val intent = Intent(requireContext(), EditProfileActivity::class.java)
            startActivity(intent)
        }
    }
    private fun loadProfileDataFromFirebase(){
        val currentUid = auth.currentUser?.uid ?: return

        database.getReference("users").child(currentUid).get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val name = snapshot.child("name").getValue(String::class.java) ?: "User"
                    val email = snapshot.child("email").getValue(String::class.java) ?: ""
                    val profileImageBase64 = snapshot.child("profileImage").getValue(String::class.java) ?: ""

                    binding.tvUserName.text = name
                    binding.tvUserEmail.text = email

                    if (profileImageBase64.isNotEmpty()) {
                        try {
                            val imageBytes = Base64.decode(profileImageBase64, Base64.DEFAULT)
                            val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                            binding.profileImage.setImageBitmap(bitmap)
                        } catch (e: Exception) {
                            binding.profileImage.setImageResource(R.drawable.profileview)
                        }
                    } else {
                        binding.profileImage.setImageResource(R.drawable.profileview)
                    }
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Failed to load profile", Toast.LENGTH_SHORT).show()
            }
    }
    override fun onResume() {
        super.onResume()
        loadProfileDataFromFirebase()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}