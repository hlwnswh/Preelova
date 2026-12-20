
package com.example.prelova.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    @SerializedName("username")
    val nama: String,
    val email: String,
    val password: String
)

data class VerifyOtpRequest(
    val email: String,
    val otp: String
)

data class ResendOtpRequest(
    val email: String
)

data class User(
    @SerializedName("id_user")
    val id: Int,
    @SerializedName("username")
    val nama: String,
    val email: String,
    val role: String? = null
)

data class AuthData(
    val token: String? = null,
    @SerializedName("expires_at")
    val expiresAt: String? = null,
    val user: User? = null,
    @SerializedName("id_user")
    val idUser: Int? = null,
    @SerializedName("username")
    val username: String? = null,
    val email: String? = null,
    val role: String? = null,
    @SerializedName("email_sent")
    val emailSent: Boolean? = null
)

data class AuthResponse(
    val success: Boolean,
    val message: String,
    val data: AuthData? = null
) {
    val token: String?
        get() = data?.token

    val user: User?
        get() = data?.user
}

data class ForgotPasswordRequest(
    val email: String
)

data class VerifyResetRequest(
    val email: String,
    val otp: String
)

data class ResetPasswordRequest(
    val email: String,
    val otp: String,
    val password: String
)
