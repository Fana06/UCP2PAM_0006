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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fana06.ternakku.data.model.Hewan
import com.fana06.ternakku.ui.components.AnimalMark
import com.fana06.ternakku.ui.components.ErrorState
import com.fana06.ternakku.ui.components.LoadingState
import com.fana06.ternakku.ui.components.StatusPill
import com.fana06.ternakku.ui.components.SummaryMetric
import com.fana06.ternakku.ui.components.formatRupiah
import com.fana06.ternakku.viewmodel.HewanViewModel

@Composable
fun DashboardScreen(
    username: String,
    viewModel: HewanViewModel,
    onOpenCatalog: () -> Unit,
    onAddAnimal: () -> Unit,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.loadAll() }
    val available = state.items.count { it.status.equals("tersedia", true) }
    val sold = state.items.count { it.status.equals("terjual", true) }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp), modifier = Modifier.weight(1f)) {
                Surface(shape = RoundedCornerShape(15.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(45.dp)) {
                    Icon(Icons.Outlined.Pets, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(10.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("TernakKU", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Text("FARM MANAGEMENT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = onLogout) {
                Icon(Icons.Outlined.Logout, contentDescription = "Keluar", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("Selamat datang, ${username.ifBlank { "Peternak" }}", style = MaterialTheme.typography.headlineSmall)
            Text("Pantau kondisi ternak dan kelola katalog hari ini.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Column(Modifier.padding(21.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Text("RINGKASAN PETERNAKAN", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.74f), style = MaterialTheme.typography.labelLarge)
                Text("Semua data ternak,\ndalam satu kendali.", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.headlineMedium)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Inventory2, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f), modifier = Modifier.size(17.dp))
                    Text("Data tersinkronisasi dengan server", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            SummaryMetric("Total ternak", state.items.size.toString(), Icons.Outlined.Pets, Modifier.weight(1f))
            SummaryMetric("Tersedia", available.toString(), Icons.Outlined.Inventory2, Modifier.weight(1f), MaterialTheme.colorScheme.primary)
            SummaryMetric("Terjual", sold.toString(), Icons.Outlined.Sell, Modifier.weight(1f), MaterialTheme.colorScheme.secondary)
        }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Ternak terbaru", style = MaterialTheme.typography.titleLarge)
                Text("Pembaruan terakhir dari katalog", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = onOpenCatalog) { Text("Lihat semua") }
        }

        when {
            state.isLoading && state.items.isEmpty() -> LoadingState("Memuat ringkasan ternak...")
            state.error != null && state.items.isEmpty() -> ErrorState(state.error.orEmpty(), viewModel::loadAll)
            state.items.isEmpty() -> Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Belum ada data ternak.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = onAddAnimal) { Text("Tambah data pertama") }
            }
            else -> state.items.take(4).forEach { item -> RecentAnimalRow(item, onClick = onOpenCatalog) }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Outlined.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Tambahkan ternak baru", style = MaterialTheme.typography.titleMedium)
                    Text("Catat identitas, harga, dan statusnya.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                }
                TextButton(onClick = onAddAnimal) { Text("Tambah") }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun RecentAnimalRow(item: Hewan, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AnimalMark(item.jenis)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.nama, style = MaterialTheme.typography.titleMedium)
                Text(item.jenis, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                Text(formatRupiah(item.harga), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
            }
            StatusPill(item.status)
        }
    }
}
