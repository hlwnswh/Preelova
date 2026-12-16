package com.example.prelova.data.remote

import com.example.prelova.data.model.ApiResponse
import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

data class ChatDto(
    @SerializedName("id_chat") val idChat: Int,
    @SerializedName("nama_barang") val namaBarang: String,
    val harga: Double,
    val lawan: String,
    @SerializedName("id_lawan") val idLawan: Int = 0,
    @SerializedName("pesan_terakhir") val pesanTerakhir: String?,
    val waktu: String?,
    @SerializedName("belum_dibaca") val belumDibaca: Int = 0
)
data class PesanDto(
    @SerializedName("id_message") val id: Int,
    @SerializedName("isi_pesan") val teks: String,
    @SerializedName("sent_at") val waktu: String,
    @SerializedName("dari_saya") val dariSaya: Int = 0,   // chat penjual
    @SerializedName("dari_admin") val dariAdmin: Int = 0, // call center
    val dibaca: Int = 0
)
data class TiketDto(
    @SerializedName("id_user") val idUser: Int,
    val username: String,
    val email: String,
    @SerializedName("pesan_terakhir") val pesanTerakhir: String,
    val waktu: String
)
data class IdChat(@SerializedName("id_chat") val idChat: Int)
data class MulaiChat(@SerializedName("id_product") val idProduct: Int)
data class KirimPesan(@SerializedName("id_chat") val idChat: Int, @SerializedName("isi_pesan") val teks: String)
data class KirimBantuan(@SerializedName("isi_pesan") val teks: String, @SerializedName("id_user") val idUser: Int? = null)
data class UbahProfil(val username: String)
data class FotoProfilDto(@SerializedName("foto_profil") val path: String?)

interface ChatApi {
    @GET("api/profile/foto.php")
    suspend fun fotoProfil(@Header("Authorization") auth: String): ApiResponse<FotoProfilDto>
    @DELETE("api/profile/foto.php")
    suspend fun hapusFoto(@Header("Authorization") auth: String): ApiResponse<FotoProfilDto>
    @Multipart
    @POST("api/profile/foto.php")
    suspend fun unggahFoto(@Header("Authorization") auth: String, @Part foto: okhttp3.MultipartBody.Part): ApiResponse<FotoProfilDto>

    @POST("api/chat/start.php")
    suspend fun mulai(@Header("Authorization") auth: String, @Body b: MulaiChat): ApiResponse<IdChat>
    @GET("api/chat/list.php")
    suspend fun daftar(@Header("Authorization") auth: String): ApiResponse<List<ChatDto>>
    @GET("api/chat/messages.php")
    suspend fun pesan(@Header("Authorization") auth: String, @Query("id_chat") id: Int): ApiResponse<List<PesanDto>>
    @POST("api/chat/send.php")
    suspend fun kirim(@Header("Authorization") auth: String, @Body b: KirimPesan): ApiResponse<Any>

    @GET("api/support/messages.php")
    suspend fun bantuan(@Header("Authorization") auth: String, @Query("id_user") idUser: Int? = null): ApiResponse<List<PesanDto>>
    @POST("api/support/send.php")
    suspend fun kirimBantuan(@Header("Authorization") auth: String, @Body b: KirimBantuan): ApiResponse<Any>
    @GET("api/support/inbox.php")
    suspend fun tiket(@Header("Authorization") auth: String): ApiResponse<List<TiketDto>>

    @POST("api/profile/update.php")
    suspend fun ubahProfil(@Header("Authorization") auth: String, @Body b: UbahProfil): ApiResponse<Any>
}

// Perlu BASE_URL di RetrofitClient tanpa "private"
val chatApi: ChatApi by lazy {
    Retrofit.Builder()
        .baseUrl(RetrofitClient.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ChatApi::class.java)
}