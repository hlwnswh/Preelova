package com.example.prelova.data.remote

import com.example.prelova.data.model.AuthResponse
import com.example.prelova.data.model.LoginRequest
import com.example.prelova.data.model.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("auth/login.php")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/register.php")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>
}