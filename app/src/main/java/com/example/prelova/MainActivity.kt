package com.example.prelova

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PrelovaAppTheme {

                val authVm: AuthViewModel = viewModel()

                var layar by rememberSaveable {
                    mutableStateOf("login")
                }

                var namaUser by rememberSaveable {
                    mutableStateOf("")
                }

                var emailUser by rememberSaveable {
                    mutableStateOf("")
                }

                var emailBaru by rememberSaveable {
                    mutableStateOf("")
                }

                var resetEmail by rememberSaveable {
                    mutableStateOf("")
                }

                var resetOtp by rememberSaveable {
                    mutableStateOf("")
                }

                var infoLogin by rememberSaveable {
                    mutableStateOf<String?>(null)
                }

                LaunchedEffect(Unit) {
                    layar = "login"
                    authVm.restoreSession()
                }

                // Tombol kembali dari halaman Daftar
                BackHandler(enabled = layar == "register") {
                    authVm.clearState()
                    layar = "login"
                }

                // Tombol kembali dari halaman OTP registrasi
                BackHandler(enabled = layar == "otp") {
                    authVm.clearState()
                    layar = "register"
                }

                // Tombol kembali dari halaman lupa password
                BackHandler(enabled = layar == "forgot_password") {
                    authVm.clearState()
                    layar = "login"
                }

                // Tombol kembali dari halaman OTP reset password
                BackHandler(enabled = layar == "reset_otp") {
                    authVm.clearState()
                    layar = "forgot_password"
                }

                // Tombol kembali dari halaman password baru
                BackHandler(enabled = layar == "new_password") {
                    authVm.clearState()
                    layar = "reset_otp"
                }

                Crossfade(
                    targetState = layar,
                    label = "pindah_layar"
                ) { tujuan ->

                    when (tujuan) {

                        "register" -> RegisterRoute(
                            viewModel = authVm,
                            onRegisterSuccess = { email ->
                                emailBaru = email
                                infoLogin = null
                                layar = "otp"
                            },
                            onGoToLogin = {
                                authVm.clearState()
                                layar = "login"
                            }
                        )

                        "otp" -> OtpRoute(
                            email = emailBaru,
                            viewModel = authVm,
                            onOtpSuccess = {
                                infoLogin = "Email berhasil diverifikasi. Silakan login."
                                layar = "login"
                            },
                            onBackToRegister = {
                                layar = "register"
                            }
                        )

                        "forgot_password" -> ForgotPasswordRoute(
                            viewModel = authVm,
                            onSendSuccess = { email ->
                                resetEmail = email
                                resetOtp = ""
                                layar = "reset_otp"
                            },
                            onBackToLogin = {
                                layar = "login"
                            }
                        )

                        "reset_otp" -> ResetOtpRoute(
                            email = resetEmail,
                            viewModel = authVm,
                            onOtpSuccess = { otp ->
                                resetOtp = otp
                                layar = "new_password"
                            },
                            onBackClick = {
                                layar = "forgot_password"
                            }
                        )

                        "new_password" -> NewPasswordRoute(
                            email = resetEmail,
                            otp = resetOtp,
                            viewModel = authVm,
                            onResetSuccess = {
                                emailBaru = resetEmail
                                infoLogin = "Password berhasil diubah. Silakan login."
                                resetEmail = ""
                                resetOtp = ""
                                layar = "login"
                            },
                            onBackClick = {
                                layar = "reset_otp"
                            }
                        )

                        "admin" -> AdminHomeScreen(
                            onLogout = {
                                authVm.logout()
                                namaUser = ""
                                emailUser = ""
                                emailBaru = ""
                                infoLogin = "Kamu berhasil keluar."
                                layar = "login"
                            }
                        )

                        "home" -> MainScreen(
                            namaPengguna = namaUser,
                            emailPengguna = emailUser,
                            onLogout = {
                                authVm.logout()
                                namaUser = ""
                                emailUser = ""
                                emailBaru = ""
                                infoLogin = "Kamu berhasil keluar."
                                layar = "login"
                            }
                        )

                        else -> LoginRoute(
                            viewModel = authVm,
                            emailAwal = emailBaru,
                            infoMessage = infoLogin,

                            onLoginSuccess = { nama, email, role ->

                                namaUser = nama
                                emailUser = email
                                infoLogin = null

                                layar = if (role.equals("admin", ignoreCase = true)) {
                                    "admin"
                                } else {
                                    "home"
                                }
                            },

                            onForgotPasswordClick = {
                                authVm.clearState()
                                infoLogin = null
                                layar = "forgot_password"
                            },

                            onGoToRegister = {
                                authVm.clearState()
                                infoLogin = null
                                emailBaru = ""
                                layar = "register"
                            }
                        )
                    }
                }
            }
        }
    }
}

