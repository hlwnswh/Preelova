package com.example.prelova.data.model

import com.google.gson.annotations.SerializedName

data class Category(
    @SerializedName("id_category")
    val id: String,
    @SerializedName("nama_kategori")
    val nama: String
)

data class CategoryResponse(
    val success: Boolean,
    val message: String,
    val data: List<Category>?
)