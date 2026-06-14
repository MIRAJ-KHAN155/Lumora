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


