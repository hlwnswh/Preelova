package com.example.prelova.data.model

import com.google.gson.annotations.SerializedName

/** Bentuk umum jawaban API: { success, message, data } */
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null
)

data class ProductDto(
    @SerializedName("id_product")
    val id: Int,
    @SerializedName("id_user")
    val idUser: Int,
    @SerializedName("nama_kategori")
    val kategori: String? = null,
    @SerializedName("nama_barang")
    val namaBarang: String,
    val harga: Double,
    val lokasi: String,
    val deskripsi: String? = null,
    val kondisi: String? = null,
    val status: String,
    @SerializedName("nama_penjual")
    val namaPenjual: String? = null,
    @SerializedName("email_penjual")
    val emailPenjual: String? = null,
    @SerializedName("whatsapp_penjual")
    val whatsappPenjual: String? = null,
    val catatan: String? = null,
    val foto: List<String>? = null
)

data class ProductIdRequest(
    @SerializedName("id_product")
    val idProduct: Int
)

data class FavoriteResult(
    @SerializedName("id_product")
    val idProduct: Int,
    val favorit: Boolean
)

data class StatusRequest(
    @SerializedName("id_product")
    val idProduct: Int,
    val status: String
)

data class ReviewRequest(
    @SerializedName("id_product")
    val idProduct: Int,
    val keputusan: String,
    val catatan: String? = null
)
