package com.example.prelova

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ---------- Data contoh (sementara, nanti diganti data dari database) ----------

private data class Produk(
    val id: String,
    val judul: String,
    val harga: String,
    val lokasi: String,
    val kategori: String,
    val deskripsi: String = "",
    val fotoUri: String? = null
)

private val daftarKategori = listOf("Semua", "Fashion", "Elektronik", "Buku", "Hobi", "Lainnya")

private val produkAwal = listOf(
    Produk("init-1", "Jaket Denim Pria", "Rp 85.000", "Bandung", "Fashion", "Jaket denim bekas layak pakai, kondisi bagus."),
    Produk("init-2", "Sepatu Sneakers", "Rp 150.000", "Jakarta", "Fashion", "Sneakers kasual nyaman dipakai sehari-hari."),
    Produk("init-3", "Tas Ransel", "Rp 70.000", "Banjar", "Fashion", "Ransel muat laptop dan keperluan kuliah."),
    Produk("init-4", "Kemeja Flanel", "Rp 45.000", "Tasikmalaya", "Fashion", "Bahan flanel adem, tidak ada robek."),
    Produk("init-5", "Headphone Bluetooth", "Rp 120.000", "Bandung", "Elektronik", "Suara jernih, baterai masih awet."),
    Produk("init-6", "Novel Bekas", "Rp 25.000", "Ciamis", "Buku", "Halaman lengkap, sampul terawat."),
    Produk("init-7", "Gitar Akustik", "Rp 350.000", "Garut", "Hobi", "Senar aman, suara nyaring."),
    Produk("init-8", "Kamera Pocket", "Rp 500.000", "Bandung", "Elektronik", "Lensa bersih, siap pakai.")
)

private data class TabItem(val label: String, val emoji: String)

private val daftarTab = listOf(
    TabItem("Beranda", "🏠"),
    TabItem("Call Center", "📞"),
    TabItem("Chat", "💬"),
    TabItem("Profil", "👤")
)

private enum class StatusChat {
    TERKIRIM,
    DILIHAT
}

private data class PesanItem(
    val teks: String,
    val dariPengguna: Boolean,
    val status: StatusChat = StatusChat.TERKIRIM
)

// ---------- Kerangka utama + bottom navigation ----------

@Composable
fun MainScreen(
    namaPengguna: String = "Pengguna Prelova",
    emailPengguna: String = "email@contoh.com",
    onLogout: () -> Unit = {}
) {
    var tabAktif by rememberSaveable { mutableStateOf(0) }
    var mulaiDariCallCenter by rememberSaveable { mutableStateOf(false) }
    var bukaJualBarang by rememberSaveable { mutableStateOf(false) }
    var bukaTokoSaya by rememberSaveable { mutableStateOf(false) }

    val daftarProduk = remember {
        mutableStateListOf<Produk>().apply { addAll(produkAwal) }
    }

    val barangTokoSaya = remember {
        mutableStateListOf<ItemTokoSaya>()
    }

    val daftarPesan = remember {
        mutableStateListOf(
            PesanItem(
                teks = "Halo! Ini Call Center Prelova. Ada kendala atau pertanyaan yang bisa kami bantu?",
                dariPengguna = false,
                status = StatusChat.DILIHAT
            )
        )
    }

    BackHandler(enabled = tabAktif == 3 && (bukaJualBarang || bukaTokoSaya)) {
        if (bukaJualBarang) {
            bukaJualBarang = false
        } else {
            bukaTokoSaya = false
        }
    }

    val tabTerpilih = if (tabAktif == 1) 2 else tabAktif

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                daftarTab.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = tabTerpilih == index,
                        onClick = {
                            if (index == 1) {
                                mulaiDariCallCenter = true
                                bukaJualBarang = false
                                bukaTokoSaya = false
                                tabAktif = 2
                            } else {
                                if (index == 2) mulaiDariCallCenter = false
                                if (index != 3) {
                                    bukaJualBarang = false
                                    bukaTokoSaya = false
                                }
                                tabAktif = index
                            }
                        },
                        icon = { Text(tab.emoji, fontSize = 22.sp) },
                        label = { Text(tab.label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (tabAktif) {
                0 -> BerandaScreen(daftarProduk = daftarProduk)
                2 -> ChatScreen(
                    dariCallCenter = mulaiDariCallCenter,
                    daftarPesan = daftarPesan
                )
                3 -> {
                    when {
                        bukaJualBarang -> {
                            JualBarangScreen(
                                onKembali = { bukaJualBarang = false },
                                onUploadBarang = { barangBaru ->
                                    val idBaru = System.currentTimeMillis().toString()
                                    daftarProduk.add(
                                        0,
                                        Produk(
                                            id = idBaru,
                                            judul = barangBaru.judul,
                                            harga = barangBaru.harga,
                                            lokasi = barangBaru.lokasi,
                                            kategori = barangBaru.kategori,
                                            deskripsi = barangBaru.deskripsi,
                                            fotoUri = barangBaru.fotoUri
                                        )
                                    )
                                    barangTokoSaya.add(
                                        0,
                                        ItemTokoSaya(
                                            id = idBaru,
                                            judul = barangBaru.judul,
                                            harga = barangBaru.harga,
                                            lokasi = barangBaru.lokasi,
                                            kategori = barangBaru.kategori,
                                            deskripsi = barangBaru.deskripsi,
                                            fotoUri = barangBaru.fotoUri
                                        )
                                    )
                                    bukaJualBarang = false
                                    bukaTokoSaya = false
                                    tabAktif = 0
                                }
                            )
                        }
                        bukaTokoSaya -> {
                            TokoSayaScreen(
                                namaToko = namaPengguna,
                                daftarBarang = barangTokoSaya,
                                onKembali = { bukaTokoSaya = false },
                                onTambahBarang = {
                                    bukaTokoSaya = false
                                    bukaJualBarang = true
                                },
                                onHapusBarang = { idHapus ->
                                    barangTokoSaya.removeAll { it.id == idHapus }
                                    daftarProduk.removeAll { it.id == idHapus }
                                }
                            )
                        }
                        else -> {
                            ProfilScreen(
                                nama = namaPengguna,
                                email = emailPengguna,
                                onJualBarangClick = { bukaJualBarang = true },
                                onTokoSayaClick = { bukaTokoSaya = true },
                                onLogout = onLogout
                            )
                        }
                    }
                }
                else -> {
                    ProfilScreen(
                        nama = namaPengguna,
                        email = emailPengguna,
                        onJualBarangClick = { bukaJualBarang = true },
                        onTokoSayaClick = { bukaTokoSaya = true },
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}

// ---------- Tab 1: Beranda ----------

@Composable
private fun cariFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
    cursorColor = MaterialTheme.colorScheme.primary,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface
)

@Composable
private fun BerandaScreen(daftarProduk: List<Produk>) {
    var cari by rememberSaveable { mutableStateOf("") }
    var kategoriAktif by rememberSaveable { mutableStateOf("Semua") }

    val hasil = daftarProduk.filter {
        (kategoriAktif == "Semua" || it.kategori == kategoriAktif) &&
                it.judul.contains(cari.trim(), ignoreCase = true)
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Text(
                    text = "Prelova",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Temukan barang bekas berkualitas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = cari,
                    onValueChange = { cari = it },
                    placeholder = { Text("Cari barang...") },
                    leadingIcon = { Text("🔍") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = cariFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(daftarKategori) { kategori ->
                        KategoriChip(
                            label = kategori,
                            aktif = kategori == kategoriAktif,
                            onClick = { kategoriAktif = kategori }
                        )
                    }
                }
            }
        }

        if (hasil.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "Barang tidak ditemukan",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp)
                )
            }
        }

        items(hasil, key = { it.id }) { produk ->
            ProdukCard(produk)
        }
    }
}

