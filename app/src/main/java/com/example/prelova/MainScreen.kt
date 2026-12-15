package com.example.prelova

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.prelova.data.model.ProductDto
import com.example.prelova.data.repository.ProductRepository
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.runtime.produceState
import com.example.prelova.data.remote.RetrofitClient
import kotlinx.coroutines.CancellationException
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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

internal data class Produk(
    val id: String,
    val judul: String,
    val harga: String,
    val lokasi: String,
    val kategori: String,
    val deskripsi: String = "",
    val fotoUri: String? = null,
    val namaPenjual: String = "Penjual Preelova",
    val emailPenjual: String = "",
    val status: StatusProduk = StatusProduk.DISETUJUI,
    val catatan: String? = null
)

// Cadangan kalau API belum bisa dihubungi
private val kategoriCadangan = listOf("Semua", "Fashion", "Elektronik", "Buku", "Lainnya")

/**
 * Daftar produk yang dimuat dari server (API Preelova).
 * Isinya: katalog publik (disetujui) + produk milik penjual yang sedang login,
 * atau semua produk bila yang login adalah admin.
 */
internal object ProdukStore {
    val daftar = mutableStateListOf<Produk>()

    /** id produk yang difavoritkan user yang sedang login (dari tabel favorites di server) */
    val favoritIds = mutableStateListOf<String>()

    private var repoCache: ProductRepository? = null

    private fun repo(context: Context): ProductRepository =
        repoCache ?: ProductRepository(context.applicationContext).also { repoCache = it }

    private fun statusDariApi(status: String): StatusProduk = when (status) {
        "approved" -> StatusProduk.DISETUJUI
        "rejected" -> StatusProduk.DITOLAK
        "sold" -> StatusProduk.TERJUAL
        else -> StatusProduk.MENUNGGU
    }

    private fun formatRupiah(nilai: Double): String {
        val format = NumberFormat.getNumberInstance(Locale("id", "ID"))
        return "Rp ${format.format(nilai.toLong())}"
    }

    private fun ProductDto.keProduk(emailSaya: String? = null): Produk = Produk(
        id = id.toString(),
        judul = namaBarang,
        harga = formatRupiah(harga),
        lokasi = lokasi,
        kategori = kategori ?: "Lainnya",
        deskripsi = deskripsi.orEmpty(),
        fotoUri = foto?.firstOrNull()?.let { RetrofitClient.BASE_URL + it },
        namaPenjual = namaPenjual ?: "Penjual Preelova",
        emailPenjual = emailSaya ?: emailPenjual.orEmpty().trim().lowercase(),
        status = statusDariApi(status),
        catatan = catatan
    )

    /** Ambil ulang data dari server. Mengembalikan pesan error, atau null kalau berhasil. */
    suspend fun muat(context: Context, emailSaya: String, sebagaiAdmin: Boolean): String? {
        val r = repo(context)
        val peta = LinkedHashMap<String, Produk>()
        var error: String? = null

        r.katalog()
            .onSuccess { list -> list.forEach { peta[it.id.toString()] = it.keProduk() } }
            .onFailure { error = it.message }

        if (sebagaiAdmin) {
            r.semuaUntukAdmin()
                .onSuccess { list -> list.forEach { peta[it.id.toString()] = it.keProduk() } }
                .onFailure { error = it.message }
        } else if (emailSaya.isNotBlank()) {
            r.milikku()
                .onSuccess { list ->
                    list.forEach { peta[it.id.toString()] = it.keProduk(emailSaya) }
                }
                .onFailure { error = it.message }
        }

        // Favorit milik user (kalau gagal, daftar lama dipertahankan)
        if (emailSaya.isNotBlank()) {
            r.favoritku().onSuccess { ids ->
                favoritIds.clear()
                favoritIds.addAll(ids.map { it.toString() })
            }
        }

        // Kalau gagal total, pertahankan data lama supaya layar tidak tiba-tiba kosong
        if (error == null || peta.isNotEmpty()) {
            val terurut = peta.values.sortedByDescending { it.id.toLongOrNull() ?: 0L }
            daftar.clear()
            daftar.addAll(terurut)
        }
        return error
    }

