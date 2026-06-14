package com.example.lumora_livedatingmeet.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lumora_livedatingmeet.other.HomePage
import com.example.lumora_livedatingmeet.databinding.ActivityMatchBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase


class Match : AppCompatActivity() {

    private lateinit var binding: ActivityMatchBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMatchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

        findMyMatch()

        binding.matchContinue.setOnClickListener {
            val intent = Intent(this, HomePage::class.java)
            startActivity(intent)
            finish()
        }

    }

    private fun findMyMatch(){
        val currentUid = auth.currentUser?.uid ?: return

        database.getReference("users").child(currentUid).child("interests").get()
            .addOnSuccessListener { snapshot ->
                val myInterests = snapshot.value as? List<*> ?: emptyList<Any>()

                if (myInterests.isEmpty()) {
                    Toast.makeText(this, "No interests found for you!", Toast.LENGTH_LONG).show()
                    return@addOnSuccessListener
                }
                database.getReference("users").get().addOnSuccessListener { allUsersSnapshot ->
                    var matchFound = false

                    for (userSnapshot in allUsersSnapshot.children) {
                        val userId = userSnapshot.key

                        if (userId != currentUid) {
                            val otherUserInterests = userSnapshot.child("interests").value as? List<*> ?: emptyList<Any>()
                            val otherUserName = userSnapshot.child("name").value.toString()

                            val hasCommonInterest = myInterests.any() {it in otherUserInterests }

                            if (hasCommonInterest) {
                                matchFound = true

                                Toast.makeText(this, "You matched with $otherUserName!", Toast.LENGTH_LONG).show()
                                break
                            }
                        }
                    }
                    if (!matchFound){
                        Toast.makeText(this, "Looking for perfect matchs", Toast.LENGTH_LONG).show()
                    }
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error finding match: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}