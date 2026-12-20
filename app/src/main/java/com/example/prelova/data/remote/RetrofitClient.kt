
package com.example.prelova.data.remote

import android.util.Log
import okhttp3.Call
import okhttp3.EventListener
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val NETWORK_LOG_TAG = "PreelovaNetwork"

    const val BASE_URL =
        "http://127.0.0.1/preelova_api/"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(logging)
        .eventListenerFactory {
            object : EventListener() {
                override fun callFailed(call: Call, ioe: java.io.IOException) {
                    Log.e(
                        NETWORK_LOG_TAG,
                        "Request failed: ${call.request().method} ${call.request().url.encodedPath}; " +
                            "error=${ioe.javaClass.simpleName}"
                    )
                }
            }
        }
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
