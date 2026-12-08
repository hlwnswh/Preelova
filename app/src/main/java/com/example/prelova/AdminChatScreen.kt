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
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ---------- Model Data Chat Admin ----------

enum class StatusPesan {
    TERKIRIM,
    DILIHAT
}

data class PesanSupport(
    val teks: String,
    val dariAdmin: Boolean,
    val waktu: String,
    val status: StatusPesan = StatusPesan.TERKIRIM
)

data class TiketChatUser(
    val userId: String,
    val namaUser: String,
    val emailUser: String,
    val belumDibaca: Int = 0,
    val daftarPesan: MutableList<PesanSupport>
)

// ---------- Komponen Utama Admin Call Center ----------

@Composable
fun AdminChatScreen(
    onBukaModerasi: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val daftarTiket = remember {
        mutableStateListOf(
            TiketChatUser(
                userId = "user_01",
                namaUser = "Rina Amelia",
                emailUser = "rina@gmail.com",
                belumDibaca = 2,
                daftarPesan = mutableStateListOf(
                    PesanSupport(
                        teks = "Halo admin, mau tanya cara upload foto barang jualan.",
                        dariAdmin = false,
                        waktu = "14:10",
                        status = StatusPesan.DILIHAT
                    ),
                    PesanSupport(
                        teks = "Saya sudah tekan Jual Barang tapi belum muncul.",
                        dariAdmin = false,
                        waktu = "14:11",
                        status = StatusPesan.DILIHAT
                    )
                )
            ),
            TiketChatUser(
                userId = "user_02",
                namaUser = "Dimas Pratama",
                emailUser = "dimas.p@gmail.com",
                belumDibaca = 0,
                daftarPesan = mutableStateListOf(
                    PesanSupport(
                        teks = "Min, akun saya bisa ganti email tidak?",
                        dariAdmin = false,
                        waktu = "11:20",
                        status = StatusPesan.DILIHAT
                    ),
                    PesanSupport(
                        teks = "Halo Dimas, saat ini email akun belum bisa diubah ya.",
                        dariAdmin = true,
                        waktu = "11:25",
                        status = StatusPesan.DILIHAT
                    )
                )
            ),
            TiketChatUser(
                userId = "user_03",
                namaUser = "Siti Nurhaliza",
                emailUser = "siti.nh@gmail.com",
                belumDibaca = 1,
                daftarPesan = mutableStateListOf(
                    PesanSupport(
                        teks = "Apakah transaksi di Prelova bisa COD area Bandung?",
                        dariAdmin = false,
                        waktu = "09:45",
                        status = StatusPesan.TERKIRIM
                    )
                )
            )
        )
    }

    var tiketTerpilihId by rememberSaveable { mutableStateOf<String?>(null) }
    val tiketAktif = daftarTiket.find { it.userId == tiketTerpilihId }

    BackHandler(enabled = tiketAktif != null) {
        tiketTerpilihId = null
    }

    if (tiketAktif != null) {
        RuangBalasAdminScreen(
            tiket = tiketAktif,
            onKembali = { tiketTerpilihId = null },
            onKirimBalasan = { teksBalasan ->
                tiketAktif.daftarPesan.add(
                    PesanSupport(
                        teks = teksBalasan,
                        dariAdmin = true,
                        waktu = "Baru saja",
                        status = StatusPesan.TERKIRIM
                    )
                )
            },
            onTandaiDilihat = { index ->
                if (index in tiketAktif.daftarPesan.indices) {
                    val lama = tiketAktif.daftarPesan[index]
                    if (lama.status != StatusPesan.DILIHAT) {
                        tiketAktif.daftarPesan[index] = lama.copy(status = StatusPesan.DILIHAT)
                    }
                }
            }
        )
    } else {
        DaftarTiketAdminScreen(
            daftarTiket = daftarTiket,
            onPilihTiket = { tiket ->
                val idx = daftarTiket.indexOfFirst { it.userId == tiket.userId }
                if (idx != -1) {
                    // Tandai pesan dari pengguna sebagai Dilihat saat admin membuka ruang chat
                    for (i in tiket.daftarPesan.indices) {
                        val p = tiket.daftarPesan[i]
                        if (!p.dariAdmin && p.status != StatusPesan.DILIHAT) {
                            tiket.daftarPesan[i] = p.copy(status = StatusPesan.DILIHAT)
                        }
                    }
                    if (daftarTiket[idx].belumDibaca > 0) {
                        daftarTiket[idx] = daftarTiket[idx].copy(belumDibaca = 0)
                    }
                }
                tiketTerpilihId = tiket.userId
            },
            onBukaModerasi = onBukaModerasi,
            onLogout = onLogout
        )
    }
}

