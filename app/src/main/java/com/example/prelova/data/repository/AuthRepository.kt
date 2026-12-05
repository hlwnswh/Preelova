
package com.example.prelova.data.repository

import com.example.prelova.data.model.AuthResponse
import com.example.prelova.data.model.LoginRequest
import com.example.prelova.data.model.RegisterRequest
import com.example.prelova.data.model.VerifyOtpRequest
import com.example.prelova.data.model.ResendOtpRequest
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

    suspend fun login(
        email: String,
        password: String
    ): Result<AuthResponse> {
        return request {
            api.login(LoginRequest(email, password))
        }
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
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan. Silakan coba lagi."))
        }
    }
}
