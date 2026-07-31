package com.example.lumora_livedatingmeet.other

import android.app.DatePickerDialog
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.lumora_livedatingmeet.databinding.ActivityEditProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.io.ByteArrayOutputStream

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    private var selectedImageUri: Uri? = null
    private var currentImageBase64: String = ""

    private val pickImage = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            binding.profileImage.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

        binding.backButtom.setOnClickListener { finish() }

        val genders = arrayOf("Male","Female","Other")
        binding.etGender.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, genders))

        binding.etBirth.setOnClickListener { showDatePicker() }
        binding.etBirth.isFocusable = false

        binding.profileImage.setOnClickListener {
            pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        loadCurrentProfileFromFirebase()

        binding.profileContinue.setOnClickListener {
            updateProfileInFirebase()
        }
    }

    private fun showDatePicker(){
        val defaultYear = 2000
        DatePickerDialog(this, { _, y, m, d ->
            binding.etBirth.setText(String.format("%02d/%02d/%04d", d, m + 1, y))
        }, defaultYear, 0, 1).show()
    }

    private fun loadCurrentProfileFromFirebase(){
        val uid = auth.currentUser?.uid ?: return

        database.getReference("users").child(uid).get()
            .addOnSuccessListener { snap ->
                if (snap.exists()) {
                    binding.etName.setText(snap.child("name").getValue(String::class.java) ?: "")
                    binding.etEmail.setText(snap.child("email").getValue(String::class.java) ?: "")
                    binding.etMobile.setText(snap.child("mobile").getValue(String::class.java) ?: "")
                    binding.etBirth.setText(snap.child("dob").getValue(String::class.java) ?: "")
                    binding.etAddress.setText(snap.child("address").getValue(String::class.java) ?: "")
                    binding.etGender.setText(snap.child("gender").getValue(String::class.java) ?: "")

                    currentImageBase64 = snap.child("profileImage").getValue(String::class.java) ?: ""
                    if (currentImageBase64.isNotEmpty()) {
                        try {
                            val bytes = Base64.decode(currentImageBase64, Base64.DEFAULT)
                            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                            binding.profileImage.setImageBitmap(bitmap)
                        } catch (e: Exception) { }
                    }
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load", Toast.LENGTH_SHORT).show()
            }
    }

    private fun encodeImageToBase64(uri: Uri): String {
        return try {
            val input = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(input)
            input?.close()
            val resized = android.graphics.Bitmap.createScaledBitmap(bitmap, 200, 200, true)
            val out = ByteArrayOutputStream()
            resized.compress(android.graphics.Bitmap.CompressFormat.JPEG, 50, out)
            Base64.encodeToString(out.toByteArray(), Base64.DEFAULT)
        } catch (e: Exception) {
            ""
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
            Toast.makeText(this, "Name and Email are required", Toast.LENGTH_SHORT).show()
            return
        }
        val currentUid = auth.currentUser?.uid ?: return

        val finalImage = selectedImageUri?.let { encodeImageToBase64(it) } ?: currentImageBase64

        val updates = hashMapOf<String, Any>(
            "name" to name,
            "email" to email,
            "mobile" to mobile,
            "dob" to dob,
            "address" to address,
            "gender" to gender,
            "profileImage" to finalImage
        )

        database.getReference("users").child(currentUid)
            .updateChildren(updates)
            .addOnSuccessListener {
                Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Update failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}