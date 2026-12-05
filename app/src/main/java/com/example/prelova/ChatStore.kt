package com.example.prelova

import androidx.compose.runtime.mutableStateListOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PesanChat(
    val id: String = System.currentTimeMillis().toString(),
    val pengirimId: String,
    val teks: String,
    val waktu: String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
)

data class Percakapan(
    val id: String,
    val namaLawanBicara: String,
    val namaProduk: String,
    val hargaProduk: String,
    val daftarPesan: MutableList<PesanChat> = mutableStateListOf()
) {
    val pesanTerakhir: String
        get() = daftarPesan.lastOrNull()?.teks ?: "Belum ada pesan"

    val waktuTerakhir: String
        get() = daftarPesan.lastOrNull()?.waktu ?: ""
}

object ChatStore {
    val daftarPercakapan = mutableStateListOf(
        Percakapan(
            id = "chat_1",
            namaLawanBicara = "Toko Preloved Bandung",
            namaProduk = "Jaket Denim Vintage",
            hargaProduk = "Rp 150.000",
            daftarPesan = mutableStateListOf(
                PesanChat(pengirimId = "pembeli", teks = "Halo kak, jaket denimnya masih ada?", waktu = "10:15"),
                PesanChat(pengirimId = "penjual", teks = "Masih kak, kondisi 95% mulus. Mau COD daerah mana?", waktu = "10:17")
            )
        )
    )

    fun bukaAtauBuatPercakapan(namaPenjual: String, namaProduk: String, hargaProduk: String): Percakapan {
        val existing = daftarPercakapan.find {
            it.namaLawanBicara == namaPenjual && it.namaProduk == namaProduk
        }
        if (existing != null) return existing

        val baru = Percakapan(
            id = "chat_${System.currentTimeMillis()}",
            namaLawanBicara = namaPenjual,
            namaProduk = namaProduk,
            hargaProduk = hargaProduk
        )
        daftarPercakapan.add(0, baru)
        return baru
    }

    fun kirimPesan(percakapanId: String, teks: String, isPembeli: Boolean = true) {
        val chat = daftarPercakapan.find { it.id == percakapanId } ?: return
        if (teks.isBlank()) return

        chat.daftarPesan.add(
            PesanChat(
                pengirimId = if (isPembeli) "pembeli" else "penjual",
                teks = teks.trim()
            )
        )

        daftarPercakapan.remove(chat)
        daftarPercakapan.add(0, chat)
    }
}