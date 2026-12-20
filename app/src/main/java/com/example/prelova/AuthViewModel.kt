
package com.example.prelova

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.prelova.data.repository.AuthRepository
import com.example.prelova.data.session.ApiSessionStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val loginSuccess: Boolean = false,
    val userName: String = "",
    val userEmail: String = "",
    val userRole: String = "user",
    val registerSuccess: Boolean = false,
    val registeredEmail: String = "",
    val otpSuccess: Boolean = false,
    val forgotPasswordSuccess: Boolean = false,
    val resetOtpSuccess: Boolean = false,
    val resetPasswordSuccess: Boolean = false
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository()
    private val sessionStore = ApiSessionStore(application)

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()
    private var restoreAttempted = false

    fun restoreSession() {
        if (restoreAttempted) return
        restoreAttempted = true

        val token = sessionStore.ambilToken()?.takeIf { it.isNotBlank() } ?: return
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)
            repository.currentUser("Bearer $token")
                .onSuccess { response ->
                    val data = response.data
                    val user = response.user ?: data?.let {
                        val id = it.idUser
                        val name = it.username
                        val email = it.email
                        if (id != null && name != null && email != null) {
                            com.example.prelova.data.model.User(id, name, email, it.role)
                        } else {
                            null
                        }
                    }

                    if (user == null) {
                        _state.value = AuthUiState(
                            errorMessage = "Data sesi dari server tidak lengkap. Silakan masuk kembali."
                        )
                    } else {
                        _state.value = AuthUiState(
                            loginSuccess = true,
                            userName = user.nama,
                            userEmail = user.email,
                            userRole = user.role ?: "user"
                        )
                    }
                }
                .onFailure {
                    _state.value = AuthUiState(
                        errorMessage = "Sesi tersimpan tidak dapat dipulihkan. Silakan masuk kembali."
                    )
                }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)

            repository.login(email.trim(), password)
                .onSuccess { response ->
                    val token = response.token
                    val user = response.user

                    if (token.isNullOrBlank() || user == null) {
                        _state.value = AuthUiState(
                            errorMessage = "Data login dari server tidak lengkap."
                        )
                    } else {
                        sessionStore.simpanToken(token)

                        _state.value = AuthUiState(
                            loginSuccess = true,
                            userName = user.nama,
                            userEmail = user.email,
                            userRole = user.role ?: "user"
                        )
                    }
                }
                .onFailure { error ->
                    _state.value = AuthUiState(
                        errorMessage = error.message ?: "Login gagal."
                    )
                }
        }
    }

    fun register(nama: String, email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)

            repository.register(nama.trim(), email.trim(), password)
                .onSuccess { response ->
                    _state.value = AuthUiState(
                        registerSuccess = true,
                        registeredEmail = email.trim(),
                        infoMessage = if (response.data?.emailSent == false) {
                            "Pendaftaran tersimpan, tetapi OTP belum terkirim. Silakan kirim ulang."
                        } else {
                            "Kode OTP telah dikirim ke email."
                        }
                    )
                }
                .onFailure { error ->
                    val errorMessage = error.message ?: "Registrasi gagal."
                    if (errorMessage.contains("belum diverifikasi", ignoreCase = true)) {
                        _state.value = AuthUiState(
                            registerSuccess = true,
                            registeredEmail = email.trim(),
                            infoMessage = "Akun ini belum diverifikasi. Kirim ulang kode OTP untuk melanjutkan."
                        )
                    } else {
                        _state.value = AuthUiState(errorMessage = errorMessage)
                    }
                }
        }
    }

    fun verifyOtp(email: String, otp: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                errorMessage = null,
                infoMessage = null
            )

            repository.verifyOtp(email.trim(), otp)
                .onSuccess { response ->
                    _state.value = AuthUiState(
                        otpSuccess = true,
                        infoMessage = response.message
                    )
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Verifikasi OTP gagal."
                    )
                }
        }
    }

    fun resendOtp(email: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                errorMessage = null,
                infoMessage = null
            )

            repository.resendOtp(email.trim())
                .onSuccess { response ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        infoMessage = response.message
                    )
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal mengirim ulang OTP."
                    )
                }
        }
    }

    fun forgotPassword(email: String) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)

            repository.forgotPassword(email.trim())
                .onSuccess { response ->
                    _state.value = AuthUiState(
                        forgotPasswordSuccess = true,
                        registeredEmail = email.trim(),
                        infoMessage = response.message
                    )
                }
                .onFailure { error ->
                    _state.value = AuthUiState(
                        errorMessage = error.message ?: "Gagal mengirim kode reset password."
                    )
                }
        }
    }

    fun verifyResetOtp(email: String, otp: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                errorMessage = null,
                infoMessage = null
            )

            repository.verifyResetOtp(email.trim(), otp)
                .onSuccess { response ->
                    _state.value = AuthUiState(
                        resetOtpSuccess = true,
                        registeredEmail = email.trim(),
                        infoMessage = response.message
                    )
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Verifikasi kode reset gagal."
                    )
                }
        }
    }

    fun resetPassword(email: String, otp: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                errorMessage = null,
                infoMessage = null
            )

            repository.resetPassword(email.trim(), otp, password)
                .onSuccess { response ->
                    _state.value = AuthUiState(
                        resetPasswordSuccess = true,
                        infoMessage = response.message
                    )
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal mengubah password."
                    )
                }
        }
    }
    fun clearState() {
        _state.value = AuthUiState()
    }

    fun logout() {
        val token = sessionStore.ambilToken()?.takeIf { it.isNotBlank() }
        sessionStore.hapusToken()
        _state.value = AuthUiState()
        if (token != null) {
            viewModelScope.launch {
                repository.logout("Bearer $token")
            }
        }
    }
}


