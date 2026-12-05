package com.example.prelova

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val opsiFilter: List<StatusProduk?> = listOf(null) + StatusProduk.values().toList()

/**
 * Toko Saya: produk milik pengguna dengan status menunggu / disetujui / ditolak / terjual.
 * Klik kartu untuk melihat detail.
 */
@Composable
internal fun TokoSayaStatusScreen(
    namaToko: String,
    daftarBarang: List<Produk>,
    onKembali: () -> Unit,
    onTambahBarang: () -> Unit,
    onLihatDetail: (String) -> Unit,
    onHapusBarang: (String) -> Unit,
    onTandaiTerjual: (String) -> Unit,
    // Hanya untuk uji coba sebelum fitur admin ada. Isi null kalau sudah tidak perlu.
    onSimulasiSetujui: ((String) -> Unit)? = null,
    onSimulasiTolak: ((String) -> Unit)? = null
) {
    var filterIdx by rememberSaveable { mutableStateOf(0) }
    var idDihapus by remember { mutableStateOf<String?>(null) }

    val filter = opsiFilter[filterIdx]
    val tampil = if (filter == null) daftarBarang else daftarBarang.filter { it.status == filter }
    val adaMenunggu = daftarBarang.any { it.status == StatusProduk.MENUNGGU }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MainCream)
            .statusBarsPadding()
    ) {
        // Header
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Toko Saya",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif,
                    color = MainCocoaInk
                )
                Text(namaToko, fontSize = 12.sp, color = MainCocoaSubtle)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(MainAccentMain)
                    .clickable(onClick = onTambahBarang)
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Text("+ Tambah", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        // Filter status
        LazyRow(
            contentPadding = PaddingValues(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(opsiFilter) { i, st ->
                val jumlah = if (st == null) daftarBarang.size else daftarBarang.count { it.status == st }
                ChipStatus(
                    label = "${st?.label ?: "Semua"} ($jumlah)",
                    aktif = i == filterIdx,
                    onClick = { filterIdx = i }
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (adaMenunggu) {
                item {
                    Text(
                        text = "Barang berstatus Menunggu belum tampil di katalog sampai disetujui admin.",
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = MainAccentText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MainSand)
                            .padding(14.dp)
                    )
                }
            }

            if (tampil.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada barang",
                        fontSize = 13.5.sp,
                        color = MainCocoaSubtle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            items(tampil, key = { it.id }) { produk ->
                KartuTokoSaya(
                    produk = produk,
                    onClick = { onLihatDetail(produk.id) },
                    onTandaiTerjual = { onTandaiTerjual(produk.id) },
                    onHapus = { idDihapus = produk.id },
                    onSimulasiSetujui = onSimulasiSetujui?.let { f -> { f(produk.id) } },
                    onSimulasiTolak = onSimulasiTolak?.let { f -> { f(produk.id) } }
                )
            }
        }
    }

    val idKonfirmasi = idDihapus
    if (idKonfirmasi != null) {
        AlertDialog(
            onDismissRequest = { idDihapus = null },
            title = { Text("Hapus barang?") },
            text = { Text("Barang akan dihapus dari tokomu.") },
            confirmButton = {
                TextButton(onClick = {
                    onHapusBarang(idKonfirmasi)
                    idDihapus = null
                }) { Text("Hapus", color = MainError) }
            },
            dismissButton = {
                TextButton(onClick = { idDihapus = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun ChipStatus(label: String, aktif: Boolean, onClick: () -> Unit) {
    val bentuk = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(bentuk)
            .background(if (aktif) MainAccentMain else Color.Transparent)
            .border(1.dp, if (aktif) MainAccentMain else MainSoftLine, bentuk)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = if (aktif) FontWeight.Bold else FontWeight.Medium,
            color = if (aktif) Color.White else MainCocoaSubtle
        )
    }
}

@Composable
private fun KartuTokoSaya(
    produk: Produk,
    onClick: () -> Unit,
    onTandaiTerjual: () -> Unit,
    onHapus: () -> Unit,
    onSimulasiSetujui: (() -> Unit)?,
    onSimulasiTolak: (() -> Unit)?
) {
    val bentuk = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(bentuk)
            .background(MainCardBg)
            .border(1.dp, MainSoftLine, bentuk)
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FotoBarangPreview(
                fotoUri = produk.fotoUri,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MainSand)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    produk.judul,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MainCocoaInk
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    produk.harga,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif,
                    color = MainAccentText
                )
                Spacer(Modifier.height(6.dp))
                LabelStatus(produk.status)
            }
        }

        if (produk.status == StatusProduk.DITOLAK && !produk.catatan.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text("Alasan: ${produk.catatan}", fontSize = 12.sp, color = MainError)
        }

        // Aksi
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            if (produk.status == StatusProduk.DISETUJUI) {
                Aksi("Tandai terjual", MainAccentMain, onTandaiTerjual)
            }
            if (produk.status == StatusProduk.MENUNGGU) {
                onSimulasiSetujui?.let { Aksi("Setujui (uji coba)", MainGold, it) }
                onSimulasiTolak?.let { Aksi("Tolak (uji coba)", MainGold, it) }
            }
            Aksi("Hapus", MainError, onHapus)
        }
    }
}

@Composable
private fun Aksi(label: String, warna: Color, onClick: () -> Unit) {
    Text(
        text = label,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.SemiBold,
        color = warna,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    )
}