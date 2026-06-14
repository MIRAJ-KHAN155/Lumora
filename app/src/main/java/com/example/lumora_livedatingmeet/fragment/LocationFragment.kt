package com.example.lumora_livedatingmeet.fragment

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lumora_livedatingmeet.adapter.NearbyUserAdapter
import com.example.lumora_livedatingmeet.data.UserModel
import com.example.lumora_livedatingmeet.databinding.FragmentLocationBinding
import com.firebase.geofire.GeoFire
import com.firebase.geofire.GeoLocation
import com.firebase.geofire.GeoQuery
import com.firebase.geofire.GeoQueryEventListener
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue

class LocationFragment : Fragment() {

    private var _binding: FragmentLocationBinding? = null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var geoFire: GeoFire
    private lateinit var adapter: NearbyUserAdapter
    private var geoQuery: GeoQuery? = null
    private val fusedLocationClient by lazy {
        LocationServices.getFusedLocationProviderClient(requireContext())
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ){ permissions ->
        val Granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
           permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (Granted) getCurrentLocationAndSave() else openAppSettings()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
       _binding = FragmentLocationBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()
        geoFire = GeoFire(database.getReference("user_locations"))

        adapter = NearbyUserAdapter{ user ->
            addUserToConnections(user)
        }
       binding.rvNearby.layoutManager = LinearLayoutManager(requireContext())
        binding.rvNearby.adapter = adapter

        binding.btnAllowLocation.setOnClickListener { checkLocationPermission() }
    }

    private fun checkLocationPermission(){
        if (ContextCompat.checkSelfPermission(requireContext(),Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocationAndSave()
        }else{
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun getCurrentLocationAndSave() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(requireContext(), "Location permission", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnAllowLocation.isEnabled = false
        binding.btnAllowLocation.text = "Finding"

        try {
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
                .addOnSuccessListener { location: Location? ->
                    if (location != null) {
                        saveLocationToGeoFire(location.latitude, location.longitude)
                    } else {
                        Toast.makeText(requireContext(), "Please GPS ON", Toast.LENGTH_LONG).show()
                        resetButton()
                    }
                }
                .addOnFailureListener {
                    resetButton()
                }
        } catch (e: SecurityException) {
            Toast.makeText(requireContext(), "Permission denied", Toast.LENGTH_SHORT).show()
            resetButton()
        }
    }
    private fun saveLocationToGeoFire(lat: Double, lng: Double){
        val uid = auth.currentUser?.uid ?: return
        geoFire.setLocation(uid, GeoLocation(lat, lng)) {_, error ->
            if (error == null){
                database.getReference("user_locations").child(uid).child("updatedAt")
                    .setValue(ServerValue.TIMESTAMP)

                findNearbyUsers(lat, lng)
            }else {
                Toast.makeText(requireContext()," Error:${error.message}", Toast.LENGTH_LONG).show()
                resetButton()
            }
        }
    }
    private fun findNearbyUsers(lat: Double, lng: Double){

        geoQuery?.removeAllListeners()
        binding.btnAllowLocation.text = "Searching nearby.."

        geoQuery = geoFire.queryAtLocation(GeoLocation(lat,lng), 5.0)

        geoQuery?.addGeoQueryEventListener(object  : GeoQueryEventListener {
            override fun onKeyEntered(key: String, location: GeoLocation) {
               if (key == auth.currentUser?.uid) return

                database.getReference("users").child(key).get().addOnSuccessListener { snap ->
                    val user = snap.getValue(UserModel::class.java)?.copy(uid= key)
                    user?.let{adapter.addUser(it)}
                }
            }

            override fun onKeyExited(key: String) {
               adapter.removeUser(key)
            }

            override fun onKeyMoved(key: String, location: GeoLocation) {}

            override fun onGeoQueryReady() {
                binding.btnAllowLocation.text = "${adapter.itemCount} People Nearby"
                binding.btnAllowLocation.isEnabled = true
            }

            override fun onGeoQueryError(error: DatabaseError) {
                Toast.makeText(requireContext(), "Query failed", Toast.LENGTH_LONG).show()
            }
        })
    }
    private  fun addUserToConnections(user: UserModel) {
        val myUid = auth.currentUser?.uid ?: return
        database.getReference("connections").child(myUid).child(user.uid!!).setValue(true)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "${user.name} add", Toast.LENGTH_LONG).show()
            }
    }
    private fun resetButton(){
        binding.btnAllowLocation.isEnabled = true
        binding.btnAllowLocation.text = "Allow Location Access"
    }
    private fun openAppSettings(){
        startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package",requireContext().packageName, null))
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


}