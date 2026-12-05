package com.example.prelova

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ---------- Palet Mahogany + Warm Cream ----------
internal val MainCream = Color(0xFFF9F3EA)
internal val MainCardBg = Color(0xFFFFFEFB)
internal val MainAccentDeep = Color(0xFF2B1B17)
internal val MainAccentMain = Color(0xFF422922)
internal val MainAccentSoft = Color(0xFF5D3C32)
internal val MainAccentText = Color(0xFF3B241E)
internal val MainCocoaInk = Color(0xFF3E2922)
internal val MainCocoaSubtle = Color(0xFF7A635A)
internal val MainSoftLine = Color(0xFFE5D9CA)
internal val MainError = Color(0xFFB91C1C)

// Aksen tambahan yang sangat halus (satu keluarga dengan mahogany)
internal val MainSand = Color(0xFFF1E6D6)
internal val MainGold = Color(0xFFC9A66B)

internal val GradasiMahogany: Brush
    get() = Brush.linearGradient(listOf(MainAccentDeep, MainAccentMain, MainAccentSoft))

// ---------- Data contoh ----------

private data class Produk(
    val id: String,
    val judul: String,
    val harga: String,
    val lokasi: String,
    val kategori: String,
    val deskripsi: String = "",
    val fotoUri: String? = null
)

private val daftarKategori = listOf("Semua", "Fashion", "Elektronik", "Buku", "Lainnya")

private val produkAwal = listOf(
    Produk("init-1", "Jaket Denim Pria", "Rp 85.000", "Bandung", "Fashion", "Jaket denim bekas layak pakai, kondisi bagus."),
    Produk("init-2", "Sepatu Sneakers", "Rp 150.000", "Jakarta", "Fashion", "Sneakers kasual nyaman dipakai sehari-hari."),
    Produk("init-3", "Tas Ransel", "Rp 70.000", "Banjar", "Fashion", "Ransel muat laptop dan keperluan kuliah."),
    Produk("init-4", "Kemeja Flanel", "Rp 45.000", "Tasikmalaya", "Fashion", "Bahan flanel adem, tidak ada robek."),
    Produk("init-5", "Headphone Bluetooth", "Rp 120.000", "Bandung", "Elektronik", "Suara jernih, baterai masih awet."),
    Produk("init-6", "Novel Bekas", "Rp 25.000", "Ciamis", "Buku", "Halaman lengkap, sampul terawat."),
    Produk("init-7", "Gitar Akustik", "Rp 350.000", "Garut", "Elektronik", "Senar aman, suara nyaring."),
    Produk("init-8", "Kamera Pocket", "Rp 500.000", "Bandung", "Elektronik", "Lensa bersih, siap pakai.")
)

private data class TabItem(val label: String, val ikon: Ikon)

