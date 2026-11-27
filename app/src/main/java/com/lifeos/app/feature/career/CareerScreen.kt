package com.lifeos.app.feature.career

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.EmptyState
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.designsystem.component.LifeOSFilterChipRow
import com.lifeos.app.core.designsystem.component.LifeOSSearchField
import com.lifeos.app.core.designsystem.component.ScreenTitle
import com.lifeos.app.core.designsystem.component.SectionHeader
import com.lifeos.app.core.util.label
import com.lifeos.app.core.util.openUrl
import com.lifeos.app.data.local.entity.ApplicationStatus
import com.lifeos.app.data.local.entity.JobApplicationEntity
import com.lifeos.app.feature.career.components.ApplicationCard

@Composable
fun CareerScreen(
    onAddApplication: () -> Unit,
    onEditApplication: (String) -> Unit,
    onOpenApplication: (String) -> Unit,
    viewModel: CareerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var pendingDelete by remember { mutableStateOf<JobApplicationEntity?>(null) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScreenTitle(
                    title = "Karier",
                    subtitle = "${viewModel.applications.size} lamaran terlacak"
                )
            }
            item {
                LifeOSCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CareerStat("Proses aktif", viewModel.activeCount, Modifier.weight(1f))
                        HorizontalDivider(
                            modifier = Modifier
                                .height(36.dp)
                                .width(1.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        CareerStat("Interview", viewModel.interviewCount, Modifier.weight(1f))
                        HorizontalDivider(
                            modifier = Modifier
                                .height(36.dp)
                                .width(1.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        CareerStat("Diterima", viewModel.acceptedCount, Modifier.weight(1f))
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LifeOSSearchField(
                        value = viewModel.query,
                        onValueChange = { viewModel.query = it },
                        placeholder = "Cari perusahaan atau posisi...",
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
                        options = ApplicationStatus.entries.map { it.label() },
                        selected = viewModel.statusFilter?.label(),
                        onSelect = { label ->
                            viewModel.statusFilter = ApplicationStatus.entries.firstOrNull { it.label() == label }
                        },
                        allLabel = "Semua status"
                    )
                }
            }
            item {
                SectionHeader(
                    title = "Lamaran",
                    subtitle = "${viewModel.filtered.size} lamaran ditampilkan"
                )
            }
            if (viewModel.filtered.isEmpty()) {
                item {
                    EmptyState(
                        title = "Belum ada lamaran",
                        message = "Catat proses melamar kerja dan pantau setiap tahapan seleksinya.",
                        actionLabel = "Tambah lamaran",
                        onAction = onAddApplication
                    )
                }
            } else {
                items(viewModel.filtered, key = { it.id }) { application ->
                    ApplicationCard(
                        application = application,
                        onClick = { onOpenApplication(application.id) },
                        onEdit = { onEditApplication(application.id) },
                        onDelete = { pendingDelete = application },
                        onOpenLink = { openUrl(context, application.jobUrl) }
                    )
                }
            }
            item { Spacer(Modifier.height(84.dp)) }
        }

        ExtendedFloatingActionButton(
            onClick = onAddApplication,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Lamaran") }
        )
    }

    if (pendingDelete != null) {
        ConfirmDeleteDialog(
            message = "Lamaran di ${pendingDelete?.company} akan dihapus.",
            onConfirm = {
                pendingDelete?.let(viewModel::delete)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun CareerStat(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
