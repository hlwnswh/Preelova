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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel

private const val EMAIL_ADMIN = "preelova@gmail.com"
private const val PASSWORD_ADMIN = "divaliahilwagegep11!"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PrelovaAppTheme {
                val context = LocalContext.current
                val store = remember { UserStore(context) }
                val authVm: AuthViewModel = viewModel()

                // Selalu mulai dari halaman login saat aplikasi dibuka / di-run ulang
                LaunchedEffect(Unit) {
                    store.keluar()
                }

                var layar by rememberSaveable { mutableStateOf("login") }
                var namaUser by rememberSaveable { mutableStateOf("") }
                var emailUser by rememberSaveable { mutableStateOf("") }
                var infoLogin by rememberSaveable { mutableStateOf<String?>(null) }
                var emailBaru by rememberSaveable { mutableStateOf("") }

                // Tombol Back di HP: dari Daftar kembali ke Login
                BackHandler(enabled = layar == "register") {
                    authVm.clearState()
                    layar = "login"
                }

                Crossfade(targetState = layar, label = "pindah_layar") { tujuan ->
                    when (tujuan) {
                        "register" -> RegisterRoute(
                            viewModel = authVm,
                            onRegisterSuccess = { email ->
                                // Setelah daftar, kembali ke halaman masuk (belum login otomatis)
                                emailBaru = email
                                infoLogin = "Akun berhasil dibuat. Silakan masuk."
                                layar = "login"
                            },
                            onGoToLogin = { layar = "login" }
                        )

                        "admin" -> AdminChatScreen(
                            onLogout = {
                                infoLogin = null
                                emailBaru = ""
                                layar = "login"
                            }
                        )

                        "home" -> MainScreen(
                            namaPengguna = namaUser,
                            emailPengguna = emailUser,
                            onLogout = {
                                store.keluar()
                                infoLogin = null
                                emailBaru = ""
                                layar = "login"
                            }
                        )

                        else -> LoginRoute(
                            viewModel = authVm,
                            emailAwal = emailBaru,
                            infoMessage = infoLogin,
                            interceptLogin = { email, password ->
                                val isAdmin = email.trim().equals(EMAIL_ADMIN, ignoreCase = true) &&
                                        password == PASSWORD_ADMIN
                                if (isAdmin) {
                                    infoLogin = null
                                    layar = "admin"
                                }
                                isAdmin
                            },
                            onLoginSuccess = { nama, email ->
                                store.simpanSesi(email)
                                namaUser = nama
                                emailUser = email
                                infoLogin = null
                                layar = "home"
                            },
                            onGoogleLoginClick = {
                                infoLogin = "Login via Gmail siap dihubungkan di tahap backend."
                            },
                            onAppleLoginClick = {
                                infoLogin = "Login via Apple ID siap dihubungkan di tahap backend."
                            },
                            onForgotPasswordClick = {
                                infoLogin = "Fitur reset password akan dihubungkan ke email di tahap backend."
                            },
                            onGoToRegister = {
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