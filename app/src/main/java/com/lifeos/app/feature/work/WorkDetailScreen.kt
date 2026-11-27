package com.lifeos.app.feature.work

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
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
import com.lifeos.app.core.designsystem.component.BadgeStyle
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.DetailScaffold
import com.lifeos.app.core.designsystem.component.EmptyState
import com.lifeos.app.core.designsystem.component.GradientCard
import com.lifeos.app.core.designsystem.component.LifeOSBadge
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.designsystem.component.LifeOSProgressBar
import com.lifeos.app.core.designsystem.component.LoadingState
import com.lifeos.app.core.designsystem.component.SectionHeader
import com.lifeos.app.core.designsystem.component.badgeStyle
import com.lifeos.app.core.util.formatDate
import com.lifeos.app.core.util.label
import com.lifeos.app.core.util.relativeDayLabel
import com.lifeos.app.data.local.entity.MilestoneEntity
import com.lifeos.app.feature.work.components.MilestoneDialog
import com.lifeos.app.feature.work.components.MilestoneItem

@Composable
fun WorkDetailScreen(
    onBack: () -> Unit,
    onEditWork: (String) -> Unit,
    onEditTask: (String) -> Unit,
    viewModel: WorkDetailViewModel = hiltViewModel()
) {
    var showMilestoneDialog by remember { mutableStateOf(false) }
    var editingMilestone by remember { mutableStateOf<MilestoneEntity?>(null) }
    var pendingMilestoneDelete by remember { mutableStateOf<MilestoneEntity?>(null) }

    DetailScaffold(
        title = "Detail Program",
        onBack = onBack,
        actions = {
            IconButton(onClick = { onEditWork(viewModel.workId) }) {
                Icon(Icons.Outlined.Edit, contentDescription = "Edit program")
            }
            IconButton(onClick = { viewModel.showDeleteWorkDialog = true }) {
                Icon(Icons.Outlined.Delete, contentDescription = "Hapus program")
            }
        }
    ) { padding ->
        val work = viewModel.work
        when {
            viewModel.isLoading -> LoadingState(Modifier.padding(padding))
            work == null -> EmptyState(
                title = "Program tidak ditemukan",
                message = "Program mungkin sudah dihapus.",
                modifier = Modifier.padding(padding)
            )
            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GradientCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LifeOSBadge(work.type.label(), BadgeStyle.SECONDARY)
                            LifeOSBadge(work.status.label(), work.status.badgeStyle())
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = work.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (work.organization.isNotBlank()) {
                            Text(
                                text = work.organization,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (work.startDate != null || work.endDate != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${formatDate(work.startDate)} — ${formatDate(work.endDate)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LifeOSProgressBar(
                                progress = viewModel.progress,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "${viewModel.progress.toInt()}%",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${viewModel.completedMilestones} dari ${viewModel.milestones.size} milestone selesai",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (work.description.isNotBlank() || work.targetOutcome.isNotBlank()) {
                    item {
                        LifeOSCard {
                            if (work.description.isNotBlank()) {
                                Text(
                                    text = "Deskripsi",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = work.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (work.targetOutcome.isNotBlank()) {
                                if (work.description.isNotBlank()) Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "Target hasil",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = work.targetOutcome,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                item {
                    SectionHeader(
                        title = "Milestone",
                        subtitle = "Tahapan dan target program",
                        actionLabel = "Tambah",
                        onAction = {
                            editingMilestone = null
                            showMilestoneDialog = true
                        }
                    )
                }
                if (viewModel.milestones.isEmpty()) {
                    item {
                        LifeOSCard {
                            Text(
                                text = "Belum ada milestone",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Tambahkan tahapan agar progress program terukur otomatis.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(viewModel.milestones, key = { it.id }) { milestone ->
                        MilestoneItem(
                            milestone = milestone,
                            onToggle = { viewModel.toggleMilestone(milestone) },
                            onEdit = {
                                editingMilestone = milestone
                                showMilestoneDialog = true
                            },
                            onDelete = { pendingMilestoneDelete = milestone }
                        )
                    }
                }
                item {
                    SectionHeader(
                        title = "Tugas terkait",
                        subtitle = "${viewModel.tasks.size} tugas terhubung ke program ini"
                    )
                }
                if (viewModel.tasks.isEmpty()) {
                    item {
                        Text(
                            text = "Belum ada tugas yang ditautkan. Pilih program ini saat membuat atau mengedit tugas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                } else {
                    items(viewModel.tasks, key = { it.id }) { task ->
                        LifeOSCard(
                            onClick = { onEditTask(task.id) },
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    if (task.dueDate != null) {
                                        Text(
                                            text = relativeDayLabel(task.dueDate),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                LifeOSBadge(task.status.label(), task.status.badgeStyle())
                            }
                        }
                    }
                }
                if (work.notes.isNotBlank()) {
                    item {
                        LifeOSCard {
                            Text("Catatan", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = work.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    if (showMilestoneDialog) {
        MilestoneDialog(
            milestone = editingMilestone,
            onDismiss = { showMilestoneDialog = false },
            onSave = { title, description, dueDate ->
                viewModel.saveMilestone(editingMilestone?.id, title, description, dueDate)
                showMilestoneDialog = false
            }
        )
    }

    if (pendingMilestoneDelete != null) {
        ConfirmDeleteDialog(
            message = "Milestone \"${pendingMilestoneDelete?.title}\" akan dihapus.",
            onConfirm = {
                pendingMilestoneDelete?.let(viewModel::deleteMilestone)
                pendingMilestoneDelete = null
            },
            onDismiss = { pendingMilestoneDelete = null }
        )
    }

    if (viewModel.showDeleteWorkDialog) {
        ConfirmDeleteDialog(
            message = "Program ini akan dihapus dari daftar.",
            onConfirm = {
                viewModel.showDeleteWorkDialog = false
                viewModel.deleteWork(onBack)
            },
            onDismiss = { viewModel.showDeleteWorkDialog = false }
        )
    }
}
