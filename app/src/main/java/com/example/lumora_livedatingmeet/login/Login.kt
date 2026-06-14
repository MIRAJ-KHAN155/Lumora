package com.example.lumora_livedatingmeet.login

import android.content.Intent
import android.os.Bundle

import androidx.appcompat.app.AppCompatActivity

import com.example.lumora_livedatingmeet.databinding.ActivityLoginBinding

class Login : AppCompatActivity() {

private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

     binding.continueWithPhoneNumber.setOnClickListener {
         val intent = Intent(this, EnterPhoneNumber::class.java)
         startActivity(intent)
     }
    }
}