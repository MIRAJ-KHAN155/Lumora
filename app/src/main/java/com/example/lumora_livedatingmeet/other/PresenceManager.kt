package com.example.lumora_livedatingmeet.other

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue

object PresenceManager: DefaultLifecycleObserver {
    private  val db by lazy { FirebaseDatabase.getInstance() }

    override fun onStart(owner: LifecycleOwner) = setOnline()
    override fun onStop(owner: LifecycleOwner) = setOffline()

    fun setOnline() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val ref = db.getReference("users").child(uid)
        ref.child("status").setValue("Online")
        ref.child("status").onDisconnect().setValue("Offline")
        ref.child("lastSeen").onDisconnect().setValue(ServerValue.TIMESTAMP)
    }
    fun setOffline() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val ref = db.getReference("users").child(uid)
        ref.child("status").setValue("Offline")
        ref.child("lastSeen").setValue(ServerValue.TIMESTAMP)
    }
}