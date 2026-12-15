package com.example.prelova

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Halaman utama Admin dengan 2 tab:
 * 1) Call Center  -> chat bantuan pengguna
 * 2) Moderasi     -> setujui / tolak barang yang dijual
 * Kedua layar tetap "hidup" saat berpindah tab supaya isi chat tidak hilang.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminHomeScreen(onLogout: () -> Unit) {
    var tab by rememberSaveable { mutableStateOf(0) }
    val keyboardTerbuka = WindowInsets.isImeVisible
    val jumlahMenunggu = ProdukStore.daftar.count { it.status == StatusProduk.MENUNGGU }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Ambil data terbaru dari server saat halaman dibuka dan tiap pindah tab
    LaunchedEffect(tab) {
        val error = ProdukStore.muat(context, "", true)
        if (error != null) Toast.makeText(context, error, Toast.LENGTH_LONG).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MainCream)
    ) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Box(if (tab == 0) Modifier.fillMaxSize() else Modifier.size(0.dp)) {
                AdminBantuanScreen(onLogout = onLogout)
            }
            Box(if (tab == 1) Modifier.fillMaxSize() else Modifier.size(0.dp)) {
                AdminDashboardScreen(
                    daftarProduk = ProdukStore.daftar,
                    onKembali = { tab = 0 },
                    onSetujuiProduk = { id ->
                        scope.launch {
                            ProdukStore.review(context, id, true, null)?.let {
                                Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    onTolakProduk = { id, alasan ->
                        scope.launch {
                            ProdukStore.review(context, id, false, alasan)?.let {
                                Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                )
            }
        }

        if (!keyboardTerbuka) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MainCardBg)
                    .border(1.dp, MainSoftLine)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ItemTabAdmin(
                    label = "Call Center",
                    ikon = Ikon.Telepon,
                    aktif = tab == 0,
                    badge = 0,
                    onClick = { tab = 0 },
                    modifier = Modifier.weight(1f)
                )
                ItemTabAdmin(
                    label = "Moderasi Barang",
                    ikon = Ikon.Tas,
                    aktif = tab == 1,
                    badge = jumlahMenunggu,
                    onClick = { tab = 1 },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ItemTabAdmin(
    label: String,
    ikon: Ikon,
    aktif: Boolean,
    badge: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val warna = if (aktif) Color.White else MainCocoaSubtle
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (aktif) MainAccentMain else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IkonGaris(ikon, warna, ukuran = 20.dp)
        Text(
            text = label,
            color = warna,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 8.dp)
        )
        if (badge > 0) {
            Text(
                text = badge.toString(),
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(start = 6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MainError)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