    /** Tambah / hapus favorit di server. Null = berhasil. */
    suspend fun ubahFavorit(context: Context, id: String): String? {
        val idAngka = id.toIntOrNull() ?: return "Produk tidak valid."
        var error: String? = null
        repo(context).ubahFavorit(idAngka)
            .onSuccess { hasil ->
                if (hasil.favorit) {
                    if (id !in favoritIds) favoritIds.add(id)
                } else {
                    favoritIds.remove(id)
                }
            }
            .onFailure { error = it.message ?: "Gagal memperbarui favorit." }
        return error
    }

    /** Upload barang baru (status awal: menunggu persetujuan). Null = berhasil. */
    suspend fun upload(context: Context, barang: BarangJualan, emailSaya: String): String? {
        var error: String? = null
        repo(context)
            .upload(
                judul = barang.judul,
                harga = barang.harga,
                lokasi = barang.lokasi,
                kategori = barang.kategori,
                deskripsi = barang.deskripsi,
                fotoUri = barang.fotoUri
            )
            .onSuccess { dto -> daftar.add(0, dto.keProduk(emailSaya)) }
            .onFailure { error = it.message ?: "Upload gagal." }
        return error
    }

    suspend fun tandaiTerjual(context: Context, id: String): String? {
        val idAngka = id.toIntOrNull() ?: return "Produk tidak valid."
        var error: String? = null
        repo(context).tandaiTerjual(idAngka)
            .onSuccess { ubahStatus(id, StatusProduk.TERJUAL) }
            .onFailure { error = it.message ?: "Gagal memperbarui status." }
        return error
    }

    suspend fun hapus(context: Context, id: String): String? {
        val idAngka = id.toIntOrNull() ?: return "Produk tidak valid."
        var error: String? = null
        repo(context).hapus(idAngka)
            .onSuccess { daftar.removeAll { it.id == id } }
            .onFailure { error = it.message ?: "Gagal menghapus produk." }
        return error
    }

    /** Keputusan admin: setujui atau tolak (dengan alasan). */
    suspend fun review(context: Context, id: String, setujui: Boolean, alasan: String?): String? {
        val idAngka = id.toIntOrNull() ?: return "Produk tidak valid."
        var error: String? = null
        repo(context).review(idAngka, setujui, alasan)
            .onSuccess {
                ubahStatus(
                    id,
                    if (setujui) StatusProduk.DISETUJUI else StatusProduk.DITOLAK,
                    if (setujui) null else alasan
                )
            }
            .onFailure { error = it.message ?: "Gagal menyimpan keputusan." }
        return error
    }

    fun ubahStatus(id: String, status: StatusProduk, catatan: String? = null) {
        val i = daftar.indexOfFirst { it.id == id }
        if (i >= 0) daftar[i] = daftar[i].copy(status = status, catatan = catatan)
    }
}

private data class TabItem(val label: String, val ikon: Ikon)

private val daftarTab = listOf(
    TabItem("Beranda", Ikon.Beranda),
    TabItem("Call Center", Ikon.Telepon),
    TabItem("Chat", Ikon.Chat),
    TabItem("Profil", Ikon.Profil)
)

internal enum class StatusChat {
    TERKIRIM,
    DITERIMA,
    DIBACA
}

