package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.rememberNavController
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.navigation.AppNavGraph
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.HewanViewModel

// Activity utama. Di sini semua dependency dibuat dan dihubungkan.
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        val tokenManager = TokenManager(applicationContext)
        RetrofitClient.init(tokenManager)

        // Repository memakai ApiService dan TokenManager yang sudah dibuat.
        val authRepository = AuthRepository(RetrofitClient.apiService, tokenManager)
        val hewanRepository = HewanRepository(RetrofitClient.apiService)

        setContent {
            TernakKUTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    // ViewModel dibuat lewat factory karena punya parameter repository.
                    // Dibuat di Activity, jadi instance-nya dipakai bersama oleh semua layar.
                    val authViewModel: AuthViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer { AuthViewModel(authRepository) }
                        }
                    )

                    val hewanViewModel: HewanViewModel = viewModel(
                        factory = viewModelFactory {
                            initializer { HewanViewModel(hewanRepository) }
                        }
                    )

                    // Menampilkan semua layar dan mengatur perpindahannya.
                    AppNavGraph(
                        navController = navController,
                        authViewModel = authViewModel,
                        hewanViewModel = hewanViewModel
                    )
                }
            }
        }
    }
}