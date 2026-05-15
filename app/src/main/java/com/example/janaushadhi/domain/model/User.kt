package com.example.janaushadhi.domain.model

data class User(
    val uid: String,
    val name: String,
    val email: String,
    val role: String = "USER", // "USER", "PHARMACIST", "ADMIN"
    val profileImage: String? = null
)
