package com.example.prelova

import android.widget.Toast
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.prelova.data.remote.MulaiChat
import com.example.prelova.data.remote.chatApi
import com.example.prelova.data.session.ApiSessionStore
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Halaman detail produk: foto, nama, harga, kategori, lokasi, deskripsi, info penjual, tombol chat. */
@Composable
internal fun ProdukDetailScreen(
    produk: Produk,
    adalahPemilik: Boolean,
    favorit: Boolean,
    onToggleFavorit: () -> Unit,
    onKembali: () -> Unit,
    onChatPenjual: (String) -> Unit
) {
    val scopeChat = rememberCoroutineScope()
    val konteksChat = LocalContext.current
    val bisaChat = produk.status == StatusProduk.DISETUJUI

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MainCream)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MainCardBg)
                    .border(1.dp, MainSoftLine, CircleShape)
                    .clickable(onClick = onKembali),
                contentAlignment = Alignment.Center
            ) {
                IkonGaris(Ikon.Kanan, MainCocoaInk, modifier = Modifier.rotate(180f), ukuran = 18.dp)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Detail Barang",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Serif,
                color = MainCocoaInk,
                modifier = Modifier.weight(1f)
            )
            TombolFavorit(aktif = favorit, onClick = onToggleFavorit)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Foto produk
            FotoBarangPreview(
                fotoUri = produk.fotoUri,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .height(300.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MainSand)
            )

            Column(modifier = Modifier.padding(horizontal = 22.dp, vertical = 18.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = produk.kategori,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MainAccentText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MainSand)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                    if (produk.status != StatusProduk.DISETUJUI) LabelStatus(produk.status)
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = produk.judul,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = MainCocoaInk
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = produk.harga,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif,
                    color = MainAccentText
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IkonGaris(Ikon.Lokasi, MainCocoaSubtle, ukuran = 16.dp, tebal = 2f)
                    Spacer(Modifier.width(6.dp))
                    Text(produk.lokasi, fontSize = 13.sp, color = MainCocoaSubtle)
                }

                if (produk.status == StatusProduk.DITOLAK && !produk.catatan.isNullOrBlank()) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Alasan ditolak: ${produk.catatan}",
                        fontSize = 13.sp,
                        color = MainError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MainError.copy(alpha = 0.08f))
                            .padding(14.dp)
                    )
                }

                HorizontalDivider(Modifier.padding(vertical = 18.dp), color = MainSoftLine)

                Text("Deskripsi", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MainCocoaInk)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = produk.deskripsi.ifBlank { "-" },
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    color = MainCocoaInk
                )

                HorizontalDivider(Modifier.padding(vertical = 18.dp), color = MainSoftLine)

                Text("Penjual", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MainCocoaInk)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MainSand),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = produk.namaPenjual.firstOrNull()?.uppercase() ?: "?",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = MainAccentMain
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            produk.namaPenjual,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MainCocoaInk
                        )
                        Text(
                            produk.lokasi,
                            fontSize = 12.sp,
                            color = MainCocoaSubtle
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }

        // Tombol chat: disembunyikan kalau barang milik sendiri
        if (!adalahPemilik) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 18.dp, vertical = 12.dp)
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MainAccentMain.copy(alpha = if (bisaChat) 1f else 0.35f))
                    .clickable(enabled = bisaChat) {
                        scopeChat.launch {
                            try {
                                val auth = "Bearer " + ApiSessionStore(konteksChat).ambilToken().orEmpty()
                                val idProduk = produk.id.toInt()
                                chatApi.mulai(auth, MulaiChat(idProduk)).data?.let { onChatPenjual(it.idChat.toString()) }
                            } catch (e: Exception) {
                                Toast.makeText(konteksChat, "Gagal membuka chat", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IkonGaris(Ikon.Chat, Color.White, ukuran = 19.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (produk.status == StatusProduk.TERJUAL) "Barang sudah terjual" else "Chat Penjual",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}