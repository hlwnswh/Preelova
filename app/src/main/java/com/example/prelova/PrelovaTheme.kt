package com.example.prelova

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Palet warna Prelova (diambil dari logo)
val PrelovaKrem = Color(0xFFF2E6CD)      // latar belakang
val PrelovaCokelatLogo = Color(0xFFB1836C) // warna asli logo
val PrelovaCokelat = Color(0xFF98694F)   // cokelat sedikit lebih tua untuk tombol/teks (lebih terbaca)
val PrelovaCokelatTua = Color(0xFF3E2E26) // teks utama
val PrelovaCokelatSedang = Color(0xFF6B5446) // teks sekunder

private val PrelovaColors = lightColorScheme(
    primary = PrelovaCokelat,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8D2C3),
    onPrimaryContainer = PrelovaCokelatTua,
    secondary = PrelovaCokelatLogo,
    onSecondary = Color.White,
    background = PrelovaKrem,
    onBackground = PrelovaCokelatTua,
    surface = Color(0xFFFAF3E3),
    onSurface = PrelovaCokelatTua,
    surfaceVariant = Color(0xFFE9DCC3),
    onSurfaceVariant = PrelovaCokelatSedang,
    outline = PrelovaCokelatLogo,
    error = Color(0xFFB3261E)
)

@Composable
fun PrelovaAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PrelovaColors,
        content = content
    )
}
