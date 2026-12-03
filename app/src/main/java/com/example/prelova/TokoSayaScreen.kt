package com.example.prelova

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Palet sama dengan RegisterScreen & LoginScreen (Dark Mahogany Wood + Warm Cream)
private val TokoCream = Color(0xFFF9F3EA)
private val TokoCardBg = Color(0xFFFFFEFB)
private val TokoAccentDeep = Color(0xFF2B1B17)    // Dark Mahogany Wood
private val TokoAccentMain = Color(0xFF422922)    // Rich Mahogany Brown
private val TokoAccentSoft = Color(0xFF5D3C32)    // Warm Mahogany Glow
private val TokoAccentText = Color(0xFF3B241E)    // Teks & aksen mahoni pekat
private val TokoCocoaInk = Color(0xFF3E2922)
private val TokoCocoaSubtle = Color(0xFF7A635A)
private val TokoSoftLine = Color(0xFFE5D9CA)
private val TokoError = Color(0xFFB91C1C)

data class ItemTokoSaya(
    val id: String,
    val judul: String,
    val harga: String,
    val lokasi: String,
    val kategori: String,
    val deskripsi: String = "",
    val fotoUri: String? = null
)

@Composable
fun TokoSayaScreen(
    namaToko: String,
    daftarBarang: List<ItemTokoSaya>,
    onKembali: () -> Unit = {},
    onTambahBarang: () -> Unit = {},
    onHapusBarang: (String) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TokoCream)
            .statusBarsPadding()
    ) {
        // ===== Top bar =====
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 16.dp, top = 10.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onKembali,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "‹ Kembali",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TokoAccentText
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Toko Saya",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif,
                    color = TokoCocoaInk
                )
                Text(
                    text = "Toko $namaToko",
                    fontSize = 12.5.sp,
                    color = TokoCocoaSubtle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = onTambahBarang,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TokoAccentMain,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "+ Jual",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        // ===== Kartu ringkasan etalase =====
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = TokoCardBg,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Barang Aktif Dijual",
                        fontSize = 12.5.sp,
                        color = TokoCocoaSubtle
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${daftarBarang.size} produk",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TokoCocoaInk
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(TokoCream)
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "Siap Jual",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TokoAccentText
                    )
                }
            }
        }

        // ===== Konten daftar / empty state =====
        if (daftarBarang.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = TokoCardBg,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(TokoAccentDeep, TokoAccentMain, TokoAccentSoft)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Belum ada barang di Toko Saya",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TokoCocoaInk,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Tekan tombol + Jual untuk mulai mengunggah barang preloved milikmu.",
                            fontSize = 13.sp,
                            color = TokoCocoaSubtle,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = onTambahBarang,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TokoAccentMain,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = "Jual Barang Sekarang",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(daftarBarang, key = { it.id }) { item ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = TokoCardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FotoBarangPreview(
                                fotoUri = item.fotoUri,
                                modifier = Modifier
                                    .size(78.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(TokoCream)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.judul,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = TokoCocoaInk
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = item.harga,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TokoAccentText
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "${item.kategori} • ${item.lokasi}",
                                    fontSize = 12.sp,
                                    color = TokoCocoaSubtle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            TextButton(
                                onClick = { onHapusBarang(item.id) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Hapus",
                                    color = TokoError,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TokoSayaScreenPreview() {
    PrelovaAppTheme {
        TokoSayaScreen(
            namaToko = "Hilwa Hilyatun Niswah",
            daftarBarang = listOf(
                ItemTokoSaya(
                    id = "1",
                    judul = "Jaket Denim Preloved",
                    harga = "Rp 85.000",
                    lokasi = "Bandung",
                    kategori = "Fashion"
                )
            )
        )
    }
}