package com.lifeos.app.feature.work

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
import com.lifeos.app.data.local.entity.WorkItemEntity
import com.lifeos.app.data.local.entity.WorkStatus
import com.lifeos.app.feature.work.components.WorkCard

@Composable
fun WorkScreen(
    onAddWork: () -> Unit,
    onOpenWork: (String) -> Unit,
    onEditWork: (String) -> Unit,
    viewModel: WorkViewModel = hiltViewModel()
) {
    var pendingDelete by remember { mutableStateOf<WorkItemEntity?>(null) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScreenTitle(
                    title = "Pekerjaan",
                    subtitle = "${viewModel.activeCount} program aktif • ${viewModel.works.size} total program"
                )
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LifeOSSearchField(
                        value = viewModel.query,
                        onValueChange = { viewModel.query = it },
                        placeholder = "Cari program atau organisasi...",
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
                        options = WorkStatus.entries.map { it.label() },
                        selected = viewModel.statusFilter?.label(),
                        onSelect = { label ->
                            viewModel.statusFilter = WorkStatus.entries.firstOrNull { it.label() == label }
                        },
                        allLabel = "Semua status"
                    )
                }
            }
            item {
                SectionHeader(
                    title = "Program kerja",
                    subtitle = "${viewModel.filtered.size} program ditampilkan"
                )
            }
            if (viewModel.filtered.isEmpty()) {
                item {
                    EmptyState(
                        title = "Belum ada program",
                        message = "Catat magang, pekerjaan, freelance, atau organisasi yang sedang dijalani.",
                        actionLabel = "Tambah program",
                        onAction = onAddWork
                    )
                }
            } else {
                items(viewModel.filtered, key = { it.id }) { work ->
                    val (completed, total) = viewModel.milestoneSummary(work.id)
                    WorkCard(
                        work = work,
                        progress = viewModel.progressFor(work.id),
                        completedMilestones = completed,
                        totalMilestones = total,
                        onClick = { onOpenWork(work.id) },
                        onEdit = { onEditWork(work.id) },
                        onDelete = { pendingDelete = work }
                    )
                }
            }
            item { Spacer(Modifier.height(84.dp)) }
        }

        ExtendedFloatingActionButton(
            onClick = onAddWork,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Program") }
        )
    }

    if (pendingDelete != null) {
        ConfirmDeleteDialog(
            message = "Program \"${pendingDelete?.name}\" beserta milestone-nya akan dihapus.",
            onConfirm = {
                pendingDelete?.let(viewModel::delete)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}
