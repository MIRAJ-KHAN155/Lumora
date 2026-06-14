package com.example.lumora_livedatingmeet.screen

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

import com.example.lumora_livedatingmeet.databinding.ActivityOnboarding3Binding

class Onboarding3 : AppCompatActivity() {

    private lateinit var binding: ActivityOnboarding3Binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityOnboarding3Binding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.buttonNext.setOnClickListener {
            val intent = Intent(this, Onboarding4::class.java)
            startActivity(intent)
        }

    }
}