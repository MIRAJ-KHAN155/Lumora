package com.example.lumora_livedatingmeet.other

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lumora_livedatingmeet.databinding.ActivityEditProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase


class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

        binding.backButtom.setOnClickListener { finish() }

        loadCurrentProfileFromFirebase()

        binding.profileContinue.setOnClickListener {
            updateProfileInFirebase()
        }

    }

    private fun loadCurrentProfileFromFirebase(){
        val currentUid = auth.currentUser?.uid
        if (currentUid != null) {
            database.getReference("users").child(currentUid).get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        binding.etName.setText(snapshot.child("name").value.toString())
                        binding.etEmail.setText(snapshot.child("email").value.toString())
                        binding.etMobile.setText(snapshot.child("mobile").value.toString())
                        binding.etBirth.setText(snapshot.child("dob").value.toString())
                        binding.etAddress.setText(snapshot.child("address").value.toString())
                        binding.etGender.setText(snapshot.child("gender").value.toString())
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Failed to load data: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
    private fun updateProfileInFirebase(){
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val mobile = binding.etMobile.text.toString().trim()
        val dob = binding.etBirth.text.toString().trim()
        val address = binding.etAddress.text.toString().trim()
        val gender = binding.etGender.text.toString().trim()

        if (name.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Name and Email are required", Toast.LENGTH_LONG).show()
            return
        }
        val currentUid = auth.currentUser?.uid
        if (currentUid != null) {
            val updates = HashMap<String, Any>()
            updates["name"] = name
            updates["email"] = email
            updates["mobile"] = mobile
            updates["dob"] = dob
            updates["address"] = address
            updates["gender"] = gender

            database.getReference("users").child(currentUid)
                .updateChildren(updates)
                .addOnSuccessListener {
                    Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_LONG).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Update failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}