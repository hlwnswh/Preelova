package com.example.prelova.data.model

data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(val nama: String, val email: String, val password: String)

data class User(val id: Int, val nama: String, val email: String)

data class AuthResponse(
    val success: Boolean,
    val message: String,
    val token: String? = null,
    val user: User? = null
)