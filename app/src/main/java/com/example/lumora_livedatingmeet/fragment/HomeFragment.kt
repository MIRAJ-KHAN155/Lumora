package com.example.lumora_livedatingmeet.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import com.example.lumora_livedatingmeet.adapter.NearbyUserAdapter
import com.example.lumora_livedatingmeet.data.UserModel
import com.example.lumora_livedatingmeet.databinding.FragmentHomeBinding
import com.firebase.geofire.GeoFire
import com.firebase.geofire.GeoLocation
import com.firebase.geofire.GeoQuery
import com.firebase.geofire.GeoQueryEventListener
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase


class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val  binding get() = _binding!!

    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var geoFire: GeoFire
    private lateinit var adapter: NearbyUserAdapter
    private var geoQuery: GeoQuery? = null

    private val fusedClient by lazy {
        LocationServices.getFusedLocationProviderClient(requireContext())
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()
        geoFire = GeoFire(database.getReference("user_locations"))

        adapter = NearbyUserAdapter {}
        binding.rvHomeNearby.layoutManager = LinearLayoutManager(requireContext(),
            LinearLayoutManager.HORIZONTAL,false)
        binding.rvHomeNearby.adapter = adapter

        PagerSnapHelper().attachToRecyclerView(binding.rvHomeNearby)

        binding.fabDislike.setOnClickListener { handleSwipe(false) }
        binding.fablike.setOnClickListener { handleSwipe(true) }

        loadNearbyUsers()
        updateEmptyState()

    }
    private fun loadNearbyUsers(){
        val uid = auth.currentUser?.uid?: return

        if (androidx.core.content.ContextCompat.checkSelfPermission(
            requireContext(),
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) != android.content.pm.PackageManager.PERMISSION_GRANTED &&
            androidx.core.content.ContextCompat.checkSelfPermission(
                requireContext(),
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
            Toast.makeText(requireContext(), "Location permission", Toast.LENGTH_LONG).show()
            return
        }
        try {

            fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener { loc ->
                    if (!isAdded || _binding == null ) return@addOnSuccessListener
                    if (loc == null) return@addOnSuccessListener

                    geoQuery?.removeAllListeners()
                    geoQuery = geoFire.queryAtLocation(GeoLocation(loc.latitude, loc.longitude), 10.0)

                    geoQuery?.addGeoQueryEventListener(object : GeoQueryEventListener{
                        override fun onKeyEntered(key: String, location: GeoLocation) {
                            if (!isAdded || _binding == null) return
                            if (key == uid) return

                            database.getReference("users").child(key).get()
                                .addOnSuccessListener { snap ->
                                    if (!isAdded || _binding == null) return@addOnSuccessListener
                                val user = snap.getValue(UserModel::class.java)?.copy(uid = key)
                                user?.let {
                                    adapter.addUser(it)
                                    updateEmptyState()
                                }
                            }
                        }
                        override  fun onKeyExited(key: String) {
                            if (!isAdded || _binding == null) return
                            adapter.removeUser(key)
                            updateEmptyState()
                        }
                        override fun onKeyMoved(key: String, location: GeoLocation) {}

                        override fun onGeoQueryReady() {
                            if (!isAdded || _binding == null) return
                            updateEmptyState()
                        }
                        override fun onGeoQueryError(error: DatabaseError) {}
                    })
                }
        }catch (e: SecurityException) {
            Toast.makeText(requireContext(), " Permission denied", Toast.LENGTH_LONG).show()
        }
    }
    private fun handleSwipe(liked: Boolean) {
        if (adapter.itemCount == 0) return

        val user = adapter.getUserAt(0) ?: return

        if (liked) {
            val myUid = auth.currentUser?.uid ?: return
            database.getReference("likes").child(myUid).child(user.uid!!).setValue(true)
            Toast.makeText(requireContext(), "Liked ${user.name}", Toast.LENGTH_LONG).show()
        }else{
            Toast.makeText(requireContext(), "Passed ${user.name}", Toast.LENGTH_LONG).show()
        }
        adapter.removeUser(user.uid!!)
        updateEmptyState()
    }
    private  fun updateEmptyState(){

        if (_binding == null || !isAdded) return

        binding.layoutNoUser.visibility = if (adapter.itemCount == 0) View.VISIBLE else View.GONE
        binding.rvHomeNearby.visibility = if (adapter.itemCount == 0 ) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        geoQuery?.removeAllListeners()
        geoQuery = null
        _binding = null
    }


}