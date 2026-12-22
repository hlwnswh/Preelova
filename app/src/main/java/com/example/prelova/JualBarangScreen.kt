package com.example.prelova

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

// Palet warna selaras dengan halaman Beranda
private val BerandaBgCream = Color(0xFFF7F2EA)
private val BerandaSurfaceWhite = Color(0xFFFFFFFF)
private val BerandaEspresso = Color(0xFF3A2118)
private val BerandaTextSecondary = Color(0xFF756259)
private val BerandaBorder = Color(0xFFE3D8CC)
private val BerandaPhotoPlaceholder = Color(0xFFE4D0C3)
private val BerandaErrorRed = Color(0xFFB3261E)

data class BarangJualan(
    val judul: String,
    val harga: String,
    val lokasi: String,
    val kategori: String,
    val deskripsi: String = "",
    val fotoUri: String? = null
)

private val kategoriJual = listOf("Fashion", "Elektronik", "Buku", "Lainnya")

private fun formatHargaRupiah(nilai: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
    return "Rp ${formatter.format(nilai)}"
}

// Cache sederhana supaya foto dari server tidak diunduh ulang tiap kartu digulir
private val cacheFoto = android.util.LruCache<String, Bitmap>(40)

@Composable
fun FotoBarangPreview(
    fotoUri: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = fotoUri) {
        val alamat = fotoUri.orEmpty()
        value = if (alamat.isBlank()) {
            null
        } else {
            cacheFoto.get(alamat) ?: withContext(Dispatchers.IO) {
                try {
                    val hasil = if (alamat.startsWith("http://") || alamat.startsWith("https://")) {
                        // Foto dari server Preelova
                        java.net.URL(alamat).openStream().use { stream ->
                            BitmapFactory.decodeStream(stream)
                        }
                    } else {
                        // Foto baru dipilih dari galeri
                        context.contentResolver.openInputStream(Uri.parse(alamat))?.use { stream ->
                            BitmapFactory.decodeStream(stream)
                        }
                    }
                    hasil?.also { cacheFoto.put(alamat, it) }
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap!!.asImageBitmap(),
            contentDescription = "Foto barang",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(BerandaPhotoPlaceholder),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Belum ada foto dipilih",
                fontSize = 13.sp,
                color = BerandaTextSecondary
            )
        }
    }
}

