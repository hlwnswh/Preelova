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

                // Selalu mulai dari halaman login saat aplikasi dibuka / di-run ulang
                LaunchedEffect(Unit) {
                    store.keluar()
                }

                var layar by rememberSaveable { mutableStateOf("login") }
                var namaUser by rememberSaveable { mutableStateOf("") }
                var emailUser by rememberSaveable { mutableStateOf("") }
                var errorLogin by rememberSaveable { mutableStateOf<String?>(null) }
                var errorDaftar by rememberSaveable { mutableStateOf<String?>(null) }
                var infoLogin by rememberSaveable { mutableStateOf<String?>(null) }
                var emailBaru by rememberSaveable { mutableStateOf("") }

                // Tombol Back di HP: dari Daftar kembali ke Login
                BackHandler(enabled = layar == "register") {
                    errorDaftar = null
                    layar = "login"
                }

                Crossfade(targetState = layar, label = "pindah_layar") { tujuan ->
                    when (tujuan) {
                        "register" -> RegisterScreen(
                            errorMessage = errorDaftar,
                            onRegisterClick = { nama, email, password ->
                                val (akun, error) = store.daftar(nama, email, password)
                                if (akun != null) {
                                    // Setelah daftar, kembali ke halaman masuk (belum login otomatis)
                                    errorDaftar = null
                                    errorLogin = null
                                    emailBaru = akun.email
                                    infoLogin = "Akun berhasil dibuat. Silakan masuk."
                                    layar = "login"
                                } else {
                                    errorDaftar = error
                                }
                            },
                            onLoginClick = {
                                errorDaftar = null
                                layar = "login"
                            }
                        )

                        "admin" -> AdminChatScreen(
                            onLogout = {
                                errorLogin = null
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
                                errorLogin = null
                                infoLogin = null
                                emailBaru = ""
                                layar = "login"
                            }
                        )

                        else -> LoginScreen(
                            errorMessage = errorLogin,
                            infoMessage = infoLogin,
                            emailAwal = emailBaru,
                            onLoginClick = { email, password, _ ->
                                val emailBersih = email.trim()
                                if (emailBersih.equals(EMAIL_ADMIN, ignoreCase = true) && password == PASSWORD_ADMIN) {
                                    errorLogin = null
                                    infoLogin = null
                                    layar = "admin"
                                } else {
                                    val (akun, error) = store.masuk(emailBersih, password)
                                    if (akun != null) {
                                        store.simpanSesi(akun.email)
                                        namaUser = akun.nama
                                        emailUser = akun.email
                                        errorLogin = null
                                        infoLogin = null
                                        layar = "home"
                                    } else {
                                        infoLogin = null
                                        errorLogin = error
                                    }
                                }
                            },
                            onGoogleLoginClick = {
                                errorLogin = null
                                infoLogin = "Login via Gmail siap dihubungkan di tahap backend."
                            },
                            onAppleLoginClick = {
                                errorLogin = null
                                infoLogin = "Login via Apple ID siap dihubungkan di tahap backend."
                            },
                            onForgotPasswordClick = {
                                errorLogin = null
                                infoLogin = "Fitur reset password akan dihubungkan ke email di tahap backend."
                            },
                            onRegisterClick = {
                                errorLogin = null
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