package com.lifeos.app.feature.career

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.DetailScaffold
import com.lifeos.app.core.designsystem.component.EmptyState
import com.lifeos.app.core.designsystem.component.GradientCard
import com.lifeos.app.core.designsystem.component.LifeOSBadge
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.designsystem.component.LoadingState
import com.lifeos.app.core.designsystem.component.SectionHeader
import com.lifeos.app.core.designsystem.component.badgeStyle
import com.lifeos.app.core.util.formatDate
import com.lifeos.app.core.util.label
import com.lifeos.app.core.util.openUrl
import com.lifeos.app.feature.career.components.StatusUpdateDialog
import com.lifeos.app.feature.career.components.TimelineItem

@Composable
fun CareerDetailScreen(
    onBack: () -> Unit,
    onEditApplication: (String) -> Unit,
    viewModel: CareerDetailViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val application = viewModel.application

    DetailScaffold(
        title = "Detail Lamaran",
        onBack = onBack,
        actions = {
            IconButton(onClick = { onEditApplication(viewModel.applicationId) }) {
                Icon(Icons.Outlined.Edit, contentDescription = "Edit lamaran")
            }
            IconButton(onClick = { viewModel.showDeleteDialog = true }) {
                Icon(Icons.Outlined.Delete, contentDescription = "Hapus lamaran")
            }
        }
    ) { padding ->
        if (viewModel.isLoading) {
            LoadingState(Modifier.padding(padding))
        } else if (application == null) {
            EmptyState(
                title = "Lamaran tidak ditemukan",
                message = "Data mungkin sudah dihapus.",
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GradientCard {
                        LifeOSBadge(application.status.label(), application.status.badgeStyle())
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = application.position,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = application.company,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Dilamar ${formatDate(application.appliedDate)}" +
                                if (application.source.isNotBlank()) " • ${application.source}" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (application.jobUrl.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            TextButton(onClick = { openUrl(context, application.jobUrl) }) {
                                Icon(
                                    Icons.Outlined.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.width(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Buka lowongan")
                            }
                        }
                    }
                }
                item {
                    SectionHeader(
                        title = "Timeline seleksi",
                        subtitle = "${viewModel.timeline.size} tahapan tercatat",
                        actionLabel = "Perbarui",
                        onAction = { viewModel.showUpdateDialog = true }
                    )
                }
                if (viewModel.timeline.isEmpty()) {
                    item {
                        LifeOSCard {
                            Text(
                                text = "Belum ada riwayat status.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    itemsIndexed(viewModel.timeline, key = { _, item -> item.id }) { index, event ->
                        TimelineItem(
                            event = event,
                            isLast = index == viewModel.timeline.lastIndex
                        )
                    }
                }
                if (application.notes.isNotBlank()) {
                    item {
                        LifeOSCard {
                            Text("Catatan", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = application.notes,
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

    if (viewModel.showUpdateDialog && application != null) {
        StatusUpdateDialog(
            currentStatus = application.status,
            onDismiss = { viewModel.showUpdateDialog = false },
            onSave = { status, note, date ->
                viewModel.updateStatus(status, note, date)
                viewModel.showUpdateDialog = false
            }
        )
    }

    if (viewModel.showDeleteDialog) {
        ConfirmDeleteDialog(
            message = "Lamaran ini akan dihapus.",
            onConfirm = {
                viewModel.showDeleteDialog = false
                viewModel.delete(onBack)
            },
            onDismiss = { viewModel.showDeleteDialog = false }
        )
    }
}
