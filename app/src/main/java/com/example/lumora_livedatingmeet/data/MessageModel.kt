package com.example.lumora_livedatingmeet.data
data class UserModel(
    val uid: String? = "",
    val name: String? = "",
    val email: String? = "",
    val mobile: String? = "",
    val dob: String? = "",
    val address: String? = "",
    val gender: String? = "",
    val profileImage: String? = "",
    val status: String? = "Offline",
    val interests: List<String>? = emptyList()
)

data class Message(
    val messageId: String? = "",
    val senderId: String? = "",
    val receiverId: String? = "",
    val type: String? = "text",
    val text: String? = "",
    val imageBase64: String? = "",
    val timestamp: Long? = 0L,
    val seen: Boolean? = false,
    val reactions: Map<String, String>? = null,
    val deletedFor: Map<String, Boolean>? = null,
    val replyTo: String? = null
)

data class ChatPreview(
    val chatId: String = "",
    val otherUser: UserModel = UserModel(),
    val lastMessage: String = "",
    val lastMessageType: String = "text",
    val timestamp: Long = 0L,
    val unreadCount: Int = 0,
    val isOnline: Boolean = false
)

data class CallModel(
    val callId: String? = "",
    val callerId: String? = "",
    val receiverId: String? = "",
    val callerName: String? = "",
    val callerImage: String? = "",
    val type: String? = "voice",
    val status: String? = "ringing",
    val timestamp: Long? = 0L
)