@Composable
private fun KategoriChip(label: String, aktif: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (aktif) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surface
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (aktif) FontWeight.Bold else FontWeight.Medium,
            color = if (aktif) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProdukCard(produk: Produk) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* TODO: buka detail produk */ }
    ) {
        Column {
            FotoBarangPreview(
                fotoUri = produk.fotoUri,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = produk.judul,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = produk.harga,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "📍 ${produk.lokasi}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ---------- Tab Chat (juga dibuka langsung dari tombol Call Center) ----------

@Composable
private fun ChatScreen(
    dariCallCenter: Boolean,
    daftarPesan: MutableList<PesanItem>
) {
    var inputPesan by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(daftarPesan.size, dariCallCenter) {
        for (i in daftarPesan.indices) {
            val item = daftarPesan[i]
            if (item.status == StatusChat.TERKIRIM) {
                if (item.dariPengguna) {
                    delay(1200)
                }
                if (i in daftarPesan.indices) {
                    daftarPesan[i] = daftarPesan[i].copy(status = StatusChat.DILIHAT)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = if (dariCallCenter) "📞 Chat Call Center" else "💬 Chat",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = if (dariCallCenter) {
                "Terhubung dengan layanan bantuan Prelova"
            } else {
                "Pesan & bantuan aplikasi Prelova"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            daftarPesan.forEach { pesan ->
                val statusLabel = when (pesan.status) {
                    StatusChat.TERKIRIM -> "Terkirim"
                    StatusChat.DILIHAT -> "Dilihat"
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (pesan.dariPengguna) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (pesan.dariPengguna) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = pesan.teks,
                                color = if (pesan.dariPengguna) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = statusLabel,
                                fontSize = 10.sp,
                                color = if (pesan.dariPengguna) {
                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputPesan,
                onValueChange = { inputPesan = it },
                placeholder = { Text("Tulis pesan...") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = cariFieldColors(),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    val bersih = inputPesan.trim()
                    if (bersih.isNotEmpty()) {
                        daftarPesan.add(
                            PesanItem(
                                teks = bersih,
                                dariPengguna = true,
                                status = StatusChat.TERKIRIM
                            )
                        )
                        inputPesan = ""
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.height(52.dp)
            ) {
                Text("Kirim", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ---------- Tab 4: Profil ----------

@Composable
private fun ProfilScreen(
    nama: String,
    email: String,
    onJualBarangClick: () -> Unit,
    onTokoSayaClick: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = nama.firstOrNull()?.uppercase() ?: "?",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = nama,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = email,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                MenuItem(
                    emoji = "🛍️",
                    label = "Jual Barang",
                    onClick = onJualBarangClick
                )
                Garis()
                MenuItem(
                    emoji = "🏪",
                    label = "Toko Saya",
                    onClick = onTokoSayaClick
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            MenuItem(
                emoji = "🚪",
                label = "Keluar",
                warna = MaterialTheme.colorScheme.error,
                onClick = onLogout
            )
        }
    }
}

@Composable
private fun MenuItem(
    emoji: String,
    label: String,
    warna: Color = MaterialTheme.colorScheme.onBackground,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 20.sp)
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = warna,
            modifier = Modifier.weight(1f)
        )
        Text("›", fontSize = 22.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Garis() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
    )
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    PrelovaAppTheme {
        MainScreen()
    }
}