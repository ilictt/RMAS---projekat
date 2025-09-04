package com.example.rmas.model.data

data class User(
    val firstName: String = "",
    val lastName: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val points:Int=0,
    val profileImage: String? = null
)
