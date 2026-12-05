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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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

// Palet sama dengan Toko Saya (Dark Mahogany + Warm Cream)
private val JualCream = Color(0xFFF9F3EA)
private val JualCardBg = Color(0xFFFFFEFB)
private val JualSand = Color(0xFFF1E6D6)
private val JualAccentMain = Color(0xFF422922)
private val JualAccentText = Color(0xFF3B241E)
private val JualCocoaInk = Color(0xFF3E2922)
private val JualCocoaSubtle = Color(0xFF7A635A)
private val JualSoftLine = Color(0xFFE5D9CA)
private val JualError = Color(0xFFB91C1C)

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

@Composable
fun FotoBarangPreview(
    fotoUri: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = fotoUri) {
        value = if (fotoUri.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                try {
                    val uri = Uri.parse(fotoUri)
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }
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
            modifier = modifier.background(JualSand),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Belum ada foto dipilih",
                fontSize = 13.sp,
                color = JualCocoaSubtle
            )
        }
    }
}

@Composable
fun JualBarangScreen(
    onKembali: () -> Unit = {},
    onUploadBarang: (BarangJualan) -> Unit = {}
) {
    var fotoUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var namaBarang by rememberSaveable { mutableStateOf("") }
    var hargaInput by rememberSaveable { mutableStateOf("") }
    var kategoriTerpilih by rememberSaveable { mutableStateOf("Fashion") }
    var lokasi by rememberSaveable { mutableStateOf("") }
    var deskripsi by rememberSaveable { mutableStateOf("") }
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
        focusedBorderColor = JualAccentMain,
        unfocusedBorderColor = JualSoftLine,
        focusedLabelColor = JualAccentMain,
        unfocusedLabelColor = JualCocoaSubtle,
        focusedTextColor = JualCocoaInk,
        unfocusedTextColor = JualCocoaInk,
        focusedPlaceholderColor = JualCocoaSubtle.copy(alpha = 0.6f),
        unfocusedPlaceholderColor = JualCocoaSubtle.copy(alpha = 0.6f),
        cursorColor = JualAccentMain,
        focusedContainerColor = JualCardBg,
        unfocusedContainerColor = JualCardBg
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JualCream)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Tombol "Kembali" dihapus: pakai tombol back bawaan HP
        Text(
            text = "Jual Barang",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Serif,
            color = JualCocoaInk,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Text(
            text = "Lengkapi detail barang bekas yang ingin kamu jual",
            fontSize = 12.5.sp,
            color = JualCocoaSubtle,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = JualCardBg,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Upload Foto Barang",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = JualCocoaInk
                )
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(165.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, JualSoftLine, RoundedCornerShape(16.dp))
                        .clickable { pilihFotoLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    FotoBarangPreview(
                        fotoUri = fotoUriString,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { pilihFotoLauncher.launch("image/*") },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, JualSoftLine),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (fotoUriString != null) "Ganti Foto" else "Pilih dari Galeri",
                            color = JualAccentText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (fotoUriString != null) {
                        TextButton(onClick = { fotoUriString = null }) {
                            Text("Hapus Foto", color = JualError)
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

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Kategori",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = JualCocoaInk
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(kategoriJual) { kategori ->
                        val aktif = kategori == kategoriTerpilih
                        val bentuk = RoundedCornerShape(50)
                        Box(
                            modifier = Modifier
                                .clip(bentuk)
                                .background(if (aktif) JualAccentMain else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (aktif) JualAccentMain else JualSoftLine,
                                    bentuk
                                )
                                .clickable { kategoriTerpilih = kategori }
                                .padding(horizontal = 18.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = kategori,
                                fontSize = 12.5.sp,
                                fontWeight = if (aktif) FontWeight.Bold else FontWeight.Medium,
                                color = if (aktif) Color.White else JualCocoaSubtle
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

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
                        color = JualError,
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
                                onUploadBarang(
                                    BarangJualan(
                                        judul = judulBersih,
                                        harga = formatHargaRupiah(hargaAngka),
                                        lokasi = lokasiBersih,
                                        kategori = kategoriTerpilih,
                                        deskripsi = deskripsi.trim(),
                                        fotoUri = fotoUriString
                                    )
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JualAccentMain,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Upload Barang", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onKembali,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, JualSoftLine),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Batal", color = JualAccentText)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun JualBarangScreenPreview() {
    PrelovaAppTheme {
        JualBarangScreen()
    }
}
