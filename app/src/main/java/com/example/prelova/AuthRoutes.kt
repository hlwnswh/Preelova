
package com.example.prelova

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LoginRoute(
    onLoginSuccess: (nama: String, email: String, role: String) -> Unit,
    onGoToRegister: () -> Unit,
    interceptLogin: (email: String, password: String) -> Boolean = { _, _ -> false },
    emailAwal: String = "",
    infoMessage: String? = null,
    onForgotPasswordClick: () -> Unit = {},
    viewModel: AuthViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.loginSuccess) {
        if (state.loginSuccess) {
            val nama = state.userName
            val email = state.userEmail
            val role = state.userRole
            viewModel.clearState()
            onLoginSuccess(nama, email, role)
        }
    }

    LoginScreen(
        isLoading = state.isLoading,
        errorMessage = state.errorMessage,
        infoMessage = infoMessage,
        emailAwal = emailAwal,
        onLoginClick = { email, password ->
            if (!interceptLogin(email, password)) {
                viewModel.login(email, password)
            }
        },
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

@Composable
fun OtpRoute(
    email: String,
    onOtpSuccess: () -> Unit,
    onBackToRegister: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.otpSuccess) {
        if (state.otpSuccess) {
            viewModel.clearState()
            onOtpSuccess()
        }
    }

    OtpVerificationScreen(
        email = email,
        isLoading = state.isLoading,
        errorMessage = state.errorMessage,
        infoMessage = state.infoMessage,
        onVerifyClick = { otp ->
            viewModel.verifyOtp(email, otp)
        },
        onResendClick = {
            viewModel.resendOtp(email)
        },
        onBackClick = {
            viewModel.clearState()
            onBackToRegister()
        }
    )
}


@Composable
fun ForgotPasswordRoute(
    onSendSuccess: (email: String) -> Unit,
    onBackToLogin: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.forgotPasswordSuccess) {
        if (state.forgotPasswordSuccess) {
            val email = state.registeredEmail
            onSendSuccess(email)
        }
    }

    ForgotPasswordScreen(
        isLoading = state.isLoading,
        errorMessage = state.errorMessage,
        onSendClick = { email ->
            viewModel.forgotPassword(email)
        },
        onBackClick = {
            viewModel.clearState()
            onBackToLogin()
        }
    )
}

@Composable
fun ResetOtpRoute(
    email: String,
    onOtpSuccess: (String) -> Unit,
    onBackClick: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var enteredOtp by remember { mutableStateOf("") }

    LaunchedEffect(state.resetOtpSuccess) {
        if (state.resetOtpSuccess) {
            val verifiedOtp = enteredOtp
            viewModel.clearState()
            onOtpSuccess(verifiedOtp)
        }
    }

    ResetPasswordOtpScreen(
        email = email,
        isLoading = state.isLoading,
        errorMessage = state.errorMessage,
        infoMessage = state.infoMessage,
        onVerifyClick = { otp ->
            enteredOtp = otp
            viewModel.verifyResetOtp(email, otp)
        },
        onBackClick = {
            viewModel.clearState()
            onBackClick()
        }
    )
}
@Composable
fun NewPasswordRoute(
    email: String,
    otp: String,
    onResetSuccess: () -> Unit,
    onBackClick: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.resetPasswordSuccess) {
        if (state.resetPasswordSuccess) {
            viewModel.clearState()
            onResetSuccess()
        }
    }

    NewPasswordScreen(
        isLoading = state.isLoading,
        errorMessage = state.errorMessage,
        onResetClick = { password ->
            viewModel.resetPassword(email, otp, password)
        },
        onBackClick = {
            viewModel.clearState()
            onBackClick()
        }
    )
}

