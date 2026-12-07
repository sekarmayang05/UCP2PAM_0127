package com.example.ternakku.ui.navigation


import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ternakku.ui.screens.HewanFormScreen
import com.example.ternakku.ui.screens.HewanListScreen
import com.example.ternakku.ui.screens.LoginScreen
import com.example.ternakku.ui.screens.RegisterScreen
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.HewanViewModel

// Mengatur semua perpindahan layar dalam aplikasi.
@Composable
fun AppNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel
) {
    // NavHost adalah wadah untuk semua layar. Layar pertama yang tampil adalah Login.
    NavHost(navController = navController, startDestination = Screen.Login.route) {

        // Layar login.
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginBerhasil = {
                    // Pindah ke daftar hewan. Layar login dihapus dari riwayat,
                    // supaya tombol back tidak kembali ke login.
                    navController.navigate(Screen.HewanList.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onKeRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        // Layar register.
        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterBerhasil = { navController.popBackStack() },
                onKeLogin = { navController.popBackStack() }
            )
        }

        // Daftar hewan.
        composable(Screen.HewanList.route) {
            HewanListScreen(
                viewModel = hewanViewModel,
                onTambah = { navController.navigate(Screen.HewanTambah.route) },
                onEdit = { id -> navController.navigate(Screen.HewanEdit.buatRoute(id)) },
                onLogout = {
                    authViewModel.logout()
                    // Kembali ke login dan hapus semua riwayat layar sebelumnya.
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }

        // Form tambah hewan. idHewan = null berarti mode tambah.
        composable(Screen.HewanTambah.route) {
            HewanFormScreen(
                viewModel = hewanViewModel,
                idHewan = null,
                onSelesai = { navController.popBackStack() }
            )
        }

        // Form ubah hewan. Id diambil dari argumen route.
        composable(
            route = Screen.HewanEdit.route,
            arguments = listOf(navArgument(Screen.HewanEdit.ARG_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt(Screen.HewanEdit.ARG_ID) ?: 0
            HewanFormScreen(
                viewModel = hewanViewModel,
                idHewan = id,
                onSelesai = { navController.popBackStack() }
            )
        }
    }
}