package com.example.lumora_livedatingmeet.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lumora_livedatingmeet.databinding.ActivityEnterVerificationCodeBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider


class EnterVerificationCode : AppCompatActivity() {

    private lateinit var binding: ActivityEnterVerificationCodeBinding
    private lateinit var auth: FirebaseAuth
    private var verificationId: String? = null
    private var phoneNumber: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEnterVerificationCodeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        verificationId = intent.getStringExtra("VERIFICATION_ID")
        phoneNumber  = intent.getStringExtra("PHONE_NUMBER")

        binding.backButtom.setOnClickListener {finish() }

        binding.etVerify.setOnClickListener {
          val code = binding.etCode.text.toString().trim()
            if (code.length != 6) {
                Toast.makeText(this,"Enter valid 6-digit OTP",Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            if (verificationId != null ) {
                val credential = PhoneAuthProvider.getCredential(verificationId!!, code)
                signInWithPhoneAuthCredential(credential)
            }else{
                Toast.makeText(this, "Verification ID missing, try again ", Toast.LENGTH_LONG).show()
            }
        }

    }
    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val intent = Intent(this, AddProfile::class.java).apply {
                        putExtra("PHONE_NUMBER",phoneNumber)
                    }
                    startActivity(intent)
                    finish()
                }else{
                    Toast.makeText(this, "Verification Failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }
}