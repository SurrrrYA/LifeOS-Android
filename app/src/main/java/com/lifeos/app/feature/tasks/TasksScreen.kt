package com.lifeos.app.feature.tasks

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.EmptyState
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.designsystem.component.LifeOSFilterChipRow
import com.lifeos.app.core.designsystem.component.LifeOSProgressRing
import com.lifeos.app.core.designsystem.component.LifeOSSearchField
import com.lifeos.app.core.designsystem.component.ScreenTitle
import com.lifeos.app.core.designsystem.component.SectionHeader
import com.lifeos.app.core.util.label
import com.lifeos.app.core.util.shortLabel
import com.lifeos.app.data.local.entity.Priority
import com.lifeos.app.data.local.entity.TaskEntity
import com.lifeos.app.data.local.entity.TaskStatus
import com.lifeos.app.feature.tasks.components.TaskItem

@Composable
fun TasksScreen(
    onAddTask: () -> Unit,
    onEditTask: (String) -> Unit,
    viewModel: TasksViewModel = hiltViewModel()
) {
    var pendingDelete by remember { mutableStateOf<TaskEntity?>(null) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScreenTitle(
                    title = "Tugas",
                    subtitle = "${viewModel.activeCount} tugas aktif • ${viewModel.completedCount} selesai"
                )
            }
            item { TaskProgressCard(viewModel) }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LifeOSSearchField(
                        value = viewModel.query,
                        onValueChange = { viewModel.query = it },
                        placeholder = "Cari tugas...",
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
            item {
                LifeOSFilterChipRow(
                    options = TaskStatus.entries.map { it.shortLabel() },
                    selected = viewModel.statusFilter?.shortLabel(),
                    onSelect = { label ->
                        viewModel.statusFilter = TaskStatus.entries.firstOrNull { it.shortLabel() == label }
                    }
                )
            }
            if (viewModel.showFilters) {
                item {
                    LifeOSFilterChipRow(
                        options = Priority.entries.map { it.label() },
                        selected = viewModel.priorityFilter?.label(),
                        onSelect = { label ->
                            viewModel.priorityFilter = Priority.entries.firstOrNull { it.label() == label }
                        },
                        allLabel = "Semua prioritas"
                    )
                }
                if (viewModel.categories.isNotEmpty()) {
                    item {
                        LifeOSFilterChipRow(
                            options = viewModel.categories,
                            selected = viewModel.categoryFilter,
                            onSelect = { viewModel.categoryFilter = it },
                            allLabel = "Semua kategori"
                        )
                    }
                }
            }
            item {
                SectionHeader(
                    title = "Daftar tugas",
                    subtitle = "${viewModel.filtered.size} item ditampilkan"
                )
            }
            if (viewModel.filtered.isEmpty()) {
                item {
                    EmptyState(
                        title = if (viewModel.tasks.isEmpty()) "Belum ada tugas" else "Tidak ada hasil",
                        message = if (viewModel.tasks.isEmpty()) {
                            "Mulai kelola harianmu dengan menambahkan tugas pertama."
                        } else {
                            "Coba ubah kata kunci atau filter yang dipilih."
                        },
                        actionLabel = if (viewModel.tasks.isEmpty()) "Tambah tugas" else null,
                        onAction = if (viewModel.tasks.isEmpty()) onAddTask else null
                    )
                }
            } else {
                items(viewModel.filtered, key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        onClick = { onEditTask(task.id) },
                        onToggle = { viewModel.toggleStatus(task) },
                        onDelete = { pendingDelete = task }
                    )
                }
            }
            item { Spacer(Modifier.height(84.dp)) }
        }

        ExtendedFloatingActionButton(
            onClick = onAddTask,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Tugas") }
        )
    }

    if (pendingDelete != null) {
        ConfirmDeleteDialog(
            message = "Tugas \"${pendingDelete?.title}\" akan dihapus.",
            onConfirm = {
                pendingDelete?.let(viewModel::delete)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun TaskProgressCard(viewModel: TasksViewModel) {
    LifeOSCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LifeOSProgressRing(progress = viewModel.progress) {
                Text(
                    text = "${viewModel.progress.toInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Progress produktivitas",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${viewModel.completedCount} dari ${viewModel.tasks.size} tugas selesai",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${viewModel.activeCount} tugas masih aktif",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
