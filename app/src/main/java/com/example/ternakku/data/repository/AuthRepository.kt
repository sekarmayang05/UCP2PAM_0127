package com.example.ternakku.data.repository

import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import com.example.ternakku.data.remote.ApiService

// Repository hanya meneruskan data dari API atau penyimpanan.
// Error tidak ditangani di sini, melainkan dilempar ke ViewModel.
class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    // Mengirim data registrasi ke server.
    suspend fun register(username: String, email: String, password: String): RegisterResponse {
        return apiService.register(RegisterRequest(username, email, password))
    }
    // Login, lalu menyimpan token jika berhasil.
    // Kalau server menolak, exception dilempar dan token tidak disimpan.
    suspend fun login(email: String, password: String): LoginResponse {
        val response = apiService.login(LoginRequest(email, password))
        tokenManager.saveToken(response.token)
        return response
    }
    // Menghapus token saat logout.
    suspend fun logout() {
        tokenManager.clear()
    }
}