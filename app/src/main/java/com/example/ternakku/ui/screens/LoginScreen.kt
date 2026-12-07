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

// Layar login. Berisi input email dan password, tombol login, dan link ke register.
@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginBerhasil: () -> Unit,
    onKeRegister: () -> Unit
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val status = viewModel.statusUIAuth

    LaunchedEffect(status) {
        if (status is StatusUIAuth.Success) {
            viewModel.resetStatus()
            onLoginBerhasil()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.screen_padding)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Judul layar.
        Text(
            text = stringResource(R.string.login_judul),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_lg)))

        // Input email.
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text(stringResource(R.string.label_email)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.text_field_spacing)))

        // Input password. Teksnya disamarkan dengan titik-titik.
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

        // Tombol login. Saat sedang memproses, tombol dimatikan dan muncul indikator loading.
        Button(
            onClick = { viewModel.login(email, password) },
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
                Text(stringResource(R.string.login_btn))
            }
        }

        TextButton(onClick = onKeRegister) {
            Text(stringResource(R.string.login_belum_punya_akun))
        }
    }
}