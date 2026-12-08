
package com.example.prelova

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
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

                var infoLogin by rememberSaveable {
                    mutableStateOf<String?>(null)
                }

                // Tombol kembali dari halaman Moderasi Admin
                BackHandler(enabled = layar == "moderasi") {
                    layar = "admin"
                }

                // Tombol kembali dari halaman Daftar
                BackHandler(enabled = layar == "register") {
                    authVm.clearState()
                    layar = "login"
                }

                // Tombol kembali dari halaman OTP
                BackHandler(enabled = layar == "otp") {
                    authVm.clearState()
                    layar = "register"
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

                        "moderasi" -> AdminDashboardScreen(
                            daftarProduk = ProdukStore.daftar,
                            onKembali = { layar = "admin" },
                            onSetujuiProduk = { id ->
                                ProdukStore.ubahStatus(id, StatusProduk.DISETUJUI)
                            },
                            onTolakProduk = { id, alasan ->
                                ProdukStore.ubahStatus(id, StatusProduk.DITOLAK, alasan)
                            }
                        )

                        "admin" -> AdminChatScreen(
                            onBukaModerasi = { layar = "moderasi" },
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

                            onGoogleLoginClick = {
                                infoLogin = "Login Google akan dihubungkan dengan autentikasi backend."
                            },

                            onAppleLoginClick = {
                                infoLogin = "Login Apple akan tersedia pada tahap berikutnya."
                            },

                            onForgotPasswordClick = {
                                infoLogin = "Fitur reset password akan dihubungkan ke email."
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
