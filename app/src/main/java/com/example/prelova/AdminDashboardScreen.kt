package com.example.prelova

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private enum class FilterAdmin(val label: String) {
    MENUNGGU("Menunggu"),
    DISETUJUI("Disetujui"),
    DITOLAK("Ditolak"),
    SEMUA("Semua")
}

@Composable
internal fun AdminDashboardScreen(
    daftarProduk: List<Produk>,
    onKembali: () -> Unit,
    onSetujuiProduk: (String) -> Unit,
    onTolakProduk: (String, String) -> Unit
) {
    var filterAktif by remember { mutableStateOf(FilterAdmin.MENUNGGU) }
    var produkTerpilihId by remember { mutableStateOf<String?>(null) }
    var produkDitolakTarget by remember { mutableStateOf<Produk?>(null) }
    var alasanPenolakan by remember { mutableStateOf("") }
    var errorAlasan by remember { mutableStateOf(false) }

    val produkTerpilih = daftarProduk.firstOrNull { it.id == produkTerpilihId }

    BackHandler(enabled = produkTerpilih != null) {
        produkTerpilihId = null
    }

    val daftarTampil = remember(daftarProduk.toList(), filterAktif) {
        when (filterAktif) {
            FilterAdmin.MENUNGGU -> daftarProduk.filter { it.status == StatusProduk.MENUNGGU }
            FilterAdmin.DISETUJUI -> daftarProduk.filter { it.status == StatusProduk.DISETUJUI }
            FilterAdmin.DITOLAK -> daftarProduk.filter { it.status == StatusProduk.DITOLAK }
            FilterAdmin.SEMUA -> daftarProduk.toList()
        }
    }

    // Jika admin sedang memeriksa detail & foto satu produk
    if (produkTerpilih != null) {
        DetailReviewAdmin(
            produk = produkTerpilih,
            onKembali = { produkTerpilihId = null },
            onSetujui = {
                onSetujuiProduk(produkTerpilih.id)
                produkTerpilihId = null
            },
            onBukaFormTolak = {
                alasanPenolakan = produkTerpilih.catatan.orEmpty()
                errorAlasan = false
                produkDitolakTarget = produkTerpilih
            }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MainCream)
                .statusBarsPadding()
        ) {
            // Header Dashboard Admin
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MainCardBg)
                        .border(1.dp, MainSoftLine, CircleShape)
                        .clickable(onClick = onKembali),
                    contentAlignment = Alignment.Center
                ) {
                    IkonGaris(Ikon.Kanan, MainCocoaInk, modifier = Modifier.rotate(180f), ukuran = 18.dp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Dashboard Admin",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif,
                        color = MainCocoaInk
                    )
                    Text(
                        text = "Moderasi & persetujuan barang pengguna",
                        fontSize = 12.sp,
                        color = MainCocoaSubtle
                    )
                }
            }

            // Chip Filter Status Pengajuan
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(FilterAdmin.entries) { filter ->
                    val aktif = filter == filterAktif
                    val jumlah = when (filter) {
                        FilterAdmin.MENUNGGU -> daftarProduk.count { it.status == StatusProduk.MENUNGGU }
                        FilterAdmin.DISETUJUI -> daftarProduk.count { it.status == StatusProduk.DISETUJUI }
                        FilterAdmin.DITOLAK -> daftarProduk.count { it.status == StatusProduk.DITOLAK }
                        FilterAdmin.SEMUA -> daftarProduk.size
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (aktif) MainAccentMain else MainCardBg)
                            .border(
                                1.dp,
                                if (aktif) MainAccentMain else MainSoftLine,
                                RoundedCornerShape(50)
                            )
                            .clickable { filterAktif = filter }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "${filter.label} ($jumlah)",
                            fontSize = 12.5.sp,
                            fontWeight = if (aktif) FontWeight.Bold else FontWeight.Medium,
                            color = if (aktif) Color.White else MainCocoaInk
                        )
                    }
                }
            }

            if (daftarTampil.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tidak ada produk pada kategori ${filterAktif.label.lowercase()}",
                        color = MainCocoaSubtle,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(daftarTampil, key = { it.id }) { produk ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MainCardBg),
                            border = BorderStroke(1.dp, MainSoftLine),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { produkTerpilihId = produk.id }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FotoBarangPreview(
                                        fotoUri = produk.fotoUri,
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MainSand)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        LabelStatus(produk.status)
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = produk.judul,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MainCocoaInk
                                        )
                                        Text(
                                            text = "${produk.harga} • ${produk.lokasi}",
                                            fontSize = 12.5.sp,
                                            color = MainAccentText,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Penjual: ${produk.namaPenjual}",
                                            fontSize = 12.sp,
                                            color = MainCocoaSubtle
                                        )
                                    }
                                }

                                if (produk.status == StatusProduk.DITOLAK && !produk.catatan.isNullOrBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "Alasan ditolak: ${produk.catatan}",
                                        fontSize = 12.sp,
                                        color = MainError,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MainError.copy(alpha = 0.08f))
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }

                                Spacer(Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Tombol Tolak
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MainError.copy(alpha = 0.1f))
                                            .border(1.dp, MainError.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                            .clickable {
                                                alasanPenolakan = produk.catatan.orEmpty()
                                                errorAlasan = false
                                                produkDitolakTarget = produk
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Tolak",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = MainError
                                        )
                                    }

                                    // Tombol Setujui
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MainAccentMain)
                                            .clickable { onSetujuiProduk(produk.id) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Setujui",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog Input Alasan Penolakan Produk
    val targetTolak = produkDitolakTarget
    if (targetTolak != null) {
        AlertDialog(
            onDismissRequest = { produkDitolakTarget = null },
            containerColor = MainCardBg,
            title = {
                Text(
                    text = "Tolak Produk",
                    fontWeight = FontWeight.Bold,
                    color = MainCocoaInk
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Berikan alasan penolakan untuk \"${targetTolak.judul}\":",
                        fontSize = 13.sp,
                        color = MainCocoaSubtle
                    )
                    OutlinedTextField(
                        value = alasanPenolakan,
                        onValueChange = {
                            alasanPenolakan = it
                            errorAlasan = false
                        },
                        isError = errorAlasan,
                        placeholder = { Text("Contoh: Foto buram atau harga tidak wajar") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (errorAlasan) {
                        Text(
                            text = "Alasan penolakan wajib diisi.",
                            fontSize = 12.sp,
                            color = MainError
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (alasanPenolakan.isBlank()) {
                            errorAlasan = true
                        } else {
                            onTolakProduk(targetTolak.id, alasanPenolakan.trim())
                            produkDitolakTarget = null
                            if (produkTerpilihId == targetTolak.id) {
                                produkTerpilihId = null
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MainError)
                ) {
                    Text("Kirim Penolakan", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { produkDitolakTarget = null }) {
                    Text("Batal", color = MainCocoaSubtle)
                }
            }
        )
    }
}

@Composable
private fun DetailReviewAdmin(
    produk: Produk,
    onKembali: () -> Unit,
    onSetujui: () -> Unit,
    onBukaFormTolak: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MainCream)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MainCardBg)
                    .border(1.dp, MainSoftLine, CircleShape)
                    .clickable(onClick = onKembali),
                contentAlignment = Alignment.Center
            ) {
                IkonGaris(Ikon.Kanan, MainCocoaInk, modifier = Modifier.rotate(180f), ukuran = 18.dp)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Periksa Pengajuan Produk",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Serif,
                color = MainCocoaInk
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FotoBarangPreview(
                fotoUri = produk.fotoUri,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MainSand)
            )

            LabelStatus(produk.status)

            Text(
                text = produk.judul,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = MainCocoaInk
            )
            Text(
                text = produk.harga,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MainAccentText
            )
            Text(
                text = "Kategori: ${produk.kategori} • Lokasi: ${produk.lokasi}",
                fontSize = 13.sp,
                color = MainCocoaSubtle
            )
            Text(
                text = "Diajukan oleh: ${produk.namaPenjual} (${produk.emailPenjual.ifBlank { "-" }})",
                fontSize = 13.sp,
                color = MainCocoaSubtle
            )

            HorizontalDivider(color = MainSoftLine)

            Text("Deskripsi", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MainCocoaInk)
            Text(
                text = produk.deskripsi.ifBlank { "-" },
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = MainCocoaInk
            )

            if (!produk.catatan.isNullOrBlank()) {
                Text(
                    text = "Catatan sebelumnya: ${produk.catatan}",
                    fontSize = 13.sp,
                    color = MainError,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MainError.copy(alpha = 0.08f))
                        .padding(12.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MainError.copy(alpha = 0.12f))
                    .clickable(onClick = onBukaFormTolak),
                contentAlignment = Alignment.Center
            ) {
                Text("Tolak", fontWeight = FontWeight.Bold, color = MainError)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MainAccentMain)
                    .clickable(onClick = onSetujui),
                contentAlignment = Alignment.Center
            ) {
                Text("Setujui Produk", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}