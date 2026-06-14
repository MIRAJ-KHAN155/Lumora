package com.example.lumora_livedatingmeet.screen

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.lumora_livedatingmeet.other.HomePage

import com.example.lumora_livedatingmeet.databinding.ActivitySplashScreenBinding

class SplashScreen : AppCompatActivity() {

    private lateinit var binding: ActivitySplashScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        super.onCreate(savedInstanceState)

    binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Handler(Looper.getMainLooper()).postDelayed({

            val prefs = getSharedPreferences("profiles",MODE_PRIVATE)
            val isProfileCreated = prefs.getBoolean("isProfileCreated",false)

            if (isProfileCreated) {
                val intent = Intent(this, HomePage::class.java)
                startActivity(intent)
            }else{
                val intent = Intent(this, Onboarding2::class.java)
                startActivity(intent)
            }
            finish()
        },2000)
   }
}