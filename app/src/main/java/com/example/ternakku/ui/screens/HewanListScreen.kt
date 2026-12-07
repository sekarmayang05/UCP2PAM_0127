package com.example.ternakku.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Cottage
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ternakku.R
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.ui.theme.TernakPalette
import com.example.ternakku.ui.viewmodel.HewanViewModel
import com.example.ternakku.ui.viewmodel.StatusAksiHewan
import com.example.ternakku.ui.viewmodel.StatusUIHewan
import java.text.NumberFormat
import java.util.Locale

// Layar katalog hewan dengan tampilan bertema peternakan.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    viewModel: HewanViewModel,
    onTambah: () -> Unit,
    onEdit: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val statusList = viewModel.statusUIHewan
    val statusAksi = viewModel.statusAksiHewan

    // Hewan yang akan dihapus. Null berarti dialog hapus tidak tampil.
    var hewanUntukDihapus by remember { mutableStateOf<HewanDto?>(null) }
    // Menampilkan dialog konfirmasi keluar.
    var tampilkanDialogLogout by remember { mutableStateOf(false) }
    // Teks pencarian. Hanya memfilter tampilan, tidak mengubah data di ViewModel.
    var kataCari by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }

    // Logika tetap sama: tampilkan pesan hasil aksi lalu reset status.
    LaunchedEffect(statusAksi) {
        when (statusAksi) {
            is StatusAksiHewan.Success -> {
                snackbarHostState.showSnackbar(statusAksi.message)
                viewModel.resetStatusAksi()
            }
            is StatusAksiHewan.Error -> {
                snackbarHostState.showSnackbar(statusAksi.message)
                viewModel.resetStatusAksi()
            }
            else -> Unit
        }
    }

    Scaffold(
        containerColor = TernakPalette.Cream,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Katalog TernakKU",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TernakPalette.Sage,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    // Tombol keluar di pojok kanan. Tidak langsung keluar, tapi lewat dialog konfirmasi.
                    IconButton(onClick = { tampilkanDialogLogout = true }) {
                        Icon(
                            imageVector = Icons.Filled.Logout,
                            contentDescription = "Keluar"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            // Tombol tambah memanjang dengan ikon dan tulisan.
            ExtendedFloatingActionButton(
                onClick = onTambah,
                containerColor = TernakPalette.Brown,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Tambah Ternak", fontWeight = FontWeight.Bold)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Kolom pencarian berbentuk kapsul, dengan ikon kaca pembesar di kiri.
            OutlinedTextField(
                value = kataCari,
                onValueChange = { kataCari = it },
                placeholder = { Text("Cari nama atau jenis hewan") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    // Tombol X muncul hanya saat ada teks, untuk menghapus cepat.
                    if (kataCari.isNotEmpty()) {
                        IconButton(onClick = { kataCari = "" }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TernakPalette.Sage,
                    unfocusedBorderColor = TernakPalette.Border,
                    focusedLeadingIconColor = TernakPalette.Sage,
                    cursorColor = TernakPalette.SageDark
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))

            // Tampilan berubah sesuai state daftar dari ViewModel.
            when (statusList) {
                // Sedang memuat data.
                is StatusUIHewan.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = TernakPalette.Sage)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Memuat data hewan...",
                                color = TernakPalette.TextMuted
                            )
                        }
                    }
                }

                // Gagal memuat data, dengan tombol coba lagi.
                is StatusUIHewan.Error -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = statusList.message,
                                color = TernakPalette.Danger
                            )
                            Button(
                                onClick = { viewModel.getAllHewan() },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TernakPalette.Sage,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(stringResource(R.string.btn_coba_lagi))
                            }
                        }
                    }
                }

                // Data berhasil dimuat. Tampilkan daftar, atau pesan kosong jika tidak ada hasil.
                is StatusUIHewan.Success -> {
                    val hewanTersaring = statusList.hewan.filter { hewan ->
                        hewan.nama.contains(kataCari, ignoreCase = true) ||
                                hewan.jenis.contains(kataCari, ignoreCase = true)
                    }

                    when {
                        statusList.hewan.isEmpty() -> KondisiKosong(
                            judul = "Belum ada data hewan",
                            keterangan = "Tekan Tambah Ternak untuk memulai."
                        )
                        hewanTersaring.isEmpty() -> KondisiKosong(
                            judul = "Tidak ditemukan",
                            keterangan = "Tidak ada hewan dengan kata \"$kataCari\"."
                        )
                        else -> LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            // Ruang di bawah agar item terakhir tidak tertutup tombol tambah.
                            contentPadding = PaddingValues(bottom = 88.dp)
                        ) {
                            items(hewanTersaring, key = { it.id }) { hewan ->
                                HewanCard(
                                    hewan = hewan,
                                    onEdit = { onEdit(hewan.id) },
                                    onHapus = { hewanUntukDihapus = hewan }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog konfirmasi hapus.
    hewanUntukDihapus?.let { hewan ->
        AlertDialog(
            onDismissRequest = { hewanUntukDihapus = null },
            title = { Text("Hapus data?") },
            text = { Text(stringResource(R.string.hewan_hapus_konfirmasi)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.hapusHewan(hewan.id)
                        hewanUntukDihapus = null
                    }
                ) {
                    Text(stringResource(R.string.btn_hapus), color = TernakPalette.Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { hewanUntukDihapus = null }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }

    // Dialog konfirmasi keluar, supaya tidak tertekan tanpa sengaja.
    if (tampilkanDialogLogout) {
        AlertDialog(
            onDismissRequest = { tampilkanDialogLogout = false },
            title = { Text("Keluar dari akun?") },
            text = { Text("Kamu perlu masuk lagi untuk melihat katalog.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        tampilkanDialogLogout = false
                        onLogout()
                    }
                ) {
                    Text("Keluar", color = TernakPalette.Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDialogLogout = false }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }
}

// Kartu untuk satu hewan: ikon di kiri, nama tebal, label warna, dan harga abu-abu.
@Composable
private fun HewanCard(
    hewan: HewanDto,
    onEdit: () -> Unit,
    onHapus: () -> Unit
) {
    val tersedia = hewan.status != "terjual"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Kotak ikon hewan di sebelah kiri.
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(TernakPalette.SageLight, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Cottage,
                    contentDescription = null,
                    tint = TernakPalette.SageDark,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                // Nama hewan dibuat besar dan tebal.
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TernakPalette.SageDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))

                // Label jenis dan status dengan warna berbeda.
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LabelWarna(
                        teks = hewan.jenis.replaceFirstChar { it.uppercase() },
                        latar = TernakPalette.BrownLight,
                        warnaTeks = TernakPalette.Brown
                    )
                    LabelWarna(
                        teks = if (tersedia) "Tersedia" else "Terjual",
                        latar = if (tersedia) TernakPalette.SageLight else Color(0xFFF6DEDE),
                        warnaTeks = if (tersedia) TernakPalette.SageDark else TernakPalette.Danger
                    )
                }
                Spacer(Modifier.height(8.dp))

                // Harga dibuat abu-abu supaya tidak terlalu menonjol.
                Text(
                    text = "Rp. ${formatHarga(hewan.harga)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TernakPalette.TextMuted
                )

                // Tombol ubah dan hapus di sisi kanan.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onEdit) {
                        Text("Ubah", color = TernakPalette.SageDark)
                    }
                    TextButton(onClick = onHapus) {
                        Text("Hapus", color = TernakPalette.Danger)
                    }
                }
            }
        }
    }
}

// Label kecil berbentuk kapsul dengan warna latar sendiri.
@Composable
private fun LabelWarna(teks: String, latar: Color, warnaTeks: Color) {
    Box(
        modifier = Modifier
            .background(latar, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = teks,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = warnaTeks
        )
    }
}

// Tampilan saat daftar kosong atau pencarian tidak menemukan hasil.
@Composable
private fun KondisiKosong(judul: String, keterangan: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .background(TernakPalette.SageLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Cottage,
                    contentDescription = null,
                    tint = TernakPalette.Sage,
                    modifier = Modifier.size(48.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = judul,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TernakPalette.SageDark
            )
            Text(
                text = keterangan,
                style = MaterialTheme.typography.bodyMedium,
                color = TernakPalette.TextMuted
            )
        }
    }
}

// Mengubah angka menjadi format ribuan dengan titik, misalnya 14500000 menjadi "14.500.000".
private fun formatHarga(harga: Int): String {
    return NumberFormat.getInstance(Locale.forLanguageTag("id-ID")).format(harga)
}