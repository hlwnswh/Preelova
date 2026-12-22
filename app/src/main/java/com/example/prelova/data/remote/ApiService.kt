package com.example.prelova.data.remote

import com.example.prelova.data.model.AuthResponse
import com.example.prelova.data.model.LoginRequest
import com.example.prelova.data.model.RegisterRequest
import com.example.prelova.data.model.VerifyOtpRequest
import com.example.prelova.data.model.ResendOtpRequest
import com.example.prelova.data.model.ForgotPasswordRequest
import com.example.prelova.data.model.VerifyResetRequest
import com.example.prelova.data.model.ResetPasswordRequest
import com.example.prelova.data.model.ApiResponse
import com.example.prelova.data.model.ProductDto
import com.example.prelova.data.model.FavoriteResult
import com.example.prelova.data.model.ProductIdRequest
import com.example.prelova.data.model.ReviewRequest
import com.example.prelova.data.model.StatusRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.Part
import com.example.prelova.data.model.CategoryResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @GET("api/categories/list.php")
    suspend fun getCategories(): Response<CategoryResponse>

    @POST("api/auth/login.php")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @GET("api/auth/me.php")
    suspend fun currentUser(
        @Header("Authorization") auth: String
    ): Response<AuthResponse>

    @POST("api/auth/logout.php")
    suspend fun logout(
        @Header("Authorization") auth: String
    ): Response<AuthResponse>

    @POST("api/auth/register.php")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    @POST("api/auth/verify.php")
    suspend fun verifyOtp(
        @Body request: VerifyOtpRequest
    ): Response<AuthResponse>

    @POST("api/auth/resend.php")
    suspend fun resendOtp(
        @Body request: ResendOtpRequest
    ): Response<AuthResponse>

    @POST("api/auth/forgot_password.php")
    suspend fun forgotPassword(
        @Body request: ForgotPasswordRequest
    ): Response<AuthResponse>

    @POST("api/auth/verify_reset.php")
    suspend fun verifyResetOtp(
        @Body request: VerifyResetRequest
    ): Response<AuthResponse>

    @POST("api/auth/reset_password.php")
    suspend fun resetPassword(
        @Body request: ResetPasswordRequest
    ): Response<AuthResponse>
    // ---------- Produk (publik & penjual) ----------

    @GET("api/products/list.php")
    suspend fun getProducts(): Response<ApiResponse<List<ProductDto>>>

    @GET("api/products/my.php")
    suspend fun getMyProducts(
        @Header("Authorization") auth: String
    ): Response<ApiResponse<List<ProductDto>>>

    @Multipart
    @POST("api/products/create.php")
    suspend fun createProduct(
        @Header("Authorization") auth: String,
        @Part("nama_barang") namaBarang: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part("lokasi") lokasi: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part("kategori") kategori: RequestBody,
        @Part("kondisi") kondisi: RequestBody,
        @Part foto: List<MultipartBody.Part>
    ): Response<ApiResponse<ProductDto>>

    @Multipart
    @POST("api/products/edit.php")
    suspend fun editProduct(
        @Header("Authorization") auth: String,
        @Part("id_product") idProduct: RequestBody,
        @Part("nama_barang") namaBarang: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part("lokasi") lokasi: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part("kategori") kategori: RequestBody,
        @Part foto: List<MultipartBody.Part>
    ): Response<ApiResponse<Any>>
    @POST("api/products/update_status.php")
    suspend fun updateProductStatus(
        @Header("Authorization") auth: String,
        @Body request: StatusRequest
    ): Response<ApiResponse<Any>>

    @POST("api/products/delete.php")
    suspend fun deleteProduct(
        @Header("Authorization") auth: String,
        @Body request: ProductIdRequest
    ): Response<ApiResponse<Any>>

    // ---------- Favorit ----------

    @GET("api/favorites/list.php")
    suspend fun getFavorites(
        @Header("Authorization") auth: String
    ): Response<ApiResponse<List<Int>>>

    @POST("api/favorites/toggle.php")
    suspend fun toggleFavorite(
        @Header("Authorization") auth: String,
        @Body request: ProductIdRequest
    ): Response<ApiResponse<FavoriteResult>>

    // ---------- Admin ----------

    @GET("api/admin/products.php")
    suspend fun getAdminProducts(
        @Header("Authorization") auth: String
    ): Response<ApiResponse<List<ProductDto>>>

    @POST("api/admin/review.php")
    suspend fun reviewProduct(
        @Header("Authorization") auth: String,
        @Body request: ReviewRequest
    ): Response<ApiResponse<Any>>
}

