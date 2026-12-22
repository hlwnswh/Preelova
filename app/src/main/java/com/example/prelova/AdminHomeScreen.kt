package com.example.prelova

import androidx.compose.runtime.Composable

@Composable
fun AdminHomeScreen(onLogout: () -> Unit) {
    AdminBantuanScreen(onLogout = onLogout)
}