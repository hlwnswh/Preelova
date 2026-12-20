
package com.example.prelova.data.repository

import android.util.Log
import com.example.prelova.data.model.AuthResponse
import com.example.prelova.data.model.LoginRequest
import com.example.prelova.data.model.RegisterRequest
import com.example.prelova.data.model.VerifyOtpRequest
import com.example.prelova.data.model.ResendOtpRequest
import com.example.prelova.data.model.ForgotPasswordRequest
import com.example.prelova.data.model.VerifyResetRequest
import com.example.prelova.data.model.ResetPasswordRequest
import com.example.prelova.data.remote.ApiService
import com.example.prelova.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

class AuthRepository(
    private val api: ApiService = RetrofitClient.apiService
) {

    private companion object {
        const val LOG_TAG = "PreelovaAuthRepository"
    }

    suspend fun login(
        email: String,
        password: String
    ): Result<AuthResponse> {
        return request {
            api.login(LoginRequest(email, password))
        }
    }

    suspend fun currentUser(auth: String): Result<AuthResponse> = request {
        api.currentUser(auth)
    }

    suspend fun logout(auth: String): Result<AuthResponse> = request {
        api.logout(auth)
    }

    suspend fun register(
        nama: String,
        email: String,
        password: String
    ): Result<AuthResponse> {
        return request {
            api.register(RegisterRequest(nama, email, password))
        }
    }

    suspend fun verifyOtp(
        email: String,
        otp: String
    ): Result<AuthResponse> {
        return request {
            api.verifyOtp(VerifyOtpRequest(email, otp))
        }
    }

    suspend fun resendOtp(
        email: String
    ): Result<AuthResponse> {
        return request {
            api.resendOtp(ResendOtpRequest(email))
        }
    }

    suspend fun forgotPassword(
        email: String
    ): Result<AuthResponse> {
        return request {
            api.forgotPassword(ForgotPasswordRequest(email))
        }
    }

    suspend fun verifyResetOtp(
        email: String,
        otp: String
    ): Result<AuthResponse> {
        return request {
            api.verifyResetOtp(VerifyResetRequest(email, otp))
        }
    }

    suspend fun resetPassword(
        email: String,
        otp: String,
        password: String
    ): Result<AuthResponse> {
        return request {
            api.resetPassword(ResetPasswordRequest(email, otp, password))
        }
    }
    private suspend fun request(
        call: suspend () -> Response<AuthResponse>
    ): Result<AuthResponse> = withContext(Dispatchers.IO) {
        try {
            val response = call()
            val body = response.body()

            if (response.isSuccessful && body?.success == true) {
                Result.success(body)
            } else {
                val errorJson = response.errorBody()?.string()
                val errorMessage = try {
                    JSONObject(errorJson ?: "").optString(
                        "message",
                        body?.message ?: "Permintaan gagal (${response.code()})"
                    )
                } catch (_: Exception) {
                    body?.message ?: "Permintaan gagal (${response.code()})"
                }

                Result.failure(Exception(errorMessage))
            }
        } catch (e: IOException) {
            Log.e(LOG_TAG, "HTTP request failed: ${e.javaClass.simpleName}")
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet."))
        } catch (e: Exception) {
            Log.e(LOG_TAG, "HTTP response processing failed: ${e.javaClass.simpleName}")
            Result.failure(Exception(e.message ?: "Terjadi kesalahan. Silakan coba lagi."))
        }
    }
}

