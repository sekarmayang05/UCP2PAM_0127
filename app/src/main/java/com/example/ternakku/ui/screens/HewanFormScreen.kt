package com.example.ternakku.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.R
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.ui.viewmodel.HewanViewModel
import com.example.ternakku.ui.viewmodel.StatusAksiHewan
import com.example.ternakku.ui.viewmodel.StatusUIHewan
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Form tambah dan ubah hewan.
@Composable
fun HewanFormScreen(
    viewModel: HewanViewModel,
    idHewan: Int?,
    onSelesai: () -> Unit
) {

    val hewanAwal = (viewModel.statusUIHewan as? StatusUIHewan.Success)
        ?.hewan
        ?.find { it.id == idHewan }
    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }


    var errorValidasi by remember { mutableStateOf<String?>(null) }

    val statusAksi = viewModel.statusAksiHewan

    val pesanKosong = stringResource(R.string.error_field_kosong)
    val pesanHarga = stringResource(R.string.error_harga_tidak_valid)

    LaunchedEffect(hewanAwal) {
        hewanAwal?.let {
            nama = it.nama
            jenis = it.jenis
            tanggalLahir = it.tanggalLahir ?: ""
            harga = it.harga.toString()
            status = it.status
        }
    }

    // Membersihkan status lama, supaya tidak langsung dianggap sukses saat layar dibuka.
    LaunchedEffect(Unit) {
        viewModel.resetStatusAksi()
    }

    // Jika tambah atau ubah berhasil, reset status lalu kembali ke daftar.
    LaunchedEffect(statusAksi) {
        if (statusAksi is StatusAksiHewan.Success) {
            viewModel.resetStatusAksi()
            onSelesai()
        }
    }

    // Fungsi untuk memvalidasi input, lalu mengirim request tambah atau ubah.
    fun simpan() {
        val hargaAngka = harga.toIntOrNull()
        when {
            // Field wajib tidak boleh kosong.
            nama.isBlank() || jenis.isBlank() || harga.isBlank() -> {
                errorValidasi = pesanKosong
            }
            // Harga harus berupa angka.
            hargaAngka == null -> {
                errorValidasi = pesanHarga
            }

            else -> {
                errorValidasi = null
                // Tanggal lahir kosong dikirim sebagai null.
                val request = HewanRequest(
                    nama = nama.trim(),
                    jenis = jenis.trim(),
                    tanggalLahir = tanggalLahir.trim().ifBlank { null },
                    harga = hargaAngka,
                    status = status
                )
                if (idHewan == null) {
                    viewModel.tambahHewan(request)
                } else {
                    viewModel.ubahHewan(idHewan, request)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.screen_padding)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.text_field_spacing))
    ) {

        Text(
            text = stringResource(
                if (idHewan == null) R.string.hewan_tambah_judul else R.string.hewan_edit_judul
            ),
            style = MaterialTheme.typography.headlineSmall
        )

        // Input nama hewan.
        OutlinedTextField(
            value = nama,
            onValueChange = { nama = it },
            label = { Text(stringResource(R.string.label_nama_hewan)) },
            modifier = Modifier.fillMaxWidth()
        )

        // Input jenis hewan.
        OutlinedTextField(
            value = jenis,
            onValueChange = { jenis = it },
            label = { Text(stringResource(R.string.label_jenis)) },
            modifier = Modifier.fillMaxWidth()
        )

        // Input tanggal lahir dengan format yyyy-MM-dd. Boleh dikosongkan.
        PilihTanggalLahir(
            tanggal = tanggalLahir,
            onTanggalDipilih = { tanggalLahir = it }
        )

        // Input harga. Keyboard angka supaya hanya angka yang mudah diketik.
        OutlinedTextField(
            value = harga,
            onValueChange = { harga = it },
            label = { Text(stringResource(R.string.label_harga)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        // Pilihan status: tersedia atau terjual.
        Text(stringResource(R.string.label_status))
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = status == "tersedia",
                onClick = { status = "tersedia" }
            )
            Text(stringResource(R.string.status_tersedia))
            Spacer(Modifier.width(dimensionResource(R.dimen.spacing_md)))
            RadioButton(
                selected = status == "terjual",
                onClick = { status = "terjual" }
            )
            Text(stringResource(R.string.status_terjual))
        }

        errorValidasi?.let { pesan ->
            Text(text = pesan, color = MaterialTheme.colorScheme.error)
        }

        if (statusAksi is StatusAksiHewan.Error) {
            Text(text = statusAksi.message, color = MaterialTheme.colorScheme.error)
        }

        // Tombol simpan. Dinonaktifkan dan menampilkan loading saat request sedang berjalan.
        Button(
            onClick = { simpan() },
            enabled = statusAksi !is StatusAksiHewan.Loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height))
        ) {
            if (statusAksi is StatusAksiHewan.Loading) {
                CircularProgressIndicator(modifier = Modifier.height(24.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.btn_simpan))
            }
        }

        // Tombol batal kembali ke daftar tanpa menyimpan.
        TextButton(onClick = onSelesai) {
            Text(stringResource(R.string.btn_batal))
        }
    }
}

// Field tanggal lahir yang membuka kalender saat diklik.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PilihTanggalLahir(
    tanggal: String,
    onTanggalDipilih: (String) -> Unit
) {
    var tampilkanKalender by remember { mutableStateOf(false) }

    Box {
        // Kotak teks hanya menampilkan hasil, jadi pengguna tidak bisa mengetik manual.
        OutlinedTextField(
            value = tanggal,
            onValueChange = {},
            readOnly = true,
            label = { Text("Tanggal lahir") },
            trailingIcon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
            modifier = Modifier.fillMaxWidth()
        )
        // Lapisan transparan di atas kotak teks, supaya seluruh area bisa diklik.
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { tampilkanKalender = true }
        )
    }

    if (tampilkanKalender) {
        // Tanggal yang sudah ada dijadikan pilihan awal saat kalender dibuka.
        val pilihanAwal = if (tanggal.isBlank()) null else parseTanggal(tanggal)
        val stateKalender = rememberDatePickerState(initialSelectedDateMillis = pilihanAwal)

        DatePickerDialog(
            onDismissRequest = { tampilkanKalender = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Simpan hanya jika pengguna sudah memilih tanggal.
                        stateKalender.selectedDateMillis?.let { millis ->
                            onTanggalDipilih(formatTanggal(millis))
                        }
                        tampilkanKalender = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanKalender = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = stateKalender)
        }
    }
}

// Mengubah milidetik dari DatePicker menjadi teks "yyyy-MM-dd" sesuai format backend.
// DatePicker menyimpan tanggal sebagai tengah malam UTC, jadi zona waktunya dibuat UTC juga.
private fun formatTanggal(millis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    formatter.timeZone = TimeZone.getTimeZone("UTC")
    return formatter.format(Date(millis))
}

// Kebalikannya: mengubah teks "yyyy-MM-dd" menjadi milidetik untuk pilihan awal kalender.
private fun parseTanggal(tanggal: String): Long? {
    return try {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        formatter.timeZone = TimeZone.getTimeZone("UTC")
        formatter.parse(tanggal)?.time
    } catch (_: ParseException) {
        null
    }
}