internal data class PesanItem(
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
    isAdmin: Boolean = false,
    onLogout: () -> Unit = {}
) {
    val keyboardTerbuka = WindowInsets.isImeVisible

    var tabAktif by rememberSaveable { mutableStateOf(0) }
    var mulaiDariCallCenter by rememberSaveable { mutableStateOf(false) }
    var bukaJualBarang by rememberSaveable { mutableStateOf(false) }
    var bukaTokoSaya by rememberSaveable { mutableStateOf(false) }
    var bukaAdminDashboard by rememberSaveable { mutableStateOf(false) }
    var produkDetailId by rememberSaveable { mutableStateOf<String?>(null) }

    val daftarProduk = ProdukStore.daftar

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sedangUpload by remember { mutableStateOf(false) }

    fun beriTahu(pesan: String) {
        Toast.makeText(context, pesan, Toast.LENGTH_LONG).show()
    }

    val emailSaya = emailPengguna.trim().lowercase()

    // Muat data dari server saat layar dibuka, dan tiap kali pindah tab / buka Toko Saya
    LaunchedEffect(emailSaya, isAdmin, tabAktif, bukaTokoSaya) {
        val error = ProdukStore.muat(context, emailSaya, isAdmin)
        if (error != null && ProdukStore.daftar.isEmpty()) beriTahu(error)
    }
    val produkSaya = daftarProduk.filter { it.emailPenjual == emailSaya }
    val jumlahMenungguAdmin = daftarProduk.count { it.status == StatusProduk.MENUNGGU }

    val produkDetail = daftarProduk.firstOrNull {
        it.id == produkDetailId &&
                (it.status == StatusProduk.DISETUJUI || it.emailPenjual == emailSaya)
    }

    fun ubahStatus(id: String, status: StatusProduk, catatan: String? = null) {
        val i = daftarProduk.indexOfFirst { it.id == id }
        if (i >= 0) daftarProduk[i] = daftarProduk[i].copy(status = status, catatan = catatan)
    }

    val pesanCallCenter = remember {
        mutableStateListOf(
            PesanItem(
                teks = "Halo, ada yang bisa dibantu soal barang atau akun di Preelova?",
                dariPengguna = false,
                status = StatusChat.DIBACA
            )
        )
    }

    var percakapanTerpilihId by rememberSaveable { mutableStateOf<String?>(null) }

    BackHandler(enabled = tabAktif == 3 && (bukaJualBarang || bukaTokoSaya || bukaAdminDashboard)) {
        when {
            bukaJualBarang -> bukaJualBarang = false
            bukaTokoSaya -> bukaTokoSaya = false
            bukaAdminDashboard -> bukaAdminDashboard = false
        }
    }

    BackHandler(enabled = tabAktif == 2 && !mulaiDariCallCenter && percakapanTerpilihId != null) {
        percakapanTerpilihId = null
    }

    BackHandler(enabled = produkDetail != null) {
        produkDetailId = null
    }

    val tabTerpilih = if (tabAktif == 2 && mulaiDariCallCenter) 1 else tabAktif

    Scaffold(
        containerColor = MainCream,
        bottomBar = {
            if (!keyboardTerbuka) {
                BottomBarMelayang(
                    tabTerpilih = tabTerpilih,
                    onTabClick = { index ->
                        produkDetailId = null
                        if (index == 1) {
                            mulaiDariCallCenter = true
                            bukaJualBarang = false
                            bukaTokoSaya = false
                            bukaAdminDashboard = false
                            percakapanTerpilihId = null
                            tabAktif = 2
                        } else {
                            if (index == 2) {
                                mulaiDariCallCenter = false
                                percakapanTerpilihId = null
                            }
                            if (index != 3) {
                                bukaJualBarang = false
                                bukaTokoSaya = false
                                bukaAdminDashboard = false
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
            if (produkDetail != null) {
                ProdukDetailScreen(
                    produk = produkDetail,
                    adalahPemilik = produkDetail.emailPenjual == emailSaya,
                    favorit = produkDetail.id in ProdukStore.favoritIds,
                    onToggleFavorit = {
                        scope.launch {
                            ProdukStore.ubahFavorit(context, produkDetail.id)?.let { beriTahu(it) }
                        }
                    },
                    onKembali = { produkDetailId = null },
                    onChatPenjual = { chatId ->
                        produkDetailId = null
                        mulaiDariCallCenter = false
                        bukaJualBarang = false
                        bukaTokoSaya = false
                        bukaAdminDashboard = false
                        percakapanTerpilihId = chatId
                        tabAktif = 2
                    }
                )
            } else when (tabAktif) {
                0 -> BerandaScreen(
                    namaPengguna = namaPengguna,
                    daftarProduk = daftarProduk,
                    favoritIds = ProdukStore.favoritIds,
                    onToggleFavorit = { id ->
                        scope.launch {
                            ProdukStore.ubahFavorit(context, id)?.let { beriTahu(it) }
                        }
                    },
                    emailSaya = emailSaya,
                    onProdukClick = { produkDetailId = it },
                    onJualCepatClick = {
                        bukaJualBarang = true
                        bukaTokoSaya = false
                        bukaAdminDashboard = false
                        tabAktif = 3
                    }
                )

                2 -> if (mulaiDariCallCenter) {
                    ChatScreen(
                        dariCallCenter = true,
                        daftarPesan = pesanCallCenter
                    )
                } else {
                    val chatIdAktif = percakapanTerpilihId
                    if (chatIdAktif != null) {
                        SellerChatScreen(
                            percakapanId = chatIdAktif,
                            onBack = { percakapanTerpilihId = null }
                        )
                    } else {
                        HalamanPesanScreen(
                            onPilihPercakapan = { dipilihId ->
                                percakapanTerpilihId = dipilihId
                            }
                        )
                    }
                }

                3 -> {
                    when {
                        bukaJualBarang -> {
                            JualBarangScreen(
                                onKembali = { bukaJualBarang = false },
                                onUploadBarang = { barangBaru ->
                                    if (!sedangUpload) {
                                        sedangUpload = true
                                        beriTahu("Mengunggah barang...")
                                        scope.launch {
                                            val error = ProdukStore.upload(context, barangBaru, emailSaya)
                                            sedangUpload = false
                                            if (error == null) {
                                                beriTahu("Barang terkirim, menunggu persetujuan admin.")
                                                bukaJualBarang = false
                                                bukaTokoSaya = true
                                                tabAktif = 3
                                            } else {
                                                beriTahu(error)
                                            }
                                        }
                                    }
                                }
                            )
                        }

                        bukaTokoSaya -> {
                            TokoSayaStatusScreen(
                                namaToko = namaPengguna,
                                daftarBarang = produkSaya,
                                onKembali = { bukaTokoSaya = false },
                                onTambahBarang = {
                                    bukaTokoSaya = false
                                    bukaJualBarang = true
                                },
                                onLihatDetail = { produkDetailId = it },
                                onHapusBarang = { id ->
                                    scope.launch { ProdukStore.hapus(context, id)?.let { beriTahu(it) } }
                                },
                                onTandaiTerjual = { id ->
                                    scope.launch { ProdukStore.tandaiTerjual(context, id)?.let { beriTahu(it) } }
                                }
                            )
                        }

                        bukaAdminDashboard && isAdmin -> {
                            AdminDashboardScreen(
                                daftarProduk = daftarProduk,
                                onKembali = { bukaAdminDashboard = false },
                                onSetujuiProduk = { id ->
                                    scope.launch { ProdukStore.review(context, id, true, null)?.let { beriTahu(it) } }
                                },
                                onTolakProduk = { id, alasan ->
                                    scope.launch { ProdukStore.review(context, id, false, alasan)?.let { beriTahu(it) } }
                                }
                            )
                        }

                        else -> {
                            ProfilScreen(
                                nama = namaPengguna,
                                email = emailPengguna,
                                jumlahBarangToko = produkSaya.size,
                                jumlahMenungguAdmin = jumlahMenungguAdmin,
                                onJualBarangClick = { bukaJualBarang = true },
                                onTokoSayaClick = { bukaTokoSaya = true },
                                tampilkanModerasi = isAdmin,
                                onAdminClick = { bukaAdminDashboard = true },
                                onLogout = onLogout
                            )
                        }
                    }
                }

                else -> {
                    ProfilScreen(
                        nama = namaPengguna,
                        email = emailPengguna,
                        jumlahBarangToko = produkSaya.size,
                        jumlahMenungguAdmin = jumlahMenungguAdmin,
                        onJualBarangClick = { bukaJualBarang = true },
                        onTokoSayaClick = { bukaTokoSaya = true },
                        tampilkanModerasi = isAdmin,
                        onAdminClick = { bukaAdminDashboard = true },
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

// ---------- Ikon garis tipis ----------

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

// ---------- Tab 1: Beranda ----------

@Composable
private fun BerandaScreen(
    namaPengguna: String,
    daftarProduk: List<Produk>,
    favoritIds: List<String>,
    onToggleFavorit: (String) -> Unit,
    emailSaya: String,
    onProdukClick: (String) -> Unit,
    onJualCepatClick: () -> Unit
) {
    var cari by rememberSaveable { mutableStateOf("") }
    var hanyaFavorit by rememberSaveable { mutableStateOf(false) }
    var kategoriAktif by rememberSaveable { mutableStateOf("Semua") }

    // Ambil kategori dari API; pakai daftar cadangan kalau gagal
    val daftarKategori by produceState(initialValue = kategoriCadangan) {
        try {
            val respons = RetrofitClient.apiService.getCategories()
            val isi = respons.body()
            if (respons.isSuccessful && isi?.success == true && !isi.data.isNullOrEmpty()) {
                value = listOf("Semua") + isi.data.map { it.nama }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Kategori", "Gagal mengambil kategori", e)
        }
    }

    val hasil = daftarProduk.filter {
        it.status == StatusProduk.DISETUJUI &&
                (!hanyaFavorit || it.id in favoritIds) &&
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

        item(span = { GridItemSpan(maxLineSpan) }) {
            BannerBeranda()
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            KolomCari(
                value = cari,
                onValueChange = { cari = it },
                placeholder = "Cari barang...",
                ikon = Ikon.Cari
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    KategoriChip(
                        label = "Favorit",
                        aktif = hanyaFavorit,
                        onClick = { hanyaFavorit = !hanyaFavorit }
                    )
                }
                items(daftarKategori) { kategori ->
                    KategoriChip(
                        label = kategori,
                        aktif = kategori == kategoriAktif,
                        onClick = { kategoriAktif = kategori }
                    )
                }
            }
        }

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
                    text = if (hanyaFavorit) "Belum ada barang favorit" else "Belum ada barang yang cocok",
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
            KartuProduk(
                produk = produk,
                favorit = produk.id in favoritIds,
                onFavoritClick = { onToggleFavorit(produk.id) },
                onClick = { onProdukClick(produk.id) }
            )
        }
    }
}

@Composable
private fun BannerBeranda() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(GradasiMahogany)
            .padding(20.dp)
    ) {
        Column {
            Text(
                text = "PRELOVED PILIHAN",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = MainGold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Temukan cerita baru dari barang lama",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                lineHeight = 26.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Diskusi langsung & COD aman tanpa ribet",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun KategoriChip(label: String, aktif: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(
        targetValue = if (aktif) MainAccentMain else MainCardBg,
        label = "bgChip"
    )
    val fg by animateColorAsState(
        targetValue = if (aktif) Color.White else MainCocoaInk,
        label = "fgChip"
    )
    val bentuk = RoundedCornerShape(50)

    Box(
        modifier = Modifier
            .clip(bentuk)
            .background(bg)
            .border(1.dp, if (aktif) MainAccentMain else MainSoftLine, bentuk)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = if (aktif) FontWeight.Bold else FontWeight.Medium,
            color = fg
        )
    }
}

/** Tombol hati bulat: merah = sudah favorit, abu-abu = belum. */
@Composable
internal fun TombolFavorit(aktif: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.92f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(20.dp)) {
            val k = size.minDimension / 24f
            val hati = Path().apply {
                moveTo(12f * k, 20.5f * k)
                cubicTo(6f * k, 16f * k, 3f * k, 12.5f * k, 3f * k, 8.5f * k)
                cubicTo(3f * k, 5.8f * k, 5f * k, 4f * k, 7.4f * k, 4f * k)
                cubicTo(9.4f * k, 4f * k, 11f * k, 5.1f * k, 12f * k, 6.8f * k)
                cubicTo(13f * k, 5.1f * k, 14.6f * k, 4f * k, 16.6f * k, 4f * k)
                cubicTo(19f * k, 4f * k, 21f * k, 5.8f * k, 21f * k, 8.5f * k)
                cubicTo(21f * k, 12.5f * k, 18f * k, 16f * k, 12f * k, 20.5f * k)
                close()
            }
            if (aktif) {
                // Favorit: hati merah penuh
                drawPath(hati, MainError)
            } else {
                // Belum favorit: hanya garis tepi abu-abu
                drawPath(
                    hati,
                    MainCocoaSubtle,
                    style = Stroke(width = 1.8f * k, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

@Composable
private fun KartuProduk(
    produk: Produk,
    favorit: Boolean,
    onFavoritClick: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MainCardBg),
        border = BorderStroke(1.dp, MainSoftLine),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column {
            Box {
                FotoBarangPreview(
                    fotoUri = produk.fotoUri,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .background(MainSand)
                )
                TombolFavorit(
                    aktif = favorit,
                    onClick = onFavoritClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                )
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = produk.judul,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MainCocoaInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = produk.harga,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif,
                    fontSize = 15.sp,
                    color = MainAccentText
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IkonGaris(Ikon.Lokasi, MainCocoaSubtle, ukuran = 13.dp, tebal = 1.8f)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = produk.lokasi,
                        fontSize = 11.5.sp,
                        color = MainCocoaSubtle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// ---------- Tab 2: Call Center (ChatScreen) ----------

@Composable
internal fun ChatScreen(
    dariCallCenter: Boolean,
    daftarPesan: MutableList<PesanItem>
) {
    var inputTeks by rememberSaveable { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MainCream)
            .statusBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MainCardBg)
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Text(
                text = if (dariCallCenter) "Call Center Preelova" else "Bantuan",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Serif,
                color = MainCocoaInk
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Tim bantuan siap membantu kendala akun & transaksi COD",
                fontSize = 12.sp,
                color = MainCocoaSubtle
            )
        }

        HorizontalDivider(color = MainSoftLine)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            daftarPesan.forEach { pesan ->
                val dariSaya = pesan.dariPengguna
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (dariSaya) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        color = if (dariSaya) MainAccentMain else MainCardBg,
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (dariSaya) 16.dp else 4.dp,
                            bottomEnd = if (dariSaya) 4.dp else 16.dp
                        ),
                        border = if (dariSaya) null else BorderStroke(1.dp, MainSoftLine),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = pesan.teks,
                                fontSize = 14.sp,
                                color = if (dariSaya) Color.White else MainCocoaInk
                            )

                            if (dariSaya) {
                                Spacer(modifier = Modifier.height(3.dp))
                                val labelStatus = when (pesan.status) {
                                    StatusChat.TERKIRIM -> "✓ Terkirim"
                                    StatusChat.DITERIMA -> "✓✓ Diterima"
                                    StatusChat.DIBACA -> "✓✓ Dibaca"
                                }
                                Text(
                                    text = labelStatus,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (pesan.status == StatusChat.DIBACA) Color(0xFF9BE7FF) else Color.White.copy(alpha = 0.78f),
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MainCardBg)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KolomCari(
                value = inputTeks,
                onValueChange = { inputTeks = it },
                placeholder = "Tulis pesan ke Call Center...",
                ikon = null,
                modifier = Modifier.weight(1f),
                tampilkanHapus = false
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MainAccentMain)
                    .clickable {
                        val teksBersih = inputTeks.trim()
                        if (teksBersih.isNotEmpty()) {
                            daftarPesan.add(
                                PesanItem(
                                    teks = teksBersih,
                                    dariPengguna = true,
                                    status = StatusChat.TERKIRIM
                                )
                            )
                            inputTeks = ""

                            coroutineScope.launch {
                                delay(700)
                                for (i in daftarPesan.indices) {
                                    val item = daftarPesan[i]
                                    if (item.dariPengguna && item.status == StatusChat.TERKIRIM) {
                                        daftarPesan[i] = item.copy(status = StatusChat.DITERIMA)
                                    }
                                }

                                delay(800)
                                for (i in daftarPesan.indices) {
                                    val item = daftarPesan[i]
                                    if (item.dariPengguna && item.status != StatusChat.DIBACA) {
                                        daftarPesan[i] = item.copy(status = StatusChat.DIBACA)
                                    }
                                }

                                delay(600)
                                daftarPesan.add(
                                    PesanItem(
                                        teks = "Terima kasih sudah menghubungi Call Center Preelova. Silakan sampaikan kendala Anda.",
                                        dariPengguna = false,
                                        status = StatusChat.DIBACA
                                    )
                                )
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                IkonGaris(
                    ikon = Ikon.Kirim,
                    warna = Color.White,
                    ukuran = 18.dp,
                    tebal = 2f
                )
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
    jumlahMenungguAdmin: Int,
    tampilkanModerasi: Boolean,
    onJualBarangClick: () -> Unit,
    onTokoSayaClick: () -> Unit,
    onAdminClick: () -> Unit,
    onLogout: () -> Unit
) {
    val inisial = nama.trim().firstOrNull()?.uppercase() ?: "P"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MainCream)
            .statusBarsPadding()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(36.dp))

        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(GradasiMahogany),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = inisial,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = nama,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = MainCocoaInk
        )
        Text(text = email, fontSize = 13.sp, color = MainCocoaSubtle)

        Spacer(modifier = Modifier.height(28.dp))

        MenuProfilRow(
            ikon = Ikon.Toko,
            judul = "Toko Saya",
            subjudul = if (jumlahBarangToko == 0) "Kelola barang jualanmu" else "$jumlahBarangToko barang di tokomu",
            onClick = onTokoSayaClick
        )
        Spacer(modifier = Modifier.height(10.dp))
        MenuProfilRow(
            ikon = Ikon.Tas,
            judul = "Jual Barang",
            subjudul = "Pasang iklan barang preloved",
            onClick = onJualBarangClick
        )
        if (tampilkanModerasi) {
            Spacer(modifier = Modifier.height(10.dp))
            MenuProfilRow(
                ikon = Ikon.Profil,
                judul = "Moderasi Admin",
                subjudul = if (jumlahMenungguAdmin == 0) "Cek & setujui barang masuk" else "$jumlahMenungguAdmin barang menunggu review",
                onClick = onAdminClick
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier
                .padding(bottom = 24.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onLogout)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IkonGaris(Ikon.Keluar, MainError, ukuran = 18.dp, tebal = 1.8f)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Keluar dari Akun",
                color = MainError,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun MenuProfilRow(ikon: Ikon, judul: String, subjudul: String, onClick: () -> Unit) {
    val bentuk = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(bentuk)
            .background(MainCardBg)
            .border(1.dp, MainSoftLine, bentuk)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MainSand),
            contentAlignment = Alignment.Center
        ) {
            IkonGaris(ikon, MainAccentMain, ukuran = 20.dp)
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = judul,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = MainCocoaInk
            )
            Text(text = subjudul, fontSize = 12.sp, color = MainCocoaSubtle)
        }
        IkonGaris(Ikon.Kanan, MainCocoaSubtle, ukuran = 18.dp)
    }
}