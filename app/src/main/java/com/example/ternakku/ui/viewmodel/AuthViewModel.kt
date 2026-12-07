package com.example.ternakku.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException
import java.io.IOException

// State untuk layar login dan register.
sealed interface StatusUIAuth {
    object Idle : StatusUIAuth
    object Loading : StatusUIAuth
    data class Success(val message: String) : StatusUIAuth
    data class Error(val message: String) : StatusUIAuth
}

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    // State yang dibaca oleh layar. "private set" membuatnya hanya bisa diubah dari dalam ViewModel.
    var statusUIAuth: StatusUIAuth by mutableStateOf(StatusUIAuth.Idle)
        private set
    // Dipanggil saat tombol login ditekan.
    fun login(email: String, password: String) {
        viewModelScope.launch {
            statusUIAuth = StatusUIAuth.Loading
            statusUIAuth = try {
                val response = authRepository.login(email, password)
                StatusUIAuth.Success(response.message)
            } catch (e: IOException) {
                StatusUIAuth.Error("Tidak dapat terhubung ke server")
            } catch (e: HttpException) {
                StatusUIAuth.Error(parseError(e))
            }
        }
    }

    // Dipanggil saat tombol daftar ditekan.
    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            statusUIAuth = StatusUIAuth.Loading
            statusUIAuth = try {
                val response = authRepository.register(username, email, password)
                StatusUIAuth.Success(response.message)
            } catch (e: IOException) {
                StatusUIAuth.Error("Tidak dapat terhubung ke server")
            } catch (e: HttpException) {
                StatusUIAuth.Error(parseError(e))
            }
        }
    }

    // Dipanggil saat tombol keluar ditekan.
    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
    fun resetStatus() {
        statusUIAuth = StatusUIAuth.Idle
    }

    // Mengambil pesan "message" dari body error backend, misalnya "Password salah".
    private fun parseError(e: HttpException): String {
        return try {
            Json.parseToJsonElement(e.response()?.errorBody()?.string() ?: "")
                .jsonObject["message"]
                ?.jsonPrimitive
                ?.content
                ?: "Terjadi kesalahan"
        } catch (ex: Exception) {
            "Terjadi kesalahan"
        }
    }
}