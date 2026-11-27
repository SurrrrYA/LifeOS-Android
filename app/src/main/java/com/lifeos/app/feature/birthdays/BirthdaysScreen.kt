package com.lifeos.app.feature.birthdays

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.EmptyState
import com.lifeos.app.core.designsystem.component.LifeOSFilterChipRow
import com.lifeos.app.core.designsystem.component.LifeOSSearchField
import com.lifeos.app.core.designsystem.component.ScreenTitle
import com.lifeos.app.core.designsystem.component.SectionHeader
import com.lifeos.app.core.util.label
import com.lifeos.app.data.local.entity.ImportantDateCategory
import com.lifeos.app.data.local.entity.ImportantDateEntity
import com.lifeos.app.feature.birthdays.components.BirthdayCard

@Composable
fun BirthdaysScreen(
    onAddBirthday: () -> Unit,
    onEditBirthday: (String) -> Unit,
    viewModel: BirthdaysViewModel = hiltViewModel()
) {
    var pendingDelete by remember { mutableStateOf<ImportantDateEntity?>(null) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScreenTitle(
                    title = "Ulang Tahun",
                    subtitle = "${viewModel.items.size} tanggal tersimpan • ${viewModel.withinSevenDays} dalam 7 hari"
                )
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LifeOSSearchField(
                        value = viewModel.query,
                        onValueChange = { viewModel.query = it },
                        placeholder = "Cari nama...",
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(onClick = { viewModel.showFilters = !viewModel.showFilters }) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Filter",
                            tint = if (viewModel.showFilters) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (viewModel.showFilters) {
                item {
                    LifeOSFilterChipRow(
                        options = ImportantDateCategory.entries.map { it.label() },
                        selected = viewModel.categoryFilter?.label(),
                        onSelect = { label ->
                            viewModel.categoryFilter = ImportantDateCategory.entries.firstOrNull { it.label() == label }
                        },
                        allLabel = "Semua kategori"
                    )
                }
            }
            item {
                SectionHeader(
                    title = "Tanggal terdekat",
                    subtitle = "Diurutkan berdasarkan ulang tahun berikutnya"
                )
            }
            if (viewModel.upcoming.isEmpty()) {
                item {
                    EmptyState(
                        title = "Belum ada tanggal penting",
                        message = "Simpan ulang tahun keluarga, teman, atau pasangan agar tidak terlewat.",
                        icon = Icons.Outlined.Cake,
                        actionLabel = "Tambah tanggal",
                        onAction = onAddBirthday
                    )
                }
            } else {
                items(viewModel.upcoming, key = { it.item.id }) { entry ->
                    BirthdayCard(
                        entry = entry,
                        onClick = { onEditBirthday(entry.item.id) },
                        onDelete = { pendingDelete = entry.item }
                    )
                }
            }
            item { Spacer(Modifier.height(84.dp)) }
        }

        ExtendedFloatingActionButton(
            onClick = onAddBirthday,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Tanggal") }
        )
    }

    if (pendingDelete != null) {
        ConfirmDeleteDialog(
            message = "Tanggal penting untuk \"${pendingDelete?.name}\" akan dihapus.",
            onConfirm = {
                pendingDelete?.let(viewModel::delete)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}