@Composable
internal fun JualBarangScreen(
    onKembali: () -> Unit = {},
    onUploadBarang: (BarangJualan) -> Unit = {},
    produkEdit: Produk? = null,
    onSimpanEdit: (BarangJualan) -> Unit = {}
) {
    var fotoUriString by rememberSaveable(produkEdit?.id) { mutableStateOf<String?>(null) }
    var namaBarang by rememberSaveable(produkEdit?.id) { mutableStateOf(produkEdit?.judul.orEmpty()) }
    var hargaInput by rememberSaveable(produkEdit?.id) { mutableStateOf(produkEdit?.harga?.filter { it.isDigit() }.orEmpty()) }
    var kategoriTerpilih by rememberSaveable(produkEdit?.id) { mutableStateOf(produkEdit?.kategori ?: "Fashion") }
    var lokasi by rememberSaveable(produkEdit?.id) { mutableStateOf(produkEdit?.lokasi.orEmpty()) }
    var deskripsi by rememberSaveable(produkEdit?.id) { mutableStateOf(produkEdit?.deskripsi.orEmpty()) }
    var pesanError by rememberSaveable { mutableStateOf<String?>(null) }

    val pilihFotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            fotoUriString = uri.toString()
            pesanError = null
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BerandaEspresso,
        unfocusedBorderColor = BerandaBorder,
        focusedLabelColor = BerandaEspresso,
        unfocusedLabelColor = BerandaTextSecondary,
        focusedPlaceholderColor = BerandaTextSecondary.copy(alpha = 0.7f),
        unfocusedPlaceholderColor = BerandaTextSecondary.copy(alpha = 0.7f),
        focusedTextColor = BerandaEspresso,
        unfocusedTextColor = BerandaEspresso,
        cursorColor = BerandaEspresso,
        focusedContainerColor = BerandaSurfaceWhite,
        unfocusedContainerColor = BerandaSurfaceWhite
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding() // layar naik saat keyboard muncul, kolom yang diketik tidak tertutup
            .background(BerandaBgCream)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        // Tombol "‹ Kembali" dihapus; judul langsung rata kiri seperti Beranda
        Text(
            text = "Jual Barang",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = BerandaEspresso,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Lengkapi detail barang bekas yang ingin kamu jual",
            fontSize = 14.sp,
            color = BerandaTextSecondary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = BerandaSurfaceWhite),
            border = BorderStroke(1.dp, BerandaBorder.copy(alpha = 0.7f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (produkEdit != null) "Foto Barang" else "Upload Foto Barang",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BerandaEspresso
                )
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(165.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(
                            width = 1.dp,
                            color = BerandaBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { pilihFotoLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    FotoBarangPreview(fotoUri = fotoUriString ?: produkEdit?.fotoUri, modifier = Modifier.fillMaxSize())
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { pilihFotoLauncher.launch("image/*") },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BerandaBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = BerandaSurfaceWhite,
                            contentColor = BerandaEspresso
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (fotoUriString != null) "Ganti Foto" else "Pilih dari Galeri",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (fotoUriString != null) {
                        TextButton(onClick = { fotoUriString = null }) {
                            Text("Hapus Foto", color = BerandaErrorRed)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = namaBarang,
                    onValueChange = {
                        namaBarang = it
                        pesanError = null
                    },
                    label = { Text("Nama Barang") },
                    placeholder = { Text("Contoh: Jaket Denim Preloved") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = hargaInput,
                    onValueChange = { teks ->
                        hargaInput = teks.filter { it.isDigit() }
                        pesanError = null
                    },
                    label = { Text("Harga (Rp)") },
                    placeholder = { Text("Contoh: 85000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Kategori",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BerandaEspresso
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(kategoriJual) { kategori ->
                        val aktif = kategori == kategoriTerpilih
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (aktif) BerandaEspresso else BerandaSurfaceWhite
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (aktif) BerandaEspresso else BerandaBorder,
                                    shape = CircleShape
                                )
                                .clickable { kategoriTerpilih = kategori }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = kategori,
                                fontSize = 13.sp,
                                fontWeight = if (aktif) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (aktif) BerandaSurfaceWhite else BerandaEspresso
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = lokasi,
                    onValueChange = {
                        lokasi = it
                        pesanError = null
                    },
                    label = { Text("Lokasi") },
                    placeholder = { Text("Contoh: Bandung") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi Barang") },
                    placeholder = { Text("Kondisi barang, minus (jika ada), kelengkapan...") },
                    minLines = 3,
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                if (pesanError != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = pesanError!!,
                        color = BerandaErrorRed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        val judulBersih = namaBarang.trim()
                        val lokasiBersih = lokasi.trim()
                        val hargaAngka = hargaInput.toLongOrNull()

                        when {
                            judulBersih.length < 3 -> {
                                pesanError = "Nama barang minimal 3 karakter."
                            }
                            hargaAngka == null || hargaAngka <= 0L -> {
                                pesanError = "Masukkan harga barang yang valid."
                            }
                            lokasiBersih.isBlank() -> {
                                pesanError = "Lokasi barang tidak boleh kosong."
                            }
                            else -> {
                                val dataBarang = BarangJualan(
                                    judul = judulBersih,
                                    harga = formatHargaRupiah(hargaAngka),
                                    lokasi = lokasiBersih,
                                    kategori = kategoriTerpilih,
                                    deskripsi = deskripsi.trim(),
                                    fotoUri = fotoUriString
                                )

                                if (produkEdit == null) {
                                    onUploadBarang(dataBarang)
                                } else {
                                    onSimpanEdit(dataBarang)
                                }
                            }
                        }
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BerandaEspresso,
                        contentColor = BerandaSurfaceWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(if (produkEdit == null) "Upload Barang" else "Simpan Perubahan", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onKembali,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, BerandaBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = BerandaSurfaceWhite,
                        contentColor = BerandaEspresso
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Batal", fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun JualBarangScreenPreview() {
    PrelovaAppTheme {
        JualBarangScreen()
    }
}