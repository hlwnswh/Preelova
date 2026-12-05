package com.example.prelova

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Sesuai ERD: PRODUCTS.status (pending, approved, rejected, sold) */
internal enum class StatusProduk(val label: String) {
    MENUNGGU("Menunggu"),
    DISETUJUI("Disetujui"),
    DITOLAK("Ditolak"),
    TERJUAL("Terjual")
}

internal fun warnaStatus(status: StatusProduk): Color = when (status) {
    StatusProduk.MENUNGGU -> Color(0xFFB7791F)
    StatusProduk.DISETUJUI -> Color(0xFF2F7D4F)
    StatusProduk.DITOLAK -> MainError
    StatusProduk.TERJUAL -> MainCocoaSubtle
}

@Composable
internal fun LabelStatus(status: StatusProduk, modifier: Modifier = Modifier) {
    Text(
        text = status.label,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color.White,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(warnaStatus(status))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}