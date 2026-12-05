package com.example.prelova

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LoginRoute(
    onLoginSuccess: (nama: String, email: String) -> Unit,
    onGoToRegister: () -> Unit,
    interceptLogin: (email: String, password: String) -> Boolean = { _, _ -> false },
    emailAwal: String = "",
    infoMessage: String? = null,
    onGoogleLoginClick: () -> Unit = {},
    onAppleLoginClick: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {},
    viewModel: AuthViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.loginSuccess) {
        if (state.loginSuccess) {
            val nama = state.userName
            val email = state.userEmail
            viewModel.clearState()
            onLoginSuccess(nama, email)
        }
    }

    LoginScreen(
        isLoading = state.isLoading,
        errorMessage = state.errorMessage,
        infoMessage = infoMessage,
        emailAwal = emailAwal,
        onLoginClick = { email, password, _ ->
            if (!interceptLogin(email, password)) viewModel.login(email, password)
        },
        onGoogleLoginClick = onGoogleLoginClick,
        onAppleLoginClick = onAppleLoginClick,
        onForgotPasswordClick = onForgotPasswordClick,
        onRegisterClick = {
            viewModel.clearState()
            onGoToRegister()
        }
    )
}

@Composable
fun RegisterRoute(
    onRegisterSuccess: (email: String) -> Unit,
    onGoToLogin: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.registerSuccess) {
        if (state.registerSuccess) {
            val email = state.registeredEmail
            viewModel.clearState()
            onRegisterSuccess(email)
        }
    }

    RegisterScreen(
        isLoading = state.isLoading,
        errorMessage = state.errorMessage,
        onRegisterClick = { nama, email, password ->
            viewModel.register(nama, email, password)
        },
        onLoginClick = {
            viewModel.clearState()
            onGoToLogin()
        }
    )
}