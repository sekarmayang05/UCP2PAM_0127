package com.example.ternakku.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Penyimpanan bernama "auth_prefs" di HP.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_prefs")

class TokenManager(private val context: Context) {

    companion object {
        // Kunci untuk token JWT.
        private val KEY_TOKEN = stringPreferencesKey("jwt_token")
        // Kunci untuk status login.
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    }

    // Token sebagai aliran, dipakai di layar atau ViewModel.
    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[KEY_TOKEN] }
    // Status login sebagai aliran.
    val isLoggedInFlow: Flow<Boolean> = context.dataStore.data.map { it[KEY_IS_LOGGED_IN] ?: false }
    // Simpan token dan tandai sudah login.
    suspend fun saveToken(token: String) {
        context.dataStore.edit {
            it[KEY_TOKEN] = token
            it[KEY_IS_LOGGED_IN] = true
        }
    }

    // Ambil token satu kali, dipakai oleh AuthInterceptor.
    suspend fun getToken(): String? {
        return context.dataStore.data.map { it[KEY_TOKEN] }.first()
    }
    // Hapus token saat logout.
    suspend fun clear() {
        context.dataStore.edit {
            it.remove(KEY_TOKEN)
            it[KEY_IS_LOGGED_IN] = false
        }
    }
}
