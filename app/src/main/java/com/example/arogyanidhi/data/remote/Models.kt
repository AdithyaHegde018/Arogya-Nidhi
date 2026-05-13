package com.example.arogyanidhi.data.remote

data class Hospital(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val acceptedSchemes: List<String>
)

data class LoginResponse(
    val token: String,
    val userId: String,
    val userName: String
)
