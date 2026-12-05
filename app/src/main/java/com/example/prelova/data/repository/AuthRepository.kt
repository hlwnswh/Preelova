package com.example.prelova.data.repository

import com.example.prelova.UserStore
import com.example.prelova.data.model.AuthResponse
import com.example.prelova.data.model.LoginRequest
import com.example.prelova.data.model.RegisterRequest
import com.example.prelova.data.model.User
import com.example.prelova.data.remote.ApiService
import com.example.prelova.data.remote.RetrofitClient
import kotlinx.coroutines.delay
import java.io.IOException

class AuthRepository(
    private val store: UserStore,
    private val api: ApiService = RetrofitClient.apiService,
    private val useSimulasi: Boolean = true   // ganti false saat API sudah siap
) {
    suspend fun login(email: String, password: String): Result<AuthResponse> {
        if (useSimulasi) {
            delay(800)
            val (akun, error) = store.masuk(email, password)
            return if (akun != null) {
                Result.success(
                    AuthResponse(true, "Login berhasil", "token-dummy", User(0, akun.nama, akun.email))
                )
            } else {
                Result.failure(Exception(error ?: "Email atau password salah"))
            }
        }
        return try {
            val res = api.login(LoginRequest(email, password))
            val body = res.body()
            if (res.isSuccessful && body?.success == true) Result.success(body)
            else Result.failure(Exception(body?.message ?: "Login gagal"))
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(nama: String, email: String, password: String): Result<AuthResponse> {
        if (useSimulasi) {
            delay(800)
            val (akun, error) = store.daftar(nama, email, password)
            return if (akun != null) {
                Result.success(AuthResponse(true, "Registrasi berhasil"))
            } else {
                Result.failure(Exception(error ?: "Registrasi gagal"))
            }
        }
        return try {
            val res = api.register(RegisterRequest(nama, email, password))
            val body = res.body()
            if (res.isSuccessful && body?.success == true) Result.success(body)
            else Result.failure(Exception(body?.message ?: "Registrasi gagal"))
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}