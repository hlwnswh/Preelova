package com.example.prelova

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Palet warna selaras dengan halaman Beranda
private val ChatBgCream = MainCream
private val ChatSurfaceWhite = MainCardBg
private val ChatEspresso = MainAccentMain
private val ChatTextSecondary = MainCocoaSubtle
private val ChatBorder = MainSoftLine
private val ChatSoftAccent = MainSand

// Warna tanda "Dilihat" (biru muda, terbaca di atas gelembung cokelat tua)
private val ChatSeenBlue = Color(0xFF9BE7FF)

/**
- A. HALAMAN PESAN (Daftar Percakapan Pengguna)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanPesanScreen(
    onPilihPercakapan: (String) -> Unit
) {
    val daftarPercakapan = ChatStore.daftarPercakapan

    Scaffold(
        containerColor = ChatBgCream,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ChatBgCream,
                    titleContentColor = ChatEspresso
                ),
                title = {
                    Text(
                        text = "Pesan & Negosiasi",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        fontSize = 24.sp,
                        color = ChatEspresso
                    )
                }
            )
        }
    ) { paddingValues ->
        if (daftarPercakapan.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ChatBgCream)
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada percakapan. Mulai chat dari detail produk!",
                    color = ChatTextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ChatBgCream)
                    .padding(paddingValues),
                contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp)
            ) {
                items(daftarPercakapan, key = { it.id }) { chat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ChatSurfaceWhite)
                            .clickable { onPilihPercakapan(chat.id) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Avatar lawan bicara
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(ChatSoftAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = ChatEspresso
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Nama lawan bicara & pesan terakhir
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = chat.namaLawanBicara,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = ChatEspresso,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = chat.waktuTerakhir,
                                    fontSize = 12.sp,
                                    color = ChatTextSecondary
                                )
                            }
                            Text(
                                text = "Produk: ${chat.namaProduk}",
                                fontSize = 12.sp,
                                color = ChatTextSecondary,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = chat.pesanTerakhir,
                                fontSize = 14.sp,
                                color = ChatEspresso.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = ChatBorder.copy(alpha = 0.65f))
                }
            }
        }
    }
}

/**
- B. HALAMAN CHAT (Ruang Percakapan Pembeli & Penjual)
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ChatBgCream),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Percakapan tidak ditemukan",
                color = ChatTextSecondary
            )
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
        // imePadding: isi layar ikut naik saat keyboard muncul
        modifier = Modifier.imePadding(),
        containerColor = ChatBgCream,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ChatBgCream,
                    navigationIconContentColor = ChatEspresso,
                    titleContentColor = ChatEspresso
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = ChatEspresso
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = percakapan.namaLawanBicara,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChatEspresso,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${percakapan.namaProduk} • ${percakapan.hargaProduk}",
                            fontSize = 12.sp,
                            color = ChatTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    FilledTonalButton(
                        onClick = { showCodDialog = true },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = ChatSoftAccent,
                            contentColor = ChatEspresso
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        IkonGaris(
                            ikon = Ikon.Lokasi,
                            warna = ChatEspresso,
                            ukuran = 16.dp
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Sepakati COD",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ChatEspresso
                        )
                    }
                }
            )
        },
        bottomBar = {
            Column(modifier = Modifier.background(ChatSurfaceWhite)) {
                HorizontalDivider(thickness = 1.dp, color = ChatBorder.copy(alpha = 0.6f))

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
                        placeholder = {
                            Text(
                                text = "Tulis pesan ke penjual...",
                                color = ChatTextSecondary.copy(alpha = 0.75f),
                                fontSize = 14.sp
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChatEspresso,
                            unfocusedBorderColor = ChatBorder,
                            focusedTextColor = ChatEspresso,
                            unfocusedTextColor = ChatEspresso,
                            cursorColor = ChatEspresso,
                            focusedContainerColor = ChatBgCream.copy(alpha = 0.45f),
                            unfocusedContainerColor = ChatBgCream.copy(alpha = 0.45f)
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (inputPesan.isNotBlank()) {
                                val teksTerkirim = inputPesan
                                ChatStore.kirimPesan(percakapan.id, teksTerkirim, isPembeli = true)
                                inputPesan = ""

                                coroutineScope.launch {
                                    delay(1200)
                                    // Pesan sampai (Diterima), lalu dibaca (Dibaca), baru dibalas
                                    ChatStore.tandaiDiterima(percakapan.id)
                                    delay(800)
                                    ChatStore.tandaiDilihat(percakapan.id)
                                    delay(600)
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
                            .background(ChatEspresso)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Kirim",
                            tint = ChatSurfaceWhite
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
                .background(ChatBgCream)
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
                        color = if (isPembeli) ChatEspresso else ChatSurfaceWhite,
                        border = if (isPembeli) null else BorderStroke(1.dp, ChatBorder),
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
                                color = if (isPembeli) ChatSurfaceWhite else ChatEspresso,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.align(Alignment.End),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = pesan.waktu,
                                    color = if (isPembeli) ChatSurfaceWhite.copy(alpha = 0.75f) else ChatTextSecondary,
                                    fontSize = 10.sp
                                )
                                // Tanda status hanya untuk pesan yang kita kirim
                                if (isPembeli) {
                                    val labelStatus = when (pesan.status) {
                                        StatusKirim.TERKIRIM -> "✓ Terkirim"
                                        StatusKirim.DITERIMA -> "✓✓ Diterima"
                                        StatusKirim.DIBACA -> "✓✓ Dibaca"
                                    }
                                    Text(
                                        text = labelStatus,
                                        color = if (pesan.status == StatusKirim.DIBACA) ChatSeenBlue
                                        else ChatSurfaceWhite.copy(alpha = 0.78f),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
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

        val dialogFieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ChatEspresso,
            unfocusedBorderColor = ChatBorder,
            focusedLabelColor = ChatEspresso,
            unfocusedLabelColor = ChatTextSecondary,
            focusedTextColor = ChatEspresso,
            unfocusedTextColor = ChatEspresso,
            cursorColor = ChatEspresso
        )

        AlertDialog(
            containerColor = ChatSurfaceWhite,
            titleContentColor = ChatEspresso,
            textContentColor = ChatEspresso,
            onDismissRequest = { showCodDialog = false },
            title = {
                Text(
                    text = "Ajukan Kesepakatan COD",
                    fontWeight = FontWeight.Bold,
                    color = ChatEspresso
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Pembayaran dilakukan tunai/langsung saat bertemu.",
                        fontSize = 13.sp,
                        color = ChatTextSecondary
                    )
                    OutlinedTextField(
                        value = lokasiCod,
                        onValueChange = { lokasiCod = it },
                        label = { Text("Lokasi Ketemuan") },
                        placeholder = { Text("Contoh: Depan Gerbang Utama") },
                        colors = dialogFieldColors
                    )
                    OutlinedTextField(
                        value = waktuCod,
                        onValueChange = { waktuCod = it },
                        label = { Text("Hari & Jam") },
                        placeholder = { Text("Contoh: Besok jam 15.30") },
                        colors = dialogFieldColors
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChatEspresso,
                        contentColor = ChatSurfaceWhite
                    ),
                    onClick = {
                        if (lokasiCod.isNotBlank() && waktuCod.isNotBlank()) {
                            val pesanKesepakatan =
                                "🤝 KESEPAKATAN COD\nProduk: ${percakapan.namaProduk} (${percakapan.hargaProduk})\nLokasi: $lokasiCod\nWaktu: $waktuCod\nPembayaran langsung saat ketemuan."
                            ChatStore.kirimPesan(percakapan.id, pesanKesepakatan, isPembeli = true)
                            showCodDialog = false

                            coroutineScope.launch {
                                delay(1000)
                                // Pesan sampai (Diterima), lalu dibaca (Dibaca), baru dibalas
                                ChatStore.tandaiDiterima(percakapan.id)
                                delay(800)
                                ChatStore.tandaiDilihat(percakapan.id)
                                delay(600)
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
                TextButton(
                    colors = ButtonDefaults.textButtonColors(contentColor = ChatEspresso),
                    onClick = { showCodDialog = false }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}