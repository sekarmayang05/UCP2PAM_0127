package com.example.ternakku.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ternakku.R
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.StatusUIAuth

// Layar register. Berisi input username, email, dan password, tombol daftar, dan link ke login.
@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegisterBerhasil: () -> Unit,
    onKeLogin: () -> Unit
) {

    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val status = viewModel.statusUIAuth

    // Jika register berhasil, status direset lalu kembali ke layar login.
    LaunchedEffect(status) {
        if (status is StatusUIAuth.Success) {
            viewModel.resetStatus()
            onRegisterBerhasil()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.screen_padding)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = stringResource(R.string.register_judul),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_lg)))

        // Input username. Validasi minimal 3 karakter dilakukan oleh backend.
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text(stringResource(R.string.label_username)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.text_field_spacing)))

        // Input email.
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.label_email)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.text_field_spacing)))

        // Input password. Minimal 8 karakter, dicek oleh backend.
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.label_password)) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_md)))

        if (status is StatusUIAuth.Error) {
            Text(
                text = status.message,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_sm)))
        }

        // Tombol daftar. Dinonaktifkan saat sedang memproses.
        Button(
            onClick = { viewModel.register(username, email, password) },
            enabled = status !is StatusUIAuth.Loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height))
        ) {
            if (status is StatusUIAuth.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(stringResource(R.string.register_btn))
            }
        }

        // Link kembali ke halaman login.
        TextButton(onClick = onKeLogin) {
            Text(stringResource(R.string.register_sudah_punya_akun))
        }
    }
}