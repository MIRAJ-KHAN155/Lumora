package com.example.lumora_livedatingmeet.other

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.SurfaceView
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts

import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

import com.example.lumora_livedatingmeet.databinding.ActivityCallBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import io.agora.rtc2.IRtcEngineEventHandler

class CallActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCallBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseDatabase

    private var callId = ""
    private var otherUid = ""
    private var isVideo = false
    private var isIncoming = false
    private var isMuted = false
    private var isSpeakerOn = true
    private var isVideoOff = false
    private var timerRunning = false // এটা অ্যাড করলাম

    private var callListener: ValueEventListener? = null
    private val handler = Handler(Looper.getMainLooper())
    private var seconds = 0
    private var timerRunnable = object : Runnable {
        override fun run() {
            seconds++
            val h = seconds / 3600
            val m = (seconds % 3600) / 60
            val s = seconds % 60
            binding.tvCallDuration.text = if (h > 0)
                String.format("%02d:%02d:%02d", h, m, s)
            else
                String.format("%02d:%02d", m, s)
            handler.postDelayed(this, 1000)
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val audioOk = perms[Manifest.permission.RECORD_AUDIO] == true
        val cameraOk = perms[Manifest.permission.CAMERA] == true
        if (audioOk) {
            if (isVideo && cameraOk) initCall()
            else if (!isVideo) initCall()
            else Toast.makeText(this, "Camera permission needed for video call", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "Microphone permission required", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private val agoraHandler = object : IRtcEngineEventHandler() {
        override fun onUserJoined(uid: Int, elapsed: Int) {
            runOnUiThread {
                binding.tvCallStatus.text = "Connected"
                if (isVideo) {
                    binding.remoteVideoContainer.removeAllViews()
                    binding.remoteVideoContainer.visibility = View.VISIBLE
                    binding.voiceCallLayout.visibility = View.GONE
                    val remoteView = SurfaceView(this@CallActivity)
                    binding.remoteVideoContainer.addView(remoteView)
                    AgoraManager.setupRemoteVideo(remoteView, uid)
                }
                startTimer()
            }
        }

        override fun onUserOffline(uid: Int, reason: Int) {
            runOnUiThread {
                endCall()
            }
        }

        override fun onJoinChannelSuccess(channel: String?, uid: Int, elapsed: Int) {
            runOnUiThread {
                if (isVideo) {
                    val localView = SurfaceView(this@CallActivity)
                    binding.localVideoContainer.addView(localView)
                    AgoraManager.setupLocalVideo(localView)
                }
                if (!isIncoming) {
                    binding.tvCallStatus.text = "Ringing..."
                }
            }
        }

        override fun onError(err: Int) {
            runOnUiThread {
                Toast.makeText(this@CallActivity, "Call error: $err", Toast.LENGTH_LONG).show()
                endCall()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCallBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseDatabase.getInstance()

        callId = intent.getStringExtra("CALL_ID")?: ""
        otherUid = intent.getStringExtra("OTHER_UID")?: ""
        isVideo = intent.getBooleanExtra("IS_VIDEO", true)
        isIncoming = intent.getBooleanExtra("IS_INCOMING", true)

        val otherName = intent.getStringExtra("OTHER_NAME")?: "User"
        val otherImage = intent.getStringExtra("OTHER_IMAGE")?: ""

        setupUI(otherName, otherImage)
        listenCallStatus()

        if (isIncoming) {
            showIncomingUI(otherName, otherImage)
        } else {
            checkPermissionsAndStart()
        }
    }

    private fun setupUI(name: String, image: String) {
        if (isVideo) {
            binding.voiceCallLayout.visibility = View.GONE
            binding.videoControlsLayout.visibility = View.VISIBLE
            binding.localVideoContainer.visibility = View.VISIBLE
            binding.remoteVideoContainer.visibility = View.VISIBLE
        } else {
            binding.voiceCallLayout.visibility = View.VISIBLE
            binding.videoControlsLayout.visibility = View.GONE
            binding.localVideoContainer.visibility = View.GONE
            binding.remoteVideoContainer.visibility = View.GONE
        }

        binding.tvCallerName.text = name
        binding.tvCallStatus.text = if (isIncoming) "Incoming call..." else "Calling..."

        ChatUtils.decodeBase64ToBitmap(image)?.let {
            binding.ivCallerAvatar.setImageBitmap(it)
        }

        binding.btnEndCall.setOnClickListener { endCall() }

        binding.btnMute.setOnClickListener {
            isMuted =!isMuted
            AgoraManager.muteLocalAudio(isMuted)
            binding.btnMute.alpha = if (isMuted) 0.5f else 1.0f
        }

        binding.btnSpeaker.setOnClickListener {
            isSpeakerOn =!isSpeakerOn
            AgoraManager.enableSpeaker(isSpeakerOn)
            binding.btnSpeaker.alpha = if (isSpeakerOn) 1.0f else 0.5f
        }

        if (isVideo) {
            binding.btnSwitchCamera.setOnClickListener { AgoraManager.switchCamera() }
            binding.btnToggleVideo.setOnClickListener {
                isVideoOff =!isVideoOff
                AgoraManager.muteLocalVideo(isVideoOff)
                binding.btnToggleVideo.alpha = if (isVideoOff) 0.5f else 1.0f
                binding.localVideoContainer.visibility = if (isVideoOff) View.GONE else View.VISIBLE
            }
        }
    }

    private fun showIncomingUI(name: String, image: String) {
        binding.incomingCallLayout.visibility = View.VISIBLE
        binding.tvIncomingName.text = name
        binding.tvIncomingType.text = if (isVideo) "Incoming video call" else "Incoming voice call"

        ChatUtils.decodeBase64ToBitmap(image)?.let {
            binding.ivIncomingAvatar.setImageBitmap(it)
        }

        binding.btnAccept.setOnClickListener {
            binding.incomingCallLayout.visibility = View.GONE
            acceptCall()
        }

        binding.btnDecline.setOnClickListener {
            declineCall()
        }
    }

    private fun acceptCall() {
        val myUid = auth.currentUser?.uid?: return
        db.getReference("calls").child(otherUid).child(myUid)
            .child("status").setValue("accepted")
        checkPermissionsAndStart()
    }

    private fun checkPermissionsAndStart() {
        val perms = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (isVideo) perms.add(Manifest.permission.CAMERA)

        val allGranted = perms.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }

        if (allGranted) initCall()
        else permissionLauncher.launch(perms.toTypedArray())
    }

    private fun initCall() {
        val token = "007eJxTYDi3WnjvG9vewF1qDA290054bmQ2XXJQ0kvRfmFt2tLi6UsUGCzNDJOMU43SUszNzEzSLMwtjI2ME5Ms0kyTkpKA7LT0nZlZDYGMDJ9XljEwQiGIz8ngU5qbX5RoaGTMwAAAv6Agmg"
        val channelName = "Lumora123"
        val uid = (auth.currentUser?.uid?.hashCode() ?: 1001).let { if(it < 0) -it else it } % 100000 + 1

        AgoraManager.init(this, agoraHandler)
        AgoraManager.enableSpeaker(isSpeakerOn)

        if (isVideo) {
            binding.localVideoContainer.removeAllViews()
            val localView = SurfaceView(this)
            localView.setZOrderMediaOverlay(true)
            binding.localVideoContainer.addView(localView)
            AgoraManager.setupLocalVideo(localView)
        }


        AgoraManager.joinChannel(token, channelName, uid, isVideo)
    }

    private fun declineCall() {
        val myUid = auth.currentUser?.uid?: return
        db.getReference("calls").child(otherUid).child(myUid)
            .child("status").setValue("declined")
        finish()
    }

    private fun endCall() {
        stopTimer()
        AgoraManager.leaveChannel()

        val myUid = auth.currentUser?.uid?: run { finish(); return }
        db.getReference("calls").child(myUid).child(otherUid)
            .child("status").setValue("ended")
        db.getReference("calls").child(otherUid).child(myUid)
            .child("status").setValue("ended")

        finish()
    }

    private fun listenCallStatus() {
        val myUid = auth.currentUser?.uid?: return

        callListener = object : ValueEventListener {
            override fun onDataChange(snap: DataSnapshot) {
                val status = snap.child("status").getValue(String::class.java)?: return
                when (status) {
                    "accepted" -> {
                        binding.tvCallStatus.text = "Connected"
                        if (!timerRunning) startTimer()
                    }
                    "declined" -> {
                        Toast.makeText(this@CallActivity, "Call declined", Toast.LENGTH_SHORT).show()
                        endCall()
                    }
                    "ended" -> {
                        endCall()
                    }
                }
            }
            override fun onCancelled(e: DatabaseError) {}
        }

        db.getReference("calls").child(myUid).child(otherUid)
            .addValueEventListener(callListener!!)
    }

    private fun startTimer() {
        if (timerRunning) return
        timerRunning = true
        binding.tvCallDuration.visibility = View.VISIBLE
        binding.tvCallStatus.visibility = View.GONE
        handler.post(timerRunnable)
    }

    private fun stopTimer() {
        timerRunning = false
        handler.removeCallbacks(timerRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        stopTimer()
        callListener?.let {
            val myUid = auth.currentUser?.uid
            if (myUid!= null) {
                db.getReference("calls").child(myUid).child(otherUid).removeEventListener(it)
            }
        }
        AgoraManager.destroy()
    }
}