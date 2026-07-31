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
    val status: String? = "Online",
    val interests: List<String>? = emptyList()
)
data class Message(
    var messageId: String? = null,
    var senderId: String? = null,
    var receiverId: String? = null,
    var type: String? = "text",
    var text: String? = "",
    var imageBase64: String? = null,
    var timestamp: Long? = 0L,
    var seen: Boolean? = false,
    var reactions: Map<String, String>? = null,
    var deletedFor: Map<String, Boolean>? = null
)

data class ChatPreview(
    val otherUser: UserModel = UserModel(),
    val lastMessage: String = "",
    val lastMessageType: String = "text",
    val timestamp: Long = 0L,
    val unreadCount: Int = 0,
    val isOnline: Boolean = false
)


