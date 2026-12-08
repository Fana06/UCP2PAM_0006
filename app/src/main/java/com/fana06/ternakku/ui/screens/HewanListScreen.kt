package com.fana06.ternakku.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fana06.ternakku.data.model.Hewan
import com.fana06.ternakku.ui.components.AnimalMark
import com.fana06.ternakku.ui.components.EmptyState
import com.fana06.ternakku.ui.components.ErrorState
import com.fana06.ternakku.ui.components.LoadingState
import com.fana06.ternakku.ui.components.StatusPill
import com.fana06.ternakku.ui.components.formatRupiah
import com.fana06.ternakku.viewmodel.HewanViewModel

@Composable
fun HewanListScreen(
    viewModel: HewanViewModel,
    onAdd: () -> Unit,
    onOpenDetail: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var search by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("Semua") }
    LaunchedEffect(Unit) { viewModel.loadAll() }
    val filtered = remember(state.items, search, filter) {
        state.items.filter { item ->
            val matchesSearch = item.nama.contains(search, true) || item.jenis.contains(search, true)
            val matchesFilter = when (filter) {
                "Tersedia" -> item.status.equals("tersedia", true)
                "Terjual" -> item.status.equals("terjual", true)
                else -> true
            }
            matchesSearch && matchesFilter
        }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp)) {
            Text("Katalog ternak", style = MaterialTheme.typography.headlineSmall)
            Text("Kelola seluruh data hewan yang tercatat.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth().padding(top = 17.dp),
                singleLine = true,
                placeholder = { Text("Cari nama atau jenis ternak") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                shape = RoundedCornerShape(16.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 12.dp, bottom = 14.dp)) {
                listOf("Semua", "Tersedia", "Terjual").forEach { value ->
                    FilterChip(
                        selected = filter == value,
                        onClick = { filter = value },
                        label = { Text(value) }
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("${filtered.size} data", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                Text("Terbaru", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            when {
                state.isLoading && state.items.isEmpty() -> LoadingState("Mengambil katalog...")
                state.error != null && state.items.isEmpty() -> ErrorState(state.error.orEmpty(), viewModel::loadAll)
                filtered.isEmpty() -> EmptyState(
                    title = if (state.items.isEmpty()) "Katalog masih kosong" else "Data tidak ditemukan",
                    message = if (state.items.isEmpty()) "Tambahkan data ternak pertama untuk mulai mengelola katalog." else "Coba kata kunci atau filter yang berbeda.",
                    actionLabel = if (state.items.isEmpty()) "Tambah ternak" else null,
                    onAction = if (state.items.isEmpty()) onAdd else null
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        HewanCard(item = item, onClick = { onOpenDetail(item.id) })
                    }
                    item { Spacer(Modifier.size(74.dp)) }
                }
            }
        }
        FloatingActionButton(
            onClick = onAdd,
            modifier = Modifier.align(Alignment.BottomEnd).padding(22.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Tambah ternak")
        }
    }
}

@Composable
private fun HewanCard(item: Hewan, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            AnimalMark(item.jenis, Modifier.size(58.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(item.jenis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatRupiah(item.harga), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(9.dp)) {
                StatusPill(item.status)
                Icon(Icons.Outlined.Inventory2, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
            }
        }
    }
}
