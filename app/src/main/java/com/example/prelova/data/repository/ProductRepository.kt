package com.example.prelova.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.prelova.data.model.ApiResponse
import com.example.prelova.data.model.FavoriteResult
import com.example.prelova.data.model.ProductDto
import com.example.prelova.data.model.ProductIdRequest
import com.example.prelova.data.model.ReviewRequest
import com.example.prelova.data.model.StatusRequest
import com.example.prelova.data.remote.RetrofitClient
import com.example.prelova.data.session.ApiSessionStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * Semua panggilan API untuk produk: katalog, toko penjual, upload, dan moderasi admin.
 * Token login diambil otomatis dari ApiSessionStore.
 */
class ProductRepository(context: Context) {

    private val appContext = context.applicationContext
    private val api = RetrofitClient.apiService
    private val session = ApiSessionStore(appContext)

    private fun bearer(): String? =
        session.ambilToken()?.takeIf { it.isNotBlank() }?.let { "Bearer $it" }

    private val sesiHabis = "Sesi login berakhir. Silakan masuk lagi."

    // ---------- Baca data ----------

    suspend fun katalog(): Result<List<ProductDto>> =
        panggil { api.getProducts() }.map { it ?: emptyList() }

    suspend fun milikku(): Result<List<ProductDto>> {
        val auth = bearer() ?: return Result.failure(Exception(sesiHabis))
        return panggil { api.getMyProducts(auth) }.map { it ?: emptyList() }
    }

    suspend fun semuaUntukAdmin(): Result<List<ProductDto>> {
        val auth = bearer() ?: return Result.failure(Exception(sesiHabis))
        return panggil { api.getAdminProducts(auth) }.map { it ?: emptyList() }
    }

    // ---------- Favorit ----------

    suspend fun favoritku(): Result<List<Int>> {
        val auth = bearer() ?: return Result.failure(Exception(sesiHabis))
        return panggil { api.getFavorites(auth) }.map { it ?: emptyList() }
    }

    suspend fun ubahFavorit(idProduk: Int): Result<FavoriteResult> {
        val auth = bearer() ?: return Result.failure(Exception(sesiHabis))
        return panggil { api.toggleFavorite(auth, ProductIdRequest(idProduk)) }
            .mapCatching { it ?: throw Exception("Data favorit dari server kosong.") }
    }

    // ---------- Penjual ----------

    suspend fun upload(
        judul: String,
        harga: String,
        lokasi: String,
        kategori: String,
        deskripsi: String,
        fotoUri: String?
    ): Result<ProductDto> {
        val auth = bearer() ?: return Result.failure(Exception(sesiHabis))

        // "Rp 85.000" -> "85000"
        val hargaAngka = harga.filter { it.isDigit() }
        if (hargaAngka.isEmpty()) return Result.failure(Exception("Harga tidak valid."))

        val bagianFoto = mutableListOf<MultipartBody.Part>()
        if (!fotoUri.isNullOrBlank()) {
            val foto = withContext(Dispatchers.IO) {
                try {
                    bacaFoto(fotoUri)
                } catch (e: Exception) {
                    null
                }
            } ?: return Result.failure(Exception("Foto tidak dapat dibaca. Pilih foto lain."))
            bagianFoto.add(foto)
        }

        return panggil {
            api.createProduct(
                auth = auth,
                namaBarang = teks(judul),
                harga = teks(hargaAngka),
                lokasi = teks(lokasi),
                deskripsi = teks(deskripsi),
                kategori = teks(kategori),
                kondisi = teks("good"),
                foto = bagianFoto
            )
        }.mapCatching { it ?: throw Exception("Data produk dari server kosong.") }
    }

    suspend fun edit(
        idProduk: Int,
        judul: String,
        harga: String,
        lokasi: String,
        kategori: String,
        deskripsi: String,
        fotoUri: String?
    ): Result<Unit> {
        val auth = bearer() ?: return Result.failure(Exception(sesiHabis))
        val hargaAngka = harga.filter { it.isDigit() }

        if (hargaAngka.isEmpty()) {
            return Result.failure(Exception("Harga tidak valid."))
        }

        val bagianFoto = mutableListOf<MultipartBody.Part>()

        if (!fotoUri.isNullOrBlank()) {
            val foto = withContext(Dispatchers.IO) {
                try {
                    bacaFoto(fotoUri)
                } catch (e: Exception) {
                    null
                }
            } ?: return Result.failure(
                Exception("Foto tidak dapat dibaca. Pilih foto lain.")
            )
            bagianFoto.add(foto)
        }

        return panggil {
            api.editProduct(
                auth = auth,
                idProduct = teks(idProduk.toString()),
                namaBarang = teks(judul),
                harga = teks(hargaAngka),
                lokasi = teks(lokasi),
                deskripsi = teks(deskripsi),
                kategori = teks(kategori),
                foto = bagianFoto
            )
        }.map { }
    }
    suspend fun tandaiTerjual(idProduk: Int): Result<Unit> {
        val auth = bearer() ?: return Result.failure(Exception(sesiHabis))
        return panggil { api.updateProductStatus(auth, StatusRequest(idProduk, "sold")) }
            .map { }
    }

    suspend fun hapus(idProduk: Int): Result<Unit> {
        val auth = bearer() ?: return Result.failure(Exception(sesiHabis))
        return panggil { api.deleteProduct(auth, ProductIdRequest(idProduk)) }
            .map { }
    }

    // ---------- Admin ----------

    suspend fun review(idProduk: Int, setujui: Boolean, catatan: String?): Result<Unit> {
        val auth = bearer() ?: return Result.failure(Exception(sesiHabis))
        val request = ReviewRequest(
            idProduct = idProduk,
            keputusan = if (setujui) "approved" else "rejected",
            catatan = catatan
        )
        return panggil { api.reviewProduct(auth, request) }.map { }
    }

    // ---------- Pembantu ----------

    private fun teks(isi: String): RequestBody =
        isi.toRequestBody("text/plain".toMediaType())

    /** Baca foto dari galeri. Foto besar dikecilkan supaya upload cepat. */
    private fun bacaFoto(uriString: String): MultipartBody.Part? {
        val uri = Uri.parse(uriString)
        val resolver = appContext.contentResolver

        var jenis = resolver.getType(uri) ?: "image/jpeg"
        var bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null

        if (bytes.size > 3 * 1024 * 1024) {
            val batas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, batas)

            var skala = 1
            while (maxOf(batas.outWidth, batas.outHeight) / skala > 2000) skala *= 2

            val bitmap = BitmapFactory.decodeByteArray(
                bytes, 0, bytes.size,
                BitmapFactory.Options().apply { inSampleSize = skala }
            ) ?: return null

            val keluaran = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, keluaran)
            bytes = keluaran.toByteArray()
            jenis = "image/jpeg"
        }

        val ekstensi = when (jenis) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }

        return MultipartBody.Part.createFormData(
            "foto[]",
            "foto.$ekstensi",
            bytes.toRequestBody(jenis.toMediaType())
        )
    }

    /** Jalankan panggilan API, ubah hasilnya menjadi Result dengan pesan error yang ramah. */
    private suspend fun <T> panggil(
        call: suspend () -> Response<ApiResponse<T>>
    ): Result<T?> = withContext(Dispatchers.IO) {
        try {
            val response = call()
            val body = response.body()

            if (response.isSuccessful && body?.success == true) {
                Result.success(body.data)
            } else {
                val pesanServer = try {
                    JSONObject(response.errorBody()?.string() ?: "").optString("message", "")
                } catch (_: Exception) {
                    ""
                }
                Result.failure(
                    Exception(
                        pesanServer.ifBlank {
                            body?.message ?: "Permintaan gagal (${response.code()})"
                        }
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi internet."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Terjadi kesalahan. Silakan coba lagi."))
        }
    }
}
