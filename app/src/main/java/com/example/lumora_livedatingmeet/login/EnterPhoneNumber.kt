package com.example.lumora_livedatingmeet.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

import com.example.lumora_livedatingmeet.databinding.ActivityEnterPhoneNumberBinding
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

class EnterPhoneNumber : AppCompatActivity() {

    private lateinit var binding: ActivityEnterPhoneNumberBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var storedVerificationId: String
    private lateinit var resendToken: PhoneAuthProvider.ForceResendingToken

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEnterPhoneNumberBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        binding.ccp.registerCarrierNumberEditText(binding.etPhone)

        binding.continueButtom.setOnClickListener {
          val fullPhoneNumber = binding.ccp.fullNumberWithPlus.trim()

            if (!binding.ccp.isValidFullNumber) {
                Toast.makeText(this, "please enter a valid phone number", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            sendVerificationCode(fullPhoneNumber)
        }
        binding.backButtom.setOnClickListener { finish() }

    }
    private fun sendVerificationCode(number: String){
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(number)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {

                    signInWithPhoneAuthCredential(credential, number)

                }

                override fun onVerificationFailed(e: FirebaseException) {
                    Toast.makeText(this@EnterPhoneNumber, e.message, Toast.LENGTH_LONG).show()
                }

                override  fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                    val intent = Intent(this@EnterPhoneNumber, EnterVerificationCode::class.java).apply {
                        putExtra("VERIFICATION_ID", verificationId)
                        putExtra("PHONE_NUMBER",number)
                    }
                    startActivity(intent)
                }
            }).build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }
    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential, number: String) {
        auth.signInWithCredential(credential).addOnCompleteListener { task ->
            if ( task.isSuccessful) {
                startActivity(Intent(this, AddProfile::class.java).apply {
                    putExtra("PHONE_NUMBER", number)
                })
                finish()
            }
        }
    }
}