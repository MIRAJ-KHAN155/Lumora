package com.example.lumora_livedatingmeet.other

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import com.example.lumora_livedatingmeet.R
import com.example.lumora_livedatingmeet.databinding.ActivityHomePageBinding
import com.example.lumora_livedatingmeet.drawer.ContactFragment
import com.example.lumora_livedatingmeet.drawer.DisclaimerFragment
import com.example.lumora_livedatingmeet.drawer.ExitFragment
import com.example.lumora_livedatingmeet.drawer.NotificationFragment
import com.example.lumora_livedatingmeet.drawer.SettingFragment
import com.example.lumora_livedatingmeet.drawer.ShareFragment
import com.example.lumora_livedatingmeet.drawer.TermsFragment
import com.example.lumora_livedatingmeet.drawer.UpdateFragment
import com.example.lumora_livedatingmeet.fragment.FavouiteFragment
import com.example.lumora_livedatingmeet.fragment.HomeFragment
import com.example.lumora_livedatingmeet.fragment.LocationFragment
import com.example.lumora_livedatingmeet.fragment.MessageFragment
import com.example.lumora_livedatingmeet.fragment.ProfileFragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class HomePage : AppCompatActivity() {

    private lateinit var binding: ActivityHomePageBinding
    private lateinit var toggle: ActionBarDrawerToggle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        binding = ActivityHomePageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        listenIncomingCalls()

        binding.bottomnavigation.itemIconTintList = null
        binding.navigationView.itemIconTintList = null

        setSupportActionBar(binding.toolbar)
        binding.toolbar.title ="Lumora"

        toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.open,
            R.string.close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        if (savedInstanceState == null) {
            replaceFragment(HomeFragment())
            binding.toolbar.title = "Lumora"
        }

      binding.bottomnavigation.setOnItemSelectedListener { item ->
          when(item.itemId){
              R.id.nav_home -> {
                  replaceFragment(HomeFragment())
                  binding.toolbar.title = "Lumora"
                  true
              }
              R.id.nav_location -> {
                  replaceFragment(LocationFragment())
                  binding.toolbar.title
                  true
              }
             R.id.nav_favourite -> {
                 replaceFragment(FavouiteFragment())
                 binding.toolbar.title
                 true
             }
              R.id.nav_message -> {
                  replaceFragment(MessageFragment())
                binding.toolbar.title
                true
              }
              R.id.nav_profile -> {
                  replaceFragment(ProfileFragment())
                  binding.toolbar.title
                  true
              }
              else -> false
          }
      }

        binding.navigationView.setNavigationItemSelectedListener { drawerItem ->
            when(drawerItem.itemId){
                R.id.nav_share -> {
                    replaceFragment(ShareFragment())
                    binding.toolbar.title
                }
                R.id.nav_terms -> {
                    replaceFragment(TermsFragment())
                    binding.toolbar.title
                }
                R.id.nav_setting -> {
                    replaceFragment(SettingFragment())
                    binding.toolbar.title
                }
                R.id.nav_disclimer -> {
                    replaceFragment(DisclaimerFragment())
                    binding.toolbar.title
                }
                R.id.nav_update -> {
                    replaceFragment(UpdateFragment())
                    binding.toolbar.title
                }
                R.id.nav_contact -> {
                    replaceFragment(ContactFragment())
                    binding.toolbar.title
                }
                R.id.nav_exit -> {
                    replaceFragment(ExitFragment())
                   finish()
                }
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            true
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.home_menu,menu)
        return true
    }


    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)){
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        }else{
            super.onBackPressed()
        }
    }
    private fun replaceFragment(fragment: Fragment){
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.fragment_container,fragment)
        fragmentTransaction.commit()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (toggle.onOptionsItemSelected(item)) {
            return true
        }
        if (item.itemId == R.id.hom_notification) {
            replaceFragment(NotificationFragment())
            binding.toolbar.title
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    // HomePage.kt এর onViewCreated বা onCreate-এ
    private fun listenIncomingCalls() {
        val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseDatabase.getInstance()

        db.getReference("calls").child(myUid).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                snap.children.forEach { callerSnap ->
                    val callerUid = callerSnap.key ?: return@forEach
                    val status = callerSnap.child("status").getValue(String::class.java) ?: return@forEach
                    val type = callerSnap.child("type").getValue(String::class.java) ?: "voice"

                    if (status == "ringing") {
                        db.getReference("users").child(callerUid).get().addOnSuccessListener { userSnap ->
                            val callerName = userSnap.child("name").getValue(String::class.java) ?: "Unknown"
                            val callerImage = userSnap.child("profileImage").getValue(String::class.java) ?: ""
                            val callId = callerSnap.child("callId").getValue(String::class.java) ?: ""

                            startActivity(Intent(this@HomePage, CallActivity::class.java).apply {
                                putExtra("CALL_ID", callId)
                                putExtra("OTHER_UID", callerUid)
                                putExtra("OTHER_NAME", callerName)
                                putExtra("OTHER_IMAGE", callerImage)
                                putExtra("IS_VIDEO", type == "video")
                                putExtra("IS_INCOMING", true)
                            })
                        }
                    }
                }
            }
            override fun onCancelled(e: DatabaseError) {}
        })
    }
}