// ---------- Layar 1: Daftar Pengguna yang Menghubungi Call Center ----------

@Composable
private fun DaftarTiketAdminScreen(
    daftarTiket: List<TiketChatUser>,
    onPilihTiket: (TiketChatUser) -> Unit,
    onBukaModerasi: () -> Unit,
    onLogout: () -> Unit
) {
    var cariUser by rememberSaveable { mutableStateOf("") }

    val hasilFilter = daftarTiket.filter {
        it.namaUser.contains(cariUser.trim(), ignoreCase = true) ||
                it.emailUser.contains(cariUser.trim(), ignoreCase = true)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Admin Call Center",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Daftar pesan masuk dari pengguna",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = onLogout) {
                    Text(
                        text = "Keluar",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onBukaModerasi,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Moderasi Barang (Setujui / Tolak)", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = cariUser,
                onValueChange = { cariUser = it },
                placeholder = { Text("Cari nama atau email pengguna...") },
                leadingIcon = { Text("🔍") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(hasilFilter, key = { it.userId }) { tiket ->
                    val pesanTerakhir = tiket.daftarPesan.lastOrNull()
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPilihTiket(tiket) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tiket.namaUser.firstOrNull()?.uppercase() ?: "?",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = tiket.namaUser,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = pesanTerakhir?.waktu ?: "",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = pesanTerakhir?.teks ?: "Belum ada pesan",
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (tiket.belumDibaca > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tiket.belumDibaca.toString(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------- Layar 2: Ruang Balas Chat dengan Pengguna ----------

@Composable
private fun RuangBalasAdminScreen(
    tiket: TiketChatUser,
    onKembali: () -> Unit,
    onKirimBalasan: (String) -> Unit,
    onTandaiDilihat: (Int) -> Unit
) {
    var inputBalasan by rememberSaveable { mutableStateOf("") }

    // Simulasi lokal: balasan admin yang baru dikirim berubah dari Terkirim -> Dilihat
    LaunchedEffect(tiket.daftarPesan.size) {
        val lastIndex = tiket.daftarPesan.lastIndex
        if (lastIndex >= 0 && tiket.daftarPesan[lastIndex].dariAdmin &&
            tiket.daftarPesan[lastIndex].status == StatusPesan.TERKIRIM
        ) {
            delay(1500)
            onTandaiDilihat(lastIndex)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onKembali) {
                    Text("‹ Kembali", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tiket.namaUser,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = tiket.emailUser,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tiket.daftarPesan.forEachIndexed { index, pesan ->
                    val labelStatus = when (pesan.status) {
                        StatusPesan.TERKIRIM -> "Terkirim"
                        StatusPesan.DILIHAT -> "Dilihat"
                    }

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (pesan.dariAdmin) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (pesan.dariAdmin) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            modifier = Modifier.clickable {
                                if (pesan.status != StatusPesan.DILIHAT) {
                                    onTandaiDilihat(index)
                                }
                            }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = pesan.teks,
                                    color = if (pesan.dariAdmin) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (pesan.dariAdmin) {
                                        "Admin • ${pesan.waktu} • $labelStatus"
                                    } else {
                                        "${pesan.waktu} • $labelStatus"
                                    },
                                    fontSize = 10.sp,
                                    color = if (pesan.dariAdmin) {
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
                    value = inputBalasan,
                    onValueChange = { inputBalasan = it },
                    placeholder = { Text("Tulis balasan untuk ${tiket.namaUser}...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val bersih = inputBalasan.trim()
                        if (bersih.isNotEmpty()) {
                            onKirimBalasan(bersih)
                            inputBalasan = ""
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.height(52.dp)
                ) {
                    Text("Balas", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}