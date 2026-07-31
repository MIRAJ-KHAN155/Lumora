package com.example.lumora_livedatingmeet.other

import android.content.Context
import android.util.Log
import android.view.SurfaceView
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.RtcEngineConfig
import io.agora.rtc2.video.VideoCanvas

object AgoraManager {
    private const val APP_ID = "961b3e2fd7664f878323ab8f5bbb832f"
    private var engine: RtcEngine? = null

    fun init(context: Context, handler: IRtcEngineEventHandler): RtcEngine? {
        return try {
            if (engine != null) return engine
            val config = RtcEngineConfig().apply {
                mContext = context.applicationContext
                mAppId = APP_ID
                mEventHandler = handler
                mChannelProfile = Constants.CHANNEL_PROFILE_COMMUNICATION
            }
            engine = RtcEngine.create(config)
            engine?.enableVideo() // এটা must
            engine?.enableAudio()
            Log.d("Agora", "Engine initialized")
            engine
        } catch (e: Exception) {
            Log.e("Agora", "Init failed: $e")
            null
        }
    }

    fun getEngine(): RtcEngine? = engine

    fun joinChannel(token: String?, channelName: String, uid: Int, isVideoEnabled: Boolean){
        val options = ChannelMediaOptions().apply {
            clientRoleType = Constants.CLIENT_ROLE_BROADCASTER
            channelProfile = Constants.CHANNEL_PROFILE_COMMUNICATION
            publishCameraTrack = isVideoEnabled
            publishMicrophoneTrack = true
            publishSecondaryCameraTrack = false
            autoSubscribeAudio = true
            autoSubscribeVideo = true
        }
        engine?.joinChannel(token, channelName, uid, options)
    }

    fun leaveChannel(){ engine?.leaveChannel() }

    fun destroy() {
        engine?.let { it.stopPreview(); it.leaveChannel() }
        RtcEngine.destroy()
        engine = null
    }

    fun setupLocalVideo(view: SurfaceView) {
        engine?.setupLocalVideo(VideoCanvas(view, VideoCanvas.RENDER_MODE_FIT, 0))
        engine?.startPreview()
    }

    fun setupRemoteVideo(view: SurfaceView, remoteUid: Int) {
        engine?.setupRemoteVideo(VideoCanvas(view, VideoCanvas.RENDER_MODE_FIT, remoteUid))
    }

    fun muteLocalAudio(mute: Boolean) { engine?.muteLocalAudioStream(mute) }
    fun muteLocalVideo(mute: Boolean) {
        engine?.muteLocalVideoStream(mute)
        if (mute) engine?.stopPreview() else engine?.startPreview()
    }
    fun switchCamera() { engine?.switchCamera() }
    fun enableSpeaker(enable: Boolean) { engine?.setEnableSpeakerphone(enable) }
}