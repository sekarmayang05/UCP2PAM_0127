package com.example.ternakku.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException
import java.io.IOException

// State untuk daftar hewan.
sealed interface StatusUIHewan {
    object Loading : StatusUIHewan
    data class Success(val hewan: List<HewanDto>) : StatusUIHewan
    data class Error(val message: String) : StatusUIHewan
}

// State untuk aksi tambah, ubah, dan hapus.
sealed interface StatusAksiHewan {
    object Idle : StatusAksiHewan
    object Loading : StatusAksiHewan
    data class Success(val message: String) : StatusAksiHewan
    data class Error(val message: String) : StatusAksiHewan
}

class HewanViewModel(private val hewanRepository: HewanRepository) : ViewModel() {

    var statusUIHewan: StatusUIHewan by mutableStateOf(StatusUIHewan.Loading)
        private set
    var statusAksiHewan: StatusAksiHewan by mutableStateOf(StatusAksiHewan.Idle)
        private set

    init {
        getAllHewan()
    }

    // Mengambil semua data hewan dari server.
    fun getAllHewan() {
        viewModelScope.launch {
            statusUIHewan = StatusUIHewan.Loading
            statusUIHewan = try {
                StatusUIHewan.Success(hewanRepository.getAllHewan())
            } catch (e: IOException) {
                StatusUIHewan.Error("Tidak dapat terhubung ke server")
            } catch (e: HttpException) {
                StatusUIHewan.Error(parseError(e))
            }
        }
    }

    // Menambah hewan, lalu memuat ulang daftar jika berhasil.
    fun tambahHewan(request: HewanRequest) {
        viewModelScope.launch {
            statusAksiHewan = StatusAksiHewan.Loading
            statusAksiHewan = try {
                hewanRepository.createHewan(request)
                getAllHewan()
                StatusAksiHewan.Success("Data hewan berhasil ditambahkan")
            } catch (e: IOException) {
                StatusAksiHewan.Error("Tidak dapat terhubung ke server")
            } catch (e: HttpException) {
                StatusAksiHewan.Error(parseError(e))
            }
        }
    }

    // Mengubah hewan yang id-nya sesuai, lalu memuat ulang daftar jika berhasil.
    fun ubahHewan(id: Int, request: HewanRequest) {
        viewModelScope.launch {
            statusAksiHewan = StatusAksiHewan.Loading
            statusAksiHewan = try {
                hewanRepository.updateHewan(id, request)
                getAllHewan()
                StatusAksiHewan.Success("Data hewan berhasil diubah")
            } catch (e: IOException) {
                StatusAksiHewan.Error("Tidak dapat terhubung ke server")
            } catch (e: HttpException) {
                StatusAksiHewan.Error(parseError(e))
            }
        }
    }

    // Menghapus hewan, lalu memuat ulang daftar jika berhasil.
    fun hapusHewan(id: Int) {
        viewModelScope.launch {
            statusAksiHewan = StatusAksiHewan.Loading
            statusAksiHewan = try {
                hewanRepository.deleteHewan(id)
                getAllHewan()
                StatusAksiHewan.Success("Data hewan berhasil dihapus")
            } catch (e: IOException) {
                StatusAksiHewan.Error("Tidak dapat terhubung ke server")
            } catch (e: HttpException) {
                StatusAksiHewan.Error(parseError(e))
            }
        }
    }

    fun resetStatusAksi() {
        statusAksiHewan = StatusAksiHewan.Idle
    }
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