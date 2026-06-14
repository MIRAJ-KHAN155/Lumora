package com.example.lumora_livedatingmeet.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lumora_livedatingmeet.databinding.ActivityInterestBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase


class Interest : AppCompatActivity() {

    private lateinit var binding: ActivityInterestBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityInterestBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

        binding.intersetContinue.setOnClickListener {
            val selectInterests = ArrayList<String>()

            if (selectInterests.isEmpty()) {
                selectInterests.add("Dating")
                selectInterests.add("Friendship")
            }
            val currentUid = auth.currentUser?.uid

            if (currentUid != null){
                val updateMap = HashMap<String, Any>()
                updateMap["interests"] = selectInterests

                database.getReference("users").child(currentUid)
                    .updateChildren(updateMap)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Interests updated in Firebase", Toast.LENGTH_LONG).show()

                        val intent = Intent(this, Match::class.java)
                        startActivity(intent)
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Failed to save: ${e.message}", Toast.LENGTH_LONG).show()
                    }

            }else {
                Toast.makeText(this, "User not authenticated!", Toast.LENGTH_LONG).show()
            }
        }

    }
}