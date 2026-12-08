package com.fana06.ternakku.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fana06.ternakku.ui.components.AnimalMark
import com.fana06.ternakku.ui.components.ErrorState
import com.fana06.ternakku.ui.components.LoadingState
import com.fana06.ternakku.ui.components.StatusPill
import com.fana06.ternakku.ui.components.formatRupiah
import com.fana06.ternakku.viewmodel.HewanViewModel

@Composable
fun HewanDetailScreen(
    id: Int,
    viewModel: HewanViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleted: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
    LaunchedEffect(id) { viewModel.loadDetail(id) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Kembali") }
            Text("Detail ternak", style = MaterialTheme.typography.titleLarge)
        }
        when {
            state.isLoadingDetail -> LoadingState("Memuat detail ternak...")
            state.error != null && state.selectedHewan == null -> ErrorState(state.error.orEmpty(), { viewModel.loadDetail(id) })
            state.selectedHewan != null -> {
                val item = state.selectedHewan!!
                Spacer(Modifier.height(18.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        AnimalMark(item.jenis, Modifier.padding(4.dp))
                        Text(item.nama, style = MaterialTheme.typography.headlineSmall)
                        Text(item.jenis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        StatusPill(item.status)
                        Text(formatRupiah(item.harga), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(Modifier.height(16.dp))
                DetailLine(Icons.Outlined.Pets, "Jenis hewan", item.jenis)
                DetailLine(Icons.Outlined.CalendarMonth, "Tanggal lahir", item.tanggalLahir?.ifBlank { "-" } ?: "Tidak dicatat")
                DetailLine(Icons.Outlined.Payments, "Harga", formatRupiah(item.harga))
                DetailLine(Icons.Outlined.Pets, "Status", if (item.status == "tersedia") "Tersedia" else "Terjual")
                Spacer(Modifier.weight(1f))
                if (!state.error.isNullOrBlank()) {
                    Text(state.error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { showDeleteDialog = true }, modifier = Modifier.weight(1f), enabled = !state.isSaving) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = null)
                        Spacer(Modifier.width(7.dp))
                        Text("Hapus")
                    }
                    Button(onClick = onEdit, modifier = Modifier.weight(1f), enabled = !state.isSaving) {
                        Icon(Icons.Outlined.Edit, contentDescription = null)
                        Text("Edit")
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus data ternak?") },
            text = { Text("Data ini akan dihapus dari katalog dan tidak dapat dipulihkan.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.delete(id, onDeleted)
                    }
                ) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") } }
        )
    }
}

@Composable
private fun DetailLine(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
