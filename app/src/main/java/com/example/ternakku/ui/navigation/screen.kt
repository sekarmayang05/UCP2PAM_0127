package com.example.ternakku.ui.navigation


// Daftar rute layar. Setiap object punya route berupa teks unik.
sealed class Screen(val route: String) {

    object Login : Screen("login")
    object Register : Screen("register")
    object HewanList : Screen("hewan_list")
    object HewanTambah : Screen("hewan_tambah")
    object HewanEdit : Screen("hewan_edit/{id}") {

        const val ARG_ID = "id"
        // Membuat route lengkap dengan id, misalnya "hewan_edit/3".
        fun buatRoute(id: Int) = "hewan_edit/$id"
    }
}
