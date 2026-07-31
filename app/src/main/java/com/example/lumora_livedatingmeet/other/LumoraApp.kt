package com.example.lumora_livedatingmeet.other

import android.app.Application
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.firebase.database.FirebaseDatabase

class LumoraApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseDatabase.getInstance().setPersistenceEnabled(true)
        ProcessLifecycleOwner.get().lifecycle.addObserver(PresenceManager)
    }
}