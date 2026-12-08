package com.fana06.ternakku.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fana06.ternakku.data.model.HewanRequest
import com.fana06.ternakku.viewmodel.HewanViewModel

@Composable
fun HewanFormScreen(
    animalId: String,
    viewModel: HewanViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val id = animalId.toIntOrNull()
    val isEdit = id != null
    var nama by rememberSaveable(animalId) { mutableStateOf("") }
    var jenis by rememberSaveable(animalId) { mutableStateOf("") }
    var tanggalLahir by rememberSaveable(animalId) { mutableStateOf("") }
    var harga by rememberSaveable(animalId) { mutableStateOf("") }
    var status by rememberSaveable(animalId) { mutableStateOf("tersedia") }
    var formError by rememberSaveable(animalId) { mutableStateOf<String?>(null) }
    var initialized by rememberSaveable(animalId) { mutableStateOf(!isEdit) }

    LaunchedEffect(animalId) {
        viewModel.clearError()
        if (id != null) viewModel.loadDetail(id)
    }
    LaunchedEffect(state.selectedHewan?.id) {
        val item = state.selectedHewan
        if (id != null && item?.id == id && !initialized) {
            nama = item.nama
            jenis = item.jenis
            tanggalLahir = item.tanggalLahir.orEmpty()
            harga = item.harga.toString()
            status = item.status
            initialized = true
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Kembali") }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(if (isEdit) "Ubah data ternak" else "Tambah ternak", style = MaterialTheme.typography.titleLarge)
                Text(if (isEdit) "Perbarui informasi ternak." else "Lengkapi informasi hewan baru.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (isEdit && state.isLoadingDetail && !initialized) {
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                androidx.compose.material3.CircularProgressIndicator()
                Text("Mengambil data ternak...")
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 16.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it; formError = null; viewModel.clearError() },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nama ternak") },
                    leadingIcon = { Icon(Icons.Outlined.Pets, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(15.dp)
                )
                OutlinedTextField(
                    value = jenis,
                    onValueChange = { jenis = it; formError = null; viewModel.clearError() },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Jenis") },
                    placeholder = { Text("Sapi, kambing, domba, ayam...") },
                    singleLine = true,
                    shape = RoundedCornerShape(15.dp)
                )
                OutlinedTextField(
                    value = tanggalLahir,
                    onValueChange = { tanggalLahir = it; formError = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Tanggal lahir (opsional)") },
                    placeholder = { Text("YYYY-MM-DD") },
                    leadingIcon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(15.dp)
                )
                OutlinedTextField(
                    value = harga,
                    onValueChange = { harga = it.filter(Char::isDigit); formError = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Harga (Rupiah)") },
                    leadingIcon = { Icon(Icons.Outlined.Payments, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(15.dp)
                )
                Text("Status ternak", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    FilterChip(selected = status == "tersedia", onClick = { status = "tersedia" }, label = { Text("Tersedia") })
                    FilterChip(selected = status == "terjual", onClick = { status = "terjual" }, label = { Text("Terjual") })
                }
                if (!formError.isNullOrBlank()) {
                    Text(formError ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                if (!state.error.isNullOrBlank()) {
                    Text(state.error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(5.dp))
                Button(
                    onClick = {
                        val parsedPrice = harga.toIntOrNull()
                        formError = when {
                            nama.isBlank() -> "Nama ternak wajib diisi."
                            jenis.isBlank() -> "Jenis ternak wajib diisi."
                            parsedPrice == null || parsedPrice <= 0 -> "Harga harus lebih dari 0."
                            tanggalLahir.isNotBlank() && !tanggalLahir.matches(Regex("""\d{4}-\d{2}-\d{2}""")) -> "Tanggal harus menggunakan format YYYY-MM-DD."
                            else -> null
                        }
                        if (formError == null && parsedPrice != null) {
                            val request = HewanRequest(
                                nama = nama.trim(),
                                jenis = jenis.trim(),
                                tanggalLahir = tanggalLahir.trim().takeIf { it.isNotEmpty() },
                                harga = parsedPrice,
                                status = status
                            )
                            if (id == null) viewModel.create(request, onSaved) else viewModel.update(id, request, onSaved)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    enabled = !state.isSaving
                ) {
                    if (state.isSaving) {
                        androidx.compose.material3.CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.padding(2.dp), color = MaterialTheme.colorScheme.onPrimary)
                    } else {
                        Text(if (isEdit) "Simpan perubahan" else "Simpan ternak")
                    }
                }
                TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth(), enabled = !state.isSaving) { Text("Batal") }
            }
        }
    }
}
