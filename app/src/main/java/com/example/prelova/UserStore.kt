package com.example.prelova

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom

data class Akun(val nama: String, val email: String)

/**
 * Penyimpanan akun SEMENTARA di dalam HP (belum pakai database online).
 * Password tidak disimpan polos, tapi diacak (hash SHA-256 + salt).
 * Nanti bagian ini diganti Firebase Authentication.
 */
class UserStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("prelova_akun", Context.MODE_PRIVATE)

    private fun bacaSemua(): JSONArray = try {
        JSONArray(prefs.getString("daftar_akun", "[]"))
    } catch (e: Exception) {
        JSONArray()
    }

    private fun hash(password: String, salt: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest((salt + password).toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun cariAkun(email: String): JSONObject? {
        val semua = bacaSemua()
        for (i in 0 until semua.length()) {
            val akun = semua.getJSONObject(i)
            if (akun.getString("email") == email) return akun
        }
        return null
    }

    /** Mengembalikan Pair(akun, pesanError). Kalau berhasil: error = null. */
    fun daftar(nama: String, email: String, password: String): Pair<Akun?, String?> {
        val e = email.trim().lowercase()
        if (cariAkun(e) != null) {
            return Pair(null, "Email sudah terdaftar, silakan masuk")
        }

        val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val salt = saltBytes.joinToString("") { "%02x".format(it) }

        val semua = bacaSemua()
        semua.put(
            JSONObject()
                .put("nama", nama.trim())
                .put("email", e)
                .put("salt", salt)
                .put("hash", hash(password, salt))
        )
        prefs.edit().putString("daftar_akun", semua.toString()).apply()

        return Pair(Akun(nama.trim(), e), null)
    }

    /** Mengembalikan Pair(akun, pesanError). Kalau berhasil: error = null. */
    fun masuk(email: String, password: String): Pair<Akun?, String?> {
        val e = email.trim().lowercase()
        val akun = cariAkun(e)
            ?: return Pair(null, "Email belum terdaftar, silakan daftar dulu")

        if (hash(password, akun.getString("salt")) != akun.getString("hash")) {
            return Pair(null, "Password salah")
        }
        return Pair(Akun(akun.getString("nama"), e), null)
    }

    // ----- Sesi: supaya tetap masuk walau aplikasi ditutup -----

    fun simpanSesi(email: String) {
        prefs.edit().putString("sesi_email", email.trim().lowercase()).apply()
    }

    fun sesiAktif(): Akun? {
        val email = prefs.getString("sesi_email", null) ?: return null
        val akun = cariAkun(email) ?: return null
        return Akun(akun.getString("nama"), email)
    }

    fun keluar() {
        prefs.edit().remove("sesi_email").apply()
    }
}
