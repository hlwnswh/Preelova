package com.example.prelova.data.remote

import com.example.prelova.data.model.AuthResponse
import com.example.prelova.data.model.LoginRequest
import com.example.prelova.data.model.RegisterRequest
import com.example.prelova.data.model.VerifyOtpRequest
import com.example.prelova.data.model.ResendOtpRequest
import retrofit2.Response
import com.example.prelova.data.model.CategoryResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @GET("api/categories/list.php")
    suspend fun getCategories(): Response<CategoryResponse>

    @POST("api/auth/login.php")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @POST("api/auth/register.php")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    @POST("api/auth/verify.php")
    suspend fun verifyOtp(
        @Body request: VerifyOtpRequest
    ): Response<AuthResponse>

    @POST("api/auth/resend.php")
    suspend fun resendOtp(
        @Body request: ResendOtpRequest
    ): Response<AuthResponse>
}