private val daftarTab = listOf(
    TabItem("Beranda", Ikon.Beranda),
    TabItem("Call Center", Ikon.Telepon),
    TabItem("Chat", Ikon.Chat),
    TabItem("Profil", Ikon.Profil)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainScreen(
    namaPengguna: String = "Pengguna Preelova",
    emailPengguna: String = "email@contoh.com",
    onLogout: () -> Unit = {}
) {
    // true kalau keyboard sedang terbuka -> nav bar disembunyikan
    val keyboardTerbuka = WindowInsets.isImeVisible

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

    // Percakapan Call Center (pembeli <-> admin)
    val pesanCallCenter = remember {
        mutableStateListOf(
            PesanItem(
                teks = "Halo, ada yang bisa dibantu soal barang atau akun di Preelova?",
                dariPengguna = false,
                status = StatusChat.DILIHAT
            )
        )
    }

    // Percakapan Chat (pembeli <-> penjual): satu percakapan per penjual,
    // terpisah dari Call Center
    val daftarPercakapan = remember {
        mutableStateListOf<PercakapanPenjual>().apply { addAll(contohPercakapanPenjual()) }
    }
    var percakapanTerpilihId by rememberSaveable { mutableStateOf<String?>(null) }

    BackHandler(enabled = tabAktif == 3 && (bukaJualBarang || bukaTokoSaya)) {
        if (bukaJualBarang) {
            bukaJualBarang = false
        } else {
            bukaTokoSaya = false
        }
    }

    BackHandler(enabled = tabAktif == 2 && !mulaiDariCallCenter && percakapanTerpilihId != null) {
        percakapanTerpilihId = null
    }

    val tabTerpilih = if (tabAktif == 2 && mulaiDariCallCenter) 1 else tabAktif

    Scaffold(
        containerColor = MainCream,
        bottomBar = {
            if (!keyboardTerbuka) {
                BottomBarMelayang(
                    tabTerpilih = tabTerpilih,
                    onTabClick = { index ->
                        if (index == 1) {
                            mulaiDariCallCenter = true
                            bukaJualBarang = false
                            bukaTokoSaya = false
                            tabAktif = 2
                        } else {
                            if (index == 2) {
                                mulaiDariCallCenter = false
                                percakapanTerpilihId = null
                            }
                            if (index != 3) {
                                bukaJualBarang = false
                                bukaTokoSaya = false
                            }
                            tabAktif = index
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .fillMaxSize()
                .background(MainCream)
        ) {
            when (tabAktif) {
                0 -> BerandaScreen(
                    namaPengguna = namaPengguna,
                    daftarProduk = daftarProduk,
                    onJualCepatClick = {
                        bukaJualBarang = true
                        bukaTokoSaya = false
                        tabAktif = 3
                    }
                )
                2 -> if (mulaiDariCallCenter) {
                    ChatScreen(
                        dariCallCenter = true,
                        daftarPesan = pesanCallCenter
                    )
                } else {
                    SellerChatScreen(
                        daftarPercakapan = daftarPercakapan,
                        percakapanTerpilihId = percakapanTerpilihId,
                        onPilihPercakapan = { percakapanTerpilihId = it }
                    )
                }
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
                                jumlahBarangToko = barangTokoSaya.size,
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
                        jumlahBarangToko = barangTokoSaya.size,
                        onJualBarangClick = { bukaJualBarang = true },
                        onTokoSayaClick = { bukaTokoSaya = true },
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}

// ---------- Bottom bar melayang ----------

@Composable
private fun BottomBarMelayang(
    tabTerpilih: Int,
    onTabClick: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MainAccentMain,
            shadowElevation = 14.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                daftarTab.forEachIndexed { index, tab ->
                    NavItem(
                        tab = tab,
                        selected = tabTerpilih == index,
                        onClick = { onTabClick(index) }
                    )
                }
            }
        }
    }
}

@Composable
private fun NavItem(tab: TabItem, selected: Boolean, onClick: () -> Unit) {
    val warnaLatar by animateColorAsState(
        targetValue = if (selected) MainCream else Color.Transparent,
        label = "warnaNav"
    )

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(warnaLatar)
            .clickable(onClick = onClick)
            .padding(horizontal = if (selected) 16.dp else 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IkonGaris(
            ikon = tab.ikon,
            warna = if (selected) MainAccentText else MainCream.copy(alpha = 0.78f),
            ukuran = 22.dp
        )
        AnimatedVisibility(visible = selected) {
            Row {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tab.label,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MainAccentText,
                    maxLines = 1
                )
            }
        }
    }
}

// ---------- Tab 1: Beranda ----------

// ---------- Ikon garis tipis (digambar sendiri, tanpa library tambahan) ----------

internal enum class Ikon {
    Cari, Tutup, Beranda, Telepon, Chat, Profil, Lokasi, Tas, Toko, Keluar, Kirim, Kanan
}

@Composable
internal fun IkonGaris(
    ikon: Ikon,
    warna: Color,
    modifier: Modifier = Modifier,
    ukuran: Dp = 22.dp,
    tebal: Float = 1.8f
) {
    Canvas(modifier = modifier.size(ukuran)) {
        val s = size.minDimension / 24f
        val gaya = Stroke(width = tebal * s, cap = StrokeCap.Round, join = StrokeJoin.Round)

        fun p(x: Float, y: Float) = Offset(x * s, y * s)
        fun garis(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(warna, p(x1, y1), p(x2, y2), strokeWidth = tebal * s, cap = StrokeCap.Round)

        fun Path.m(x: Float, y: Float) = moveTo(x * s, y * s)
        fun Path.l(x: Float, y: Float) = lineTo(x * s, y * s)
        fun Path.c(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) =
            cubicTo(x1 * s, y1 * s, x2 * s, y2 * s, x3 * s, y3 * s)
        fun Path.a(kiri: Float, atas: Float, kanan: Float, bawah: Float, mulai: Float, sapu: Float) =
            arcTo(Rect(kiri * s, atas * s, kanan * s, bawah * s), mulai, sapu, false)
        fun jalur(isi: Path.() -> Unit) = drawPath(Path().apply(isi), warna, style = gaya)

        when (ikon) {
            Ikon.Cari -> {
                drawCircle(warna, 7f * s, p(11f, 11f), style = gaya)
                garis(16.2f, 16.2f, 20.5f, 20.5f)
            }
            Ikon.Tutup -> {
                garis(6f, 6f, 18f, 18f)
                garis(18f, 6f, 6f, 18f)
            }
            Ikon.Beranda -> {
                jalur { m(3f, 11f); l(12f, 3.5f); l(21f, 11f) }
                jalur { m(5.5f, 9.5f); l(5.5f, 20.5f); l(18.5f, 20.5f); l(18.5f, 9.5f) }
                jalur { m(10f, 20.5f); l(10f, 14.5f); l(14f, 14.5f); l(14f, 20.5f) }
            }
            Ikon.Telepon -> {
                jalur {
                    m(22f, 16.9f)
                    l(22f, 19.9f)
                    c(22f, 21.0f, 21.0f, 22.0f, 19.8f, 21.9f)
                    c(16.9f, 21.3f, 14.0f, 20.2f, 11.2f, 18.85f)
                    c(8.9f, 17.0f, 7.0f, 15.1f, 5.2f, 12.85f)
                    c(4.0f, 10.7f, 2.9f, 7.6f, 2.1f, 4.2f)
                    c(2.0f, 3.0f, 2.9f, 2.0f, 4.1f, 2.0f)
                    l(7.1f, 2.0f)
                    c(8.2f, 2.0f, 9.0f, 2.8f, 9.1f, 3.7f)
                    c(9.3f, 4.7f, 9.5f, 5.6f, 9.8f, 6.5f)
                    c(10.0f, 7.3f, 9.8f, 8.1f, 9.35f, 8.65f)
                    l(8.1f, 9.9f)
                    c(9.5f, 12.2f, 11.8f, 14.5f, 14.1f, 15.9f)
                    l(15.35f, 14.65f)
                    c(16.0f, 14.0f, 16.8f, 13.9f, 17.5f, 14.2f)
                    c(18.4f, 14.5f, 19.4f, 14.7f, 20.3f, 14.9f)
                    c(21.3f, 15.1f, 22.0f, 15.9f, 22.0f, 16.9f)
                    close()
                }
            }
            Ikon.Chat -> {
                jalur {
                    m(7.5f, 4f)
                    l(16.5f, 4f)
                    a(12.5f, 4f, 20.5f, 12f, 270f, 90f)
                    l(20.5f, 13f)
                    a(12.5f, 9f, 20.5f, 17f, 0f, 90f)
                    l(12f, 17f)
                    l(7.5f, 21.5f)
                    l(7.5f, 17f)
                    a(3.5f, 9f, 11.5f, 17f, 90f, 90f)
                    l(3.5f, 8f)
                    a(3.5f, 4f, 11.5f, 12f, 180f, 90f)
                    close()
                }
            }
            Ikon.Profil -> {
                drawCircle(warna, 4f * s, p(12f, 8f), style = gaya)
                jalur {
                    m(4.5f, 21f)
                    l(4.5f, 19.5f)
                    c(4.5f, 17f, 6.5f, 15f, 9f, 15f)
                    l(15f, 15f)
                    c(17.5f, 15f, 19.5f, 17f, 19.5f, 19.5f)
                    l(19.5f, 21f)
                }
            }
            Ikon.Lokasi -> {
                jalur {
                    m(12f, 21.5f)
                    c(8f, 18f, 5f, 14f, 5f, 10f)
                    a(5f, 3f, 19f, 17f, 180f, 180f)
                    c(19f, 14f, 16f, 18f, 12f, 21.5f)
                }
                drawCircle(warna, 2.5f * s, p(12f, 10f), style = gaya)
            }
            Ikon.Tas -> {
                drawRoundRect(warna, p(4.5f, 8f), Size(15f * s, 13f * s), CornerRadius(2.5f * s), style = gaya)
                drawArc(warna, 180f, 180f, false, p(8.5f, 4.5f), Size(7f * s, 7f * s), style = gaya)
            }
            Ikon.Toko -> {
                jalur { m(3.5f, 9.5f); l(5f, 4f); l(19f, 4f); l(20.5f, 9.5f); close() }
                jalur { m(5.5f, 9.5f); l(5.5f, 20.5f); l(18.5f, 20.5f); l(18.5f, 9.5f) }
                jalur { m(10f, 20.5f); l(10f, 14.5f); l(14f, 14.5f); l(14f, 20.5f) }
            }
            Ikon.Keluar -> {
                jalur {
                    m(10f, 4.5f)
                    l(6.5f, 4.5f)
                    c(5.5f, 4.5f, 5f, 5f, 5f, 6f)
                    l(5f, 18f)
                    c(5f, 19f, 5.5f, 19.5f, 6.5f, 19.5f)
                    l(10f, 19.5f)
                }
                garis(10f, 12f, 20f, 12f)
                jalur { m(16.5f, 8.5f); l(20f, 12f); l(16.5f, 15.5f) }
            }
            Ikon.Kirim -> {
                garis(12f, 19f, 12f, 5.5f)
                jalur { m(6.5f, 11f); l(12f, 5.5f); l(17.5f, 11f) }
            }
            Ikon.Kanan -> {
                jalur { m(9f, 5.5f); l(15.5f, 12f); l(9f, 18.5f) }
            }
        }
    }
}

@Composable
internal fun KolomCari(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    ikon: Ikon?,
    modifier: Modifier = Modifier,
    tampilkanHapus: Boolean = true
) {
    val bentuk = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(bentuk)
            .background(MainCardBg)
            .border(1.dp, MainSoftLine, bentuk)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (ikon != null) {
            IkonGaris(ikon, MainCocoaSubtle, ukuran = 19.dp)
            Spacer(modifier = Modifier.width(12.dp))
        }
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    fontSize = 14.sp,
                    color = MainCocoaSubtle.copy(alpha = 0.6f)
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = MainCocoaInk, fontSize = 14.sp),
                cursorBrush = SolidColor(MainAccentMain),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (tampilkanHapus && value.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .clickable { onValueChange("") },
                contentAlignment = Alignment.Center
            ) {
                IkonGaris(Ikon.Tutup, MainCocoaSubtle, ukuran = 14.dp, tebal = 2f)
            }
        }
    }
}

@Composable
private fun BerandaScreen(
    namaPengguna: String,
    daftarProduk: List<Produk>,
    onJualCepatClick: () -> Unit
) {
    var cari by rememberSaveable { mutableStateOf("") }
    var kategoriAktif by rememberSaveable { mutableStateOf("Semua") }

    val hasil = daftarProduk.filter {
        (kategoriAktif == "Semua" || it.kategori == kategoriAktif) &&
                it.judul.contains(cari.trim(), ignoreCase = true)
    }
    val namaDepan = namaPengguna.trim().substringBefore(" ").ifBlank { "kamu" }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MainCream)
            .statusBarsPadding()
    ) {
        // Header
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Halo, $namaDepan",
                        fontSize = 13.sp,
                        color = MainCocoaSubtle
                    )
                    Text(
                        text = "Preelova",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif,
                        letterSpacing = 0.5.sp,
                        color = MainCocoaInk
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MainAccentMain)
                        .clickable(onClick = onJualCepatClick)
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "+ Jual",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        // Banner
        item(span = { GridItemSpan(maxLineSpan) }) {
            BannerBeranda()
        }

        // Pencarian
        item(span = { GridItemSpan(maxLineSpan) }) {
            KolomCari(
                value = cari,
                onValueChange = { cari = it },
                placeholder = "Cari barang...",
                ikon = Ikon.Cari
            )
        }

        // Kategori
        item(span = { GridItemSpan(maxLineSpan) }) {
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

        // Judul bagian
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "Terbaru untukmu",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = MainCocoaInk
                )
                Text(
                    text = "${hasil.size} barang",
                    fontSize = 12.sp,
                    color = MainCocoaSubtle
                )
            }
        }

        if (hasil.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "Belum ada barang yang cocok",
                    color = MainCocoaSubtle,
                    fontSize = 13.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp)
                )
            }
        }

        items(hasil, key = { it.id }) { produk ->
            ProdukCard(produk)
        }
    }
}

@Composable
private fun BannerBeranda() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(GradasiMahogany)
    ) {
        // Dekorasi lingkaran halus
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 44.dp, y = (-54).dp)
                .size(160.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.06f))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-28).dp, y = 34.dp)
                .size(96.dp)
                .clip(CircleShape)
                .background(MainGold.copy(alpha = 0.16f))
        )

        Column(modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp)) {
            Text(
                text = "PRELOVED PILIHAN",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp,
                color = MainGold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Temukan cerita baru\ndari barang lama",
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Jual dan beli barang bekas berkualitas\ndi sekitarmu.",
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun KategoriChip(label: String, aktif: Boolean, onClick: () -> Unit) {
    val bentuk = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(bentuk)
            .background(if (aktif) MainAccentMain else Color.Transparent)
            .border(1.dp, if (aktif) MainAccentMain else MainSoftLine, bentuk)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 9.dp)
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
private fun ProdukCard(produk: Produk) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MainCardBg),
        border = BorderStroke(1.dp, MainSoftLine.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* TODO: buka detail produk */ }
    ) {
        Column {
            Box {
                FotoBarangPreview(
                    fotoUri = produk.fotoUri,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(MainSand)
                )
                // Label kategori di atas foto
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.9f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = produk.kategori,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MainAccentText
                    )
                }
            }
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Text(
                    text = produk.judul,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MainCocoaInk
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IkonGaris(Ikon.Lokasi, MainCocoaSubtle, ukuran = 13.dp, tebal = 2f)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = produk.lokasi,
                        fontSize = 11.5.sp,
                        color = MainCocoaSubtle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = produk.harga,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif,
                    color = MainAccentText
                )
            }
        }
    }
}

// ---------- Tab Chat ----------

@Composable
private fun ChatScreen(
    dariCallCenter: Boolean,
    daftarPesan: MutableList<PesanItem>
) {
    var inputPesan by rememberSaveable { mutableStateOf("") }
    val scrollState = rememberScrollState()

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

    // Otomatis turun ke pesan terbaru
    LaunchedEffect(daftarPesan.size) {
        delay(60)
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val bisaKirim = inputPesan.trim().isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MainCream)
            .statusBarsPadding()
            .imePadding() // <- naikkan layar chat saat keyboard muncul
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
                IkonGaris(
                    ikon = if (dariCallCenter) Ikon.Telepon else Ikon.Chat,
                    warna = Color.White,
                    ukuran = 23.dp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = if (dariCallCenter) "Call Center" else "Chat",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif,
                    color = MainCocoaInk
                )
                Text(
                    text = if (dariCallCenter) {
                        "Bantuan & layanan pelanggan Preelova"
                    } else {
                        "Pesan masuk & obrolan"
                    },
                    fontSize = 12.5.sp,
                    color = MainCocoaSubtle
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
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
            daftarPesan.forEach { pesan ->
                val bentuk = if (pesan.dariPengguna) {
                    RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp)
                } else {
                    RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp)
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (pesan.dariPengguna) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .clip(bentuk)
                            .background(if (pesan.dariPengguna) MainAccentMain else MainCardBg)
                            .then(
                                if (pesan.dariPengguna) Modifier
                                else Modifier.border(1.dp, MainSoftLine, bentuk)
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = pesan.teks,
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp,
                            color = if (pesan.dariPengguna) Color.White else MainCocoaInk
                        )
                        if (pesan.dariPengguna) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = when (pesan.status) {
                                    StatusChat.TERKIRIM -> "Terkirim"
                                    StatusChat.DILIHAT -> "Dilihat"
                                },
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.75f),
                                modifier = Modifier.align(Alignment.End)
                            )
                        }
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
                placeholder = "Tulis pesan...",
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
                contentAlignment = Alignment.Center
            ) {
                IkonGaris(Ikon.Kirim, Color.White, ukuran = 22.dp)
            }
        }
    }
}

// ---------- Tab 4: Profil ----------

@Composable
private fun ProfilScreen(
    nama: String,
    email: String,
    jumlahBarangToko: Int,
    onJualBarangClick: () -> Unit,
    onTokoSayaClick: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MainCream)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        // Kartu profil
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(GradasiMahogany)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 50.dp, y = (-50).dp)
                    .size(170.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.06f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-36).dp, y = 36.dp)
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(MainGold.copy(alpha = 0.14f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(MainCream)
                        .border(3.dp, MainGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = nama.firstOrNull()?.uppercase() ?: "?",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = MainAccentMain
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = nama,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif,
                    color = Color.White
                )
                Text(
                    text = email,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IkonGaris(Ikon.Toko, Color.White, ukuran = 15.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$jumlahBarangToko barang di toko",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "MENU",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 2.sp,
            color = MainCocoaSubtle,
            modifier = Modifier.padding(start = 6.dp, bottom = 10.dp)
        )

        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MainCardBg),
            border = BorderStroke(1.dp, MainSoftLine),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                MenuItem(
                    ikon = Ikon.Tas,
                    label = "Jual Barang",
                    deskripsi = "Pasang barang baru",
                    onClick = onJualBarangClick
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    color = MainSoftLine
                )
                MenuItem(
                    ikon = Ikon.Toko,
                    label = "Toko Saya",
                    deskripsi = "Kelola barang jualanmu",
                    onClick = onTokoSayaClick
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Tombol keluar
        val bentukKeluar = RoundedCornerShape(18.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(bentukKeluar)
                .border(1.dp, MainError.copy(alpha = 0.35f), bentukKeluar)
                .clickable(onClick = onLogout)
                .padding(vertical = 15.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IkonGaris(Ikon.Keluar, MainError, ukuran = 18.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Keluar",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MainError
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun MenuItem(
    ikon: Ikon,
    label: String,
    deskripsi: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MainSand),
            contentAlignment = Alignment.Center
        ) {
            IkonGaris(ikon, MainAccentMain, ukuran = 20.dp)
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MainCocoaInk
            )
            if (deskripsi != null) {
                Text(
                    text = deskripsi,
                    fontSize = 12.sp,
                    color = MainCocoaSubtle
                )
            }
        }
        IkonGaris(Ikon.Kanan, MainCocoaSubtle, ukuran = 18.dp)
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    PrelovaAppTheme {
        MainScreen()
    }
}