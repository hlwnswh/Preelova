package com.example.prelova

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------- Model data chat pembeli <-> penjual ----------

internal enum class StatusPesanPenjual {
    TERKIRIM,
    DILIHAT
}

internal data class PesanPenjual(
    val teks: String,
    val dariPengguna: Boolean,
    val waktu: String,
    val status: StatusPesanPenjual = StatusPesanPenjual.TERKIRIM
)

internal data class PercakapanPenjual(
    val id: String,
    val namaPenjual: String,
    val barang: String,
    val belumDibaca: Int = 0,
    val pesan: MutableList<PesanPenjual>
)

// Data contoh (belum terhubung ke database)
internal fun contohPercakapanPenjual(): List<PercakapanPenjual> = listOf(
    PercakapanPenjual(
        id = "penjual_01",
        namaPenjual = "Rina Amelia",
        barang = "Jaket Denim Pria",
        belumDibaca = 2,
        pesan = mutableStateListOf(
            PesanPenjual(
                teks = "Halo kak, jaketnya masih tersedia ya.",
                dariPengguna = false,
                waktu = "14:10",
                status = StatusPesanPenjual.DILIHAT
            ),
            PesanPenjual(
                teks = "Kalau mau COD area Bandung bisa.",
                dariPengguna = false,
                waktu = "14:11",
                status = StatusPesanPenjual.DILIHAT
            )
        )
    ),
    PercakapanPenjual(
        id = "penjual_02",
        namaPenjual = "Dimas Pratama",
        barang = "Sepatu Sneakers",
        belumDibaca = 0,
        pesan = mutableStateListOf(
            PesanPenjual(
                teks = "Kak, sepatunya masih ada?",
                dariPengguna = true,
                waktu = "11:20",
                status = StatusPesanPenjual.DILIHAT
            ),
            PesanPenjual(
                teks = "Masih ada kak, ukuran 42.",
                dariPengguna = false,
                waktu = "11:25",
                status = StatusPesanPenjual.DILIHAT
            )
        )
    ),
    PercakapanPenjual(
        id = "penjual_03",
        namaPenjual = "Siti Nurhaliza",
        barang = "Tas Ransel",
        belumDibaca = 1,
        pesan = mutableStateListOf(
            PesanPenjual(
                teks = "Halo, tasnya masih tersedia. Ada yang mau ditanyakan?",
                dariPengguna = false,
                waktu = "09:45",
                status = StatusPesanPenjual.DILIHAT
            )
        )
    )
)

private fun waktuSekarang(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

// ---------- Pintu masuk: daftar penjual atau ruang chat ----------

@Composable
internal fun SellerChatScreen(
    daftarPercakapan: MutableList<PercakapanPenjual>,
    percakapanTerpilihId: String?,
    onPilihPercakapan: (String?) -> Unit
) {
    val percakapanAktif = daftarPercakapan.find { it.id == percakapanTerpilihId }

    if (percakapanAktif != null) {
        RuangChatPenjual(
            percakapan = percakapanAktif,
            onKembali = { onPilihPercakapan(null) }
        )
    } else {
        DaftarChatPenjual(
            daftar = daftarPercakapan,
            onPilih = { id ->
                val idx = daftarPercakapan.indexOfFirst { it.id == id }
                if (idx != -1 && daftarPercakapan[idx].belumDibaca > 0) {
                    daftarPercakapan[idx] = daftarPercakapan[idx].copy(belumDibaca = 0)
                }
                onPilihPercakapan(id)
            }
        )
    }
}

// ---------- Layar 1: daftar percakapan per penjual ----------

@Composable
private fun DaftarChatPenjual(
    daftar: List<PercakapanPenjual>,
    onPilih: (String) -> Unit
) {
    var cari by rememberSaveable { mutableStateOf("") }

    val hasil = daftar.filter {
        it.namaPenjual.contains(cari.trim(), ignoreCase = true) ||
                it.barang.contains(cari.trim(), ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MainCream)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(GradasiMahogany),
                contentAlignment = Alignment.Center
            ) {
                IkonGaris(ikon = Ikon.Chat, warna = Color.White, ukuran = 23.dp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Chat",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif,
                    color = MainCocoaInk
                )
                Text(
                    text = "Pesan masuk & obrolan",
                    fontSize = 12.5.sp,
                    color = MainCocoaSubtle
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        KolomCari(
            value = cari,
            onValueChange = { cari = it },
            placeholder = "Cari penjual atau barang...",
            ikon = Ikon.Cari
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (hasil.isEmpty()) {
            Text(
                text = if (daftar.isEmpty()) "Belum ada percakapan" else "Penjual tidak ditemukan",
                color = MainCocoaSubtle,
                fontSize = 13.5.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(hasil, key = { it.id }) { percakapan ->
                BarisPercakapan(
                    percakapan = percakapan,
                    onClick = { onPilih(percakapan.id) }
                )
            }
        }
    }
}

@Composable
private fun BarisPercakapan(
    percakapan: PercakapanPenjual,
    onClick: () -> Unit
) {
    val pesanTerakhir = percakapan.pesan.lastOrNull()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MainCardBg),
        border = BorderStroke(1.dp, MainSoftLine.copy(alpha = 0.8f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarPenjual(nama = percakapan.namaPenjual, ukuran = 48)

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = percakapan.namaPenjual,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MainCocoaInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = pesanTerakhir?.waktu ?: "",
                        fontSize = 11.sp,
                        color = MainCocoaSubtle
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = percakapan.barang,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MainAccentSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = when {
                        pesanTerakhir == null -> "Belum ada pesan"
                        pesanTerakhir.dariPengguna -> "Kamu: ${pesanTerakhir.teks}"
                        else -> pesanTerakhir.teks
                    },
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MainCocoaSubtle
                )
            }

            if (percakapan.belumDibaca > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(MainAccentMain),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = percakapan.belumDibaca.toString(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun AvatarPenjual(nama: String, ukuran: Int) {
    Box(
        modifier = Modifier
            .size(ukuran.dp)
            .clip(CircleShape)
            .background(GradasiMahogany),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = nama.firstOrNull()?.uppercase() ?: "?",
            fontSize = (ukuran * 0.42f).sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = Color.White
        )
    }
}

// ---------- Layar 2: ruang chat dengan satu penjual ----------

@Composable
private fun RuangChatPenjual(
    percakapan: PercakapanPenjual,
    onKembali: () -> Unit
) {
    var inputPesan by rememberSaveable { mutableStateOf("") }
    val scrollState = rememberScrollState()
    val pesan = percakapan.pesan

    // Simulasi lokal: pesan pembeli berubah dari Terkirim -> Dilihat
    LaunchedEffect(pesan.size) {
        for (i in pesan.indices) {
            val item = pesan[i]
            if (item.dariPengguna && item.status == StatusPesanPenjual.TERKIRIM) {
                delay(1200)
                if (i in pesan.indices) {
                    pesan[i] = pesan[i].copy(status = StatusPesanPenjual.DILIHAT)
                }
            }
        }
    }

    // Otomatis turun ke pesan terbaru
    LaunchedEffect(pesan.size) {
        delay(60)
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val bisaKirim = inputPesan.trim().isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MainCream)
            .statusBarsPadding()
            .imePadding()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        // Header: tombol kembali + identitas penjual
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onKembali),
                contentAlignment = Alignment.Center
            ) {
                IkonGaris(
                    ikon = Ikon.Kanan,
                    warna = MainCocoaInk,
                    ukuran = 22.dp,
                    modifier = Modifier.rotate(180f)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            AvatarPenjual(nama = percakapan.namaPenjual, ukuran = 44)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = percakapan.namaPenjual,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif,
                    color = MainCocoaInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Penjual • ${percakapan.barang}",
                    fontSize = 12.sp,
                    color = MainCocoaSubtle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = MainSoftLine)

        // Daftar pesan
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            pesan.forEach { item ->
                val bentuk = if (item.dariPengguna) {
                    RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp)
                } else {
                    RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp)
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (item.dariPengguna) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .clip(bentuk)
                            .background(if (item.dariPengguna) MainAccentMain else MainCardBg)
                            .then(
                                if (item.dariPengguna) Modifier
                                else Modifier.border(1.dp, MainSoftLine, bentuk)
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = item.teks,
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp,
                            color = if (item.dariPengguna) Color.White else MainCocoaInk
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (item.dariPengguna) {
                                val label = when (item.status) {
                                    StatusPesanPenjual.TERKIRIM -> "Terkirim"
                                    StatusPesanPenjual.DILIHAT -> "Dilihat"
                                }
                                "${item.waktu} • $label"
                            } else {
                                item.waktu
                            },
                            fontSize = 10.sp,
                            color = if (item.dariPengguna) {
                                Color.White.copy(alpha = 0.75f)
                            } else {
                                MainCocoaSubtle
                            },
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
            }
        }

        // Kolom ketik pesan
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KolomCari(
                value = inputPesan,
                onValueChange = { inputPesan = it },
                placeholder = "Tulis pesan untuk ${percakapan.namaPenjual}...",
                ikon = null,
                tampilkanHapus = false,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MainAccentMain.copy(alpha = if (bisaKirim) 1f else 0.35f))
                    .clickable(enabled = bisaKirim) {
                        val bersih = inputPesan.trim()
                        if (bersih.isNotEmpty()) {
                            pesan.add(
                                PesanPenjual(
                                    teks = bersih,
                                    dariPengguna = true,
                                    waktu = waktuSekarang(),
                                    status = StatusPesanPenjual.TERKIRIM
                                )
                            )
                            inputPesan = ""
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                IkonGaris(Ikon.Kirim, Color.White, ukuran = 22.dp)
            }
        }
    }
}
