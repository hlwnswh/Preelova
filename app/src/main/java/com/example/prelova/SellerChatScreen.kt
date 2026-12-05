package com.example.prelova

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A. HALAMAN PESAN (Daftar Percakapan Pengguna)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanPesanScreen(
    onPilihPercakapan: (String) -> Unit
) {
    val daftarPercakapan = ChatStore.daftarPercakapan

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pesan & Negosiasi", fontWeight = FontWeight.Bold) }
            )
        }
    ) { paddingValues ->
        if (daftarPercakapan.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Belum ada percakapan. Mulai chat dari detail produk!", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                items(daftarPercakapan, key = { it.id }) { chat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPilihPercakapan(chat.id) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar lawan bicara
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Nama lawan bicara & pesan terakhir
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = chat.namaLawanBicara,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = chat.waktuTerakhir,
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                            Text(
                                text = "Produk: ${chat.namaProduk}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = chat.pesanTerakhir,
                                fontSize = 14.sp,
                                color = Color.DarkGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
                }
            }
        }
    }
}

/**
 * B. HALAMAN CHAT (Ruang Percakapan Pembeli & Penjual)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerChatScreen(
    percakapanId: String,
    onBack: () -> Unit
) {
    val percakapan = ChatStore.daftarPercakapan.find { it.id == percakapanId }
    var inputPesan by remember { mutableStateOf("") }
    var showCodDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    if (percakapan == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Percakapan tidak ditemukan")
        }
        return
    }

    // Auto-scroll ke pesan terbaru
    LaunchedEffect(percakapan.daftarPesan.size) {
        if (percakapan.daftarPesan.isNotEmpty()) {
            listState.animateScrollToItem(percakapan.daftarPesan.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                title = {
                    Column {
                        // Identitas lawan bicara
                        Text(percakapan.namaLawanBicara, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${percakapan.namaProduk} • ${percakapan.hargaProduk}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                actions = {
                    // Tombol untuk menyepakati COD / Ketemuan
                    FilledTonalButton(
                        onClick = { showCodDialog = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        IkonGaris(
                            ikon = Ikon.Lokasi,
                            warna = MaterialTheme.colorScheme.onSecondaryContainer,
                            ukuran = 16.dp
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Sepakati COD", fontSize = 12.sp)
                    }
                }
            )
        },
        bottomBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                // Info Catatan Preelova
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Info: Preelova tidak menggunakan pembayaran online. Sepakati COD/ketemuan langsung.",
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                // Input Kirim Pesan
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputPesan,
                        onValueChange = { inputPesan = it },
                        placeholder = { Text("Tulis pesan ke penjual...") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 3
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (inputPesan.isNotBlank()) {
                                val teksTerkirim = inputPesan
                                ChatStore.kirimPesan(percakapan.id, teksTerkirim, isPembeli = true)
                                inputPesan = ""

                                // Simulasi balasan penjual otomatis agar alur interaksi bisa langsung diuji
                                coroutineScope.launch {
                                    delay(1200)
                                    val balasan = when {
                                        teksTerkirim.contains("COD", ignoreCase = true) ->
                                            "Boleh kak! Kita bisa ketemuan sore ini jam 16.00 di area kampus/alun-alun ya."
                                        teksTerkirim.contains("nego", ignoreCase = true) ->
                                            "Boleh nego tipis kak, langsung cek barang pas ketemuan aja biar enak."
                                        else ->
                                            "Halo kak, barang ready sesuai foto. Mau ketemuan/COD kapan?"
                                    }
                                    ChatStore.kirimPesan(percakapan.id, balasan, isPembeli = false)
                                }
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Kirim",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        // Daftar Pesan Berdasarkan Urutan Waktu
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            items(percakapan.daftarPesan, key = { it.id }) { pesan ->
                val isPembeli = pesan.pengirimId == "pembeli"
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isPembeli) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        color = if (isPembeli) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isPembeli) 16.dp else 4.dp,
                            bottomEnd = if (isPembeli) 4.dp else 16.dp
                        ),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = pesan.teks,
                                color = if (isPembeli) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = pesan.waktu,
                                color = if (isPembeli) Color.White.copy(alpha = 0.75f) else Color.Gray,
                                fontSize = 10.sp,
                                modifier = Modifier.align(Alignment.End)
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog Kesepakatan COD / Bertemu Langsung
    if (showCodDialog) {
        var lokasiCod by remember { mutableStateOf("") }
        var waktuCod by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCodDialog = false },
            title = { Text("Ajukan Kesepakatan COD") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Pembayaran dilakukan tunai/langsung saat bertemu.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    OutlinedTextField(
                        value = lokasiCod,
                        onValueChange = { lokasiCod = it },
                        label = { Text("Lokasi Ketemuan") },
                        placeholder = { Text("Contoh: Depan Gerbang Utama") }
                    )
                    OutlinedTextField(
                        value = waktuCod,
                        onValueChange = { waktuCod = it },
                        label = { Text("Hari & Jam") },
                        placeholder = { Text("Contoh: Besok jam 15.30") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (lokasiCod.isNotBlank() && waktuCod.isNotBlank()) {
                            val pesanKesepakatan =
                                "🤝 KESEPAKATAN COD\nProduk: ${percakapan.namaProduk} (${percakapan.hargaProduk})\nLokasi: $lokasiCod\nWaktu: $waktuCod\nPembayaran langsung saat ketemuan."
                            ChatStore.kirimPesan(percakapan.id, pesanKesepakatan, isPembeli = true)
                            showCodDialog = false

                            coroutineScope.launch {
                                delay(1000)
                                ChatStore.kirimPesan(
                                    percakapan.id,
                                    "✅ Sepakat kak! Ditunggu di $lokasiCod pada $waktuCod ya.",
                                    isPembeli = false
                                )
                            }
                        }
                    }
                ) {
                    Text("Kirim Kesepakatan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCodDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}