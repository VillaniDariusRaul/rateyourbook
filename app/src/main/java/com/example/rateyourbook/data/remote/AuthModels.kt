package com.example.rateyourbook.data.remote

data class LoginRequest(
    val login: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
    val role: String = "USER"
)

data class AuthResponse(
    val access_token: String,
    val refresh_token: String
)