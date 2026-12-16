package com.example.prelova

import android.widget.Toast
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.prelova.data.remote.*
import com.example.prelova.data.session.ApiSessionStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
private fun token(): String {
    val context = LocalContext.current
    return remember { "Bearer " + ApiSessionStore(context).ambilToken().orEmpty() }
}

/** Jalankan panggilan API; null kalau gagal. */
private suspend fun <T> aman(blok: suspend () -> T): T? = try {
    blok()
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    null
}

/** Ambil data berulang tiap 3 detik selama layar terbuka. */
@Composable
private fun <T> pantau(kunci: Any?, segar: Int = 0, ambil: suspend () -> List<T>?): List<T> {
    var data by remember(kunci) { mutableStateOf<List<T>>(emptyList()) }
    LaunchedEffect(kunci, segar) {
        while (true) {
            aman { ambil() }?.let { data = it }
            delay(3000)
        }
    }
    return data
}

private val Coklat = Color(0xFF3E241C)
private var fotoPath by mutableStateOf<String?>(null)
private val Krem = Color(0xFFF8F2E9)
private val Garis = Color(0xFFE5D8C8)

@Composable
private fun RuangChat(
    judul: String,
    pesan: List<PesanDto>,
    milikSaya: (PesanDto) -> Boolean,
    onKembali: (() -> Unit)?,
    error: String? = null,
    bantuan: Boolean = false,
    pakaiStatus: Boolean = false,
    subjudul: String? = null,
    kirim: suspend (String) -> Unit
) {
    var teks by remember { mutableStateOf("") }
    var mengirim by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val daftar = rememberLazyListState()
    LaunchedEffect(pesan.size) { if (pesan.isNotEmpty()) daftar.scrollToItem(pesan.lastIndex) }

    fun kirimkan(isi: String, dariKolom: Boolean) {
        if (mengirim) return
        mengirim = true
        scope.launch {
            try {
                kirim(isi)
                if (dariKolom) teks = ""
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(context, "Gagal kirim: ${e.message}", Toast.LENGTH_LONG).show()
            }
            mengirim = false
        }
    }

    Column(Modifier.fillMaxSize().background(Krem).statusBarsPadding().imePadding()) {
        Row(
            Modifier.fillMaxWidth().background(Coklat).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onKembali != null) TextButton(onClick = onKembali) { Text("‹", color = Color.White, fontSize = 26.sp) }
            Column {
                Text(judul, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (bantuan) Text("Bantuan akun, barang, dan transaksi", color = Garis, fontSize = 12.sp)
                else if (!subjudul.isNullOrBlank()) Text(subjudul, color = Garis, fontSize = 12.sp, maxLines = 1)
            }
        }
        if (error != null) Text(
            "Gagal memuat pesan: $error",
            color = Color(0xFFB3261E), modifier = Modifier.padding(12.dp)
        )
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 14.dp), state = daftar) {
            if (bantuan && pesan.isEmpty()) item {
                Column(Modifier.fillMaxWidth().padding(top = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("👋 Halo, ada yang bisa dibantu?", color = Coklat, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Pilih pertanyaan atau tulis pesanmu sendiri.", color = Color.Gray, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    listOf("Cara jual barang?", "Barang saya belum disetujui", "Cara bertransaksi?").forEach {
                        OutlinedButton(onClick = { kirimkan(it, false) }, enabled = !mengirim) { Text(it, color = Coklat) }
                    }
                }
            }
            items(pesan, key = { it.id }) { p ->
                val saya = milikSaya(p)
                Box(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    contentAlignment = if (saya) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (saya) Coklat else Color.White,
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(Modifier.padding(horizontal = 14.dp, vertical = 9.dp)) {
                            Text(p.teks, color = if (saya) Color.White else Coklat)
                            Row(Modifier.align(Alignment.End)) {
                                Text(p.waktu.drop(11).take(5), fontSize = 10.sp, color = Color.Gray)
                                if (saya && pakaiStatus) Text(
                                    if (p.dibaca == 1) "  ✓✓ Dibaca" else "  ✓ Terkirim",
                                    fontSize = 10.sp,
                                    color = if (p.dibaca == 1) Color(0xFF4FC3F7) else Color(0xFFB0AAA6)
                                )
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = teks,
                onValueChange = { teks = it },
                modifier = Modifier.weight(1f).border(1.dp, Garis, RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                placeholder = { Text("Tulis pesan...", color = Color.Gray) },
                maxLines = 4,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = Coklat,
                    unfocusedTextColor = Coklat,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            Spacer(Modifier.width(8.dp))
            val aktif = teks.isNotBlank() && !mengirim
            Box(
                Modifier.size(52.dp).clip(CircleShape)
                    .background(if (aktif) Coklat else Garis)
                    .clickable(enabled = aktif) { kirimkan(teks.trim(), true) },
                contentAlignment = Alignment.Center
            ) { Text("➤", color = Color.White, fontSize = 20.sp) }
        }
    }
}

/** Call Center sisi pengguna. */
@Composable
fun BantuanScreen() {
    val auth = token()
    var error by remember { mutableStateOf<String?>(null) }
    val pesan = pantau(Unit) {
        try {
            chatApi.bantuan(auth).data.also { error = null }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.message
            null
        }
    }
    RuangChat("Call Center Preelova", pesan, { it.dariAdmin == 0 }, null, error, bantuan = true, pakaiStatus = true) {
        chatApi.kirimBantuan(auth, KirimBantuan(it))
    }
}

/** Call Center sisi admin. */
@Composable
fun AdminBantuanScreen(onLogout: () -> Unit) {
    val auth = token()
    var dipilih by remember { mutableStateOf<TiketDto?>(null) }
    val tiket = dipilih
    BackHandler(enabled = tiket != null) { dipilih = null }

    if (tiket == null) {
        val daftar = pantau(Unit) { chatApi.tiket(auth).data }
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Admin Call Center", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onLogout) { Text("Keluar") }
            }
            LazyColumn {
                items(daftar, key = { it.idUser }) { t ->
                    ListItem(
                        headlineContent = { Text(t.username) },
                        supportingContent = { Text(t.pesanTerakhir, maxLines = 1) },
                        modifier = Modifier.clickable { dipilih = t }
                    )
                }
            }
        }
    } else {
        val pesan = pantau(tiket.idUser) { chatApi.bantuan(auth, tiket.idUser).data }
        RuangChat(tiket.username, pesan, { it.dariAdmin == 1 }, { dipilih = null }, pakaiStatus = true) {
            chatApi.kirimBantuan(auth, KirimBantuan(it, tiket.idUser))
        }
    }
}

/** Daftar percakapan jual beli dan isi chatnya. */
@Composable
fun PesanScreen(idAktif: String?, onPilih: (String?) -> Unit) {
    val auth = token()
    val daftar = pantau(Unit) { chatApi.daftar(auth).data }
    val id = idAktif?.toIntOrNull()

    if (id == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(12.dp)) {
            Text("Pesan", style = MaterialTheme.typography.titleLarge)
            if (daftar.isEmpty()) Text("Belum ada percakapan.")
            LazyColumn {
                items(daftar, key = { it.idChat }) { c ->
                    ListItem(
                        headlineContent = { Text("${c.lawan} • ${c.namaBarang}") },
                        supportingContent = { Text(c.pesanTerakhir ?: "Belum ada pesan", maxLines = 1) },
                        trailingContent = { if (c.belumDibaca > 0) AngkaNotif(c.belumDibaca) },
                        modifier = Modifier.clickable { onPilih(c.idChat.toString()) }
                    )
                }
            }
        }
    } else {
        var segar by remember(id) { mutableStateOf(0) }
        val pesan = pantau(id, segar) { chatApi.pesan(auth, id).data }
        val chatAktif = daftar.find { it.idChat == id }
        val judul = chatAktif?.lawan ?: "Chat"

        RuangChat(
            judul, pesan, { it.dariSaya == 1 }, { onPilih(null) },
            subjudul = chatAktif?.namaBarang,
            pakaiStatus = true
        ) {
            chatApi.kirim(auth, KirimPesan(id, it))
            segar++
        }
    }
}

@Composable
fun TombolEditProfil(nama: String, onTersimpan: (String) -> Unit) {
    val auth = token()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var buka by remember { mutableStateOf(false) }
    var isi by remember { mutableStateOf(nama) }

    TextButton(onClick = { isi = nama; buka = true }) { Text("Edit Profil") }
    if (buka) AlertDialog(
        onDismissRequest = { buka = false },
        title = { Text("Edit Profil") },
        text = {
            Column {
                AturFoto(nama.trim().take(1).uppercase())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(isi, { isi = it.take(50) }, label = { Text("Nama") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(enabled = isi.isNotBlank(), onClick = {
                scope.launch {
                    if (aman { chatApi.ubahProfil(auth, UbahProfil(isi.trim())) } != null) {
                        onTersimpan(isi.trim())
                        buka = false
                    } else Toast.makeText(context, "Gagal menyimpan", Toast.LENGTH_SHORT).show()
                }
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = { buka = false }) { Text("Batal") } }
    )
}

/** Kecilkan foto (maks. sekitar 1000 px) lalu jadikan JPEG. */
private fun siapkanFoto(context: android.content.Context, uri: Uri): MultipartBody.Part {
    val bitmap = if (Build.VERSION.SDK_INT >= 28) {
        // ImageDecoder ikut membaca rotasi foto kamera
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.setTargetSampleSize(maxOf(1, maxOf(info.size.width, info.size.height) / 1000))
        }
    } else {
        context.contentResolver.openInputStream(uri)!!.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = 4 })!!
        }
    }
    val keluaran = java.io.ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 85, keluaran)
    val isi = keluaran.toByteArray().toRequestBody("image/jpeg".toMediaType())
    return MultipartBody.Part.createFormData("foto", "profil.jpg", isi)
}

/** Foto profil di halaman Profil (hanya tampilan, diubah lewat Edit Profil). */
@Composable
fun FotoProfil(inisial: String) {
    val auth = token()
    LaunchedEffect(auth) {
        fotoPath = null
        fotoPath = aman { chatApi.fotoProfil(auth).data?.path }
    }
    BulatanFoto(inisial)
}

@Composable
private fun BulatanFoto(inisial: String) {
    Box(
        Modifier.size(88.dp).clip(CircleShape).background(Coklat),
        contentAlignment = Alignment.Center
    ) {
        Text(inisial, color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        if (fotoPath != null) FotoBarangPreview(RetrofitClient.BASE_URL + fotoPath, Modifier.fillMaxSize())
    }
}

/** Tombol tambah / ganti / hapus foto di dalam dialog Edit Profil. */
@Composable
private fun AturFoto(inisial: String) {
    val auth = token()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sibuk by remember { mutableStateOf(false) }

    val pilih = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) scope.launch {
            sibuk = true
            val baru = aman {
                val foto = withContext(Dispatchers.IO) { siapkanFoto(context, uri) }
                chatApi.unggahFoto(auth, foto).data?.path
            }
            if (baru != null) fotoPath = baru
            else Toast.makeText(context, "Gagal mengunggah foto", Toast.LENGTH_SHORT).show()
            sibuk = false
        }
    }

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        BulatanFoto(inisial)
        Row {
            TextButton(enabled = !sibuk, onClick = { pilih.launch("image/*") }) {
                Text(if (fotoPath == null) "Tambah Foto" else "Ganti Foto")
            }
            if (fotoPath != null) TextButton(enabled = !sibuk, onClick = {
                scope.launch {
                    sibuk = true
                    if (aman { chatApi.hapusFoto(auth) } != null) fotoPath = null
                    else Toast.makeText(context, "Gagal menghapus foto", Toast.LENGTH_SHORT).show()
                    sibuk = false
                }
            }) { Text("Hapus Foto", color = Color(0xFFB3261E)) }
        }
        if (sibuk) CircularProgressIndicator(Modifier.size(24.dp), color = Coklat)
    }
}

/** Jumlah akun yang pesannya belum dibaca, dicek tiap 3 detik. */
@Composable
fun pesanBelumDibaca(): Int {
    val auth = token()
    return pantau(auth) { chatApi.daftar(auth).data }.filter { it.belumDibaca > 0 }.distinctBy { it.idLawan }.size
}

/** Bulatan merah berisi angka. */
@Composable
fun AngkaNotif(jumlah: Int, modifier: Modifier = Modifier) {
    Badge(modifier, containerColor = Color(0xFFD32F2F), contentColor = Color.White) {
        Text(if (jumlah > 99) "99+" else jumlah.toString())
    }
}
