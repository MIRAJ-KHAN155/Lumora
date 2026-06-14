package com.example.lumora_livedatingmeet.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lumora_livedatingmeet.databinding.ActivityAddProfileBinding
import com.example.lumora_livedatingmeet.data.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class AddProfile : AppCompatActivity() {

    private lateinit var binding: ActivityAddProfileBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

        val userMobile = intent.getStringExtra("PHONE_NUMBER") ?: ""
        binding.etMobile.setText(userMobile)

        binding.backButtom.setOnClickListener { finish() }

        binding.profileImage.setOnClickListener {
            Toast.makeText(this, "profile logic", Toast.LENGTH_LONG).show()
        }

        binding.profileContinue.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val mobile = binding.etMobile.text.toString().trim()
            val dob = binding.etBirth.text.toString().trim()
            val address = binding.etAddress.text.toString().trim()
            val gender = binding.etGender.text.toString().trim()

         if (name.isEmpty()) {
             binding.etName.error = "Name is required"
             binding.etName.requestFocus()
             return@setOnClickListener
         }
            if (email.isEmpty()) {
                binding.etEmail.error = "Email is required"
                binding.etEmail.requestFocus()
                return@setOnClickListener
            }

           val  currentUit = auth.currentUser?.uid

            if (currentUit != null) {
              val userProfile = UserModel(
                  uid = currentUit,
                  name = name,
                  email = email,
                  mobile = mobile,
                  dob = dob,
                  address = address,
                  gender = gender,
                  profileImage = "",
                  status = "Online"
              )

              database.getReference("users").child(currentUit).setValue(userProfile)
                  .addOnSuccessListener {
                      val prefs = getSharedPreferences("profiles", MODE_PRIVATE)
                      prefs.edit().putBoolean("isProfileCreated", true).apply()

                      Toast.makeText(this, "Profile saved to Firebase", Toast.LENGTH_LONG).show()

                      startActivity(Intent(this, Interest::class.java))
                      finish()
                  }
                  .addOnFailureListener { e ->
                      Toast.makeText(this, "Failed to save: ${e.message}",Toast.LENGTH_LONG).show()
                  }
           }else{
               Toast.makeText(this, "User not authenticated!", Toast.LENGTH_LONG).show()
           }
        }

    }

}