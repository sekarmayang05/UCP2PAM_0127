package com.example.ternakku.data.repository

import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiService

// Repository untuk data hewan (tabel Katalog).
// Error dari server tidak ditangani di sini, melainkan dilempar ke ViewModel.
class HewanRepository(private val apiService: ApiService) {

    // Mengambil semua hewan. Jika data null dari server, dikembalikan daftar kosong.
    suspend fun getAllHewan(): List<HewanDto> {
        return apiService.getAllHewan().data ?: emptyList()
    }
    // Mengambil satu hewan berdasarkan id.
    suspend fun getHewanById(id: Int): HewanDto {
        return apiService.getHewanById(id).data
            ?: throw IllegalStateException("Data hewan tidak ditemukan")
    }
    // Menambah hewan baru, lalu mengembalikan data yang baru dibuat.
    suspend fun createHewan(request: HewanRequest): HewanDto {
        return apiService.createHewan(request).data
            ?: throw IllegalStateException("Gagal menambah data hewan")
    }
    // Mengubah data hewan yang id-nya sesuai.
    suspend fun updateHewan(id: Int, request: HewanRequest): HewanDto {
        return apiService.updateHewan(id, request).data
            ?: throw IllegalStateException("Gagal mengubah data hewan")
    }
    // Menghapus hewan. Respons hapus tidak punya data, jadi tidak ada yang dikembalikan.
    suspend fun deleteHewan(id: Int) {
        apiService.deleteHewan(id)
    }
}