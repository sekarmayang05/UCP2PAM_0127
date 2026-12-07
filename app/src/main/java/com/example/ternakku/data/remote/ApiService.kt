package com.example.ternakku.data.remote

import com.example.ternakku.data.model.ApiResponse
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Daftar endpoint backend.
// Jika server mengembalikan error (misalnya 401 atau 404), Retrofit melempar HttpException.
interface ApiService {


    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("hewan")
    suspend fun getAllHewan(): ApiResponse<List<HewanDto>>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): ApiResponse<HewanDto>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): ApiResponse<HewanDto>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): ApiResponse<HewanDto>

    // Respons hapus hanya berisi success dan message, jadi data-nya null.
    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): ApiResponse<String>
}