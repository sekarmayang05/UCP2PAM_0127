package com.example.ternakku.data.remote

import com.example.ternakku.data.local.TokenManager
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit


object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:3000/api/v1/"
    lateinit var apiService: ApiService
        private set
    fun init(tokenManager: TokenManager) {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(logging)
            .build()
        val json = Json {
            ignoreUnknownKeys = true
        }

        // Retrofit menghubungkan interface ApiService dengan OkHttp dan konverter JSON.
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        apiService = retrofit.create(ApiService::class.java)
    }
}