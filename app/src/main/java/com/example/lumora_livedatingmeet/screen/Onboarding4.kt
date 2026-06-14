package com.example.lumora_livedatingmeet.screen

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

import com.example.lumora_livedatingmeet.databinding.ActivityOnboarding4Binding
import com.example.lumora_livedatingmeet.login.Login

class Onboarding4 : AppCompatActivity() {

    private lateinit var binding: ActivityOnboarding4Binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityOnboarding4Binding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonNext.setOnClickListener {
          val intent = Intent(this, Login::class.java)
            startActivity(intent)
        }

    }
}