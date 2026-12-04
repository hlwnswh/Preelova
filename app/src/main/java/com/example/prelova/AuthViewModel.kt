package com.example.prelova

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.prelova.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loginSuccess: Boolean = false,
    val userName: String = "",
    val userEmail: String = "",
    val registerSuccess: Boolean = false,
    val registeredEmail: String = ""
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AuthRepository(store = UserStore(application))
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)
            repository.login(email, password)
                .onSuccess { res ->
                    _state.value = AuthUiState(
                        loginSuccess = true,
                        userName = res.user?.nama ?: "",
                        userEmail = res.user?.email ?: email
                    )
                }
                .onFailure { _state.value = AuthUiState(errorMessage = it.message) }
        }
    }

    fun register(nama: String, email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)
            repository.register(nama, email, password)
                .onSuccess {
                    _state.value = AuthUiState(registerSuccess = true, registeredEmail = email)
                }
                .onFailure { _state.value = AuthUiState(errorMessage = it.message) }
        }
    }

    fun clearState() { _state.value = AuthUiState() }
}