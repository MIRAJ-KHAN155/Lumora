package com.example.lumora_livedatingmeet.login

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.lumora_livedatingmeet.databinding.ActivityAddProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import java.io.ByteArrayOutputStream
import android.util.Base64
import com.example.lumora_livedatingmeet.data.UserModel
import java.util.Calendar

class AddProfile : AppCompatActivity() {

    private lateinit var binding: ActivityAddProfileBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private var selectedImageUri: Uri? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) {uri ->
        if (uri != null) {
            selectedImageUri = uri
            binding.profileImage.setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

        val userMobile = intent.getStringExtra("PHONE_NUMBER") ?: ""
        binding.etMobile.setText(userMobile)

        binding.backButtom.setOnClickListener { finish() }

        val genderOptions = arrayOf("Male", "Female", "Other")
        val genderAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, genderOptions)
        binding.etGender.setAdapter(genderAdapter)

        binding.etBirth.setOnClickListener { showDatePicker() }

        binding.profileImage.setOnClickListener {
            pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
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

            if (currentUit != null)  {
                val imageBase64 = if (selectedImageUri != null) {
                    encodeImageToBase64(selectedImageUri!!)
                }else {
                    ""
                }
                saveProfile(currentUit, name, email, mobile, dob, address, gender,imageBase64)
            }else{
                Toast.makeText(this, "User not authenticated!", Toast.LENGTH_LONG).show()
            }
        }

    }

    private fun showDatePicker(){
        val calendar = Calendar.getInstance()

        val defaultYear = 2000
        val defaultMonth = 0
        val defaultDay = 1

        val datePicker = DatePickerDialog(this, {_, selectedYear, selectedMonth, selectedDay ->
            val formatted = String.format("%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear)
            binding.etBirth.setText(formatted)
        },defaultYear, defaultMonth, defaultDay)


       val maxCal = Calendar.getInstance()
        maxCal.add(Calendar.YEAR, -18)
        datePicker.datePicker.maxDate = maxCal.timeInMillis

        val minCal = Calendar.getInstance()
        minCal.add(Calendar.YEAR, -70)
        datePicker.datePicker.minDate = minCal.timeInMillis

        datePicker.show()
    }
    private fun encodeImageToBase64(uri: Uri): String {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            val resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, 200, 200, true)

            val outputStream = ByteArrayOutputStream()
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 50, outputStream)
            Base64.encodeToString(outputStream.toByteArray(), Base64.DEFAULT)
        }catch (e: Exception) {
            ""
        }
    }

    private fun saveProfile(
        uid: String, name: String, email: String, mobile: String,
        dob: String, address: String, gender: String, imageBase64: String
    ){
        val userProfile = UserModel(
            uid = uid,
            name = name,
            email = email,
            mobile = mobile,
            dob = dob,
            address = address,
            gender = gender,
            profileImage = imageBase64,
            status = "Online"
        )
        database.getReference("users").child(uid).setValue(userProfile)
            .addOnSuccessListener {
                val prefs = getSharedPreferences("profiles", MODE_PRIVATE)
                prefs.edit().putBoolean("isProfileCreated", true).apply()

                Toast.makeText(this, "Profile saved to Firebase", Toast.LENGTH_LONG).show()

                startActivity(Intent(this, Interest::class.java))
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to save: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

}