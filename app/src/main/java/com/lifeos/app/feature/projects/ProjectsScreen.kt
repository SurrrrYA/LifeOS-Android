package com.lifeos.app.feature.projects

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.EmptyState
import com.lifeos.app.core.designsystem.component.LifeOSFilterChipRow
import com.lifeos.app.core.designsystem.component.LifeOSSearchField
import com.lifeos.app.core.designsystem.component.ScreenTitle
import com.lifeos.app.core.designsystem.component.SectionHeader
import com.lifeos.app.core.util.label
import com.lifeos.app.core.util.openUrl
import com.lifeos.app.data.local.entity.ProjectEntity
import com.lifeos.app.data.local.entity.ProjectStatus
import com.lifeos.app.feature.projects.components.ProjectCard

@Composable
fun ProjectsScreen(
    onAddProject: () -> Unit,
    onEditProject: (String) -> Unit,
    viewModel: ProjectsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var pendingDelete by remember { mutableStateOf<ProjectEntity?>(null) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScreenTitle(
                    title = "Proyek",
                    subtitle = "${viewModel.projects.size} proyek • ${viewModel.filtered.size} ditampilkan"
                )
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LifeOSSearchField(
                        value = viewModel.query,
                        onValueChange = { viewModel.query = it },
                        placeholder = "Cari nama atau deskripsi proyek...",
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
                        options = ProjectStatus.entries.map { it.label() },
                        selected = viewModel.statusFilter?.label(),
                        onSelect = { label ->
                            viewModel.statusFilter = ProjectStatus.entries.firstOrNull { it.label() == label }
                        },
                        allLabel = "Semua status"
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
                    title = "Portofolio proyek",
                    subtitle = "Karya pribadi dan eksperimen"
                )
            }
            if (viewModel.filtered.isEmpty()) {
                item {
                    EmptyState(
                        title = "Belum ada proyek",
                        message = "Tambahkan proyek pribadi, portofolio, atau eksperimen yang sedang dikerjakan.",
                        actionLabel = "Tambah proyek",
                        onAction = onAddProject
                    )
                }
            } else {
                items(viewModel.filtered, key = { it.id }) { project ->
                    ProjectCard(
                        project = project,
                        taskCount = viewModel.taskCounts[project.id] ?: 0,
                        onClick = { onEditProject(project.id) },
                        onEdit = { onEditProject(project.id) },
                        onDelete = { pendingDelete = project },
                        onOpenGithub = { openUrl(context, project.githubUrl) },
                        onOpenDemo = { openUrl(context, project.demoUrl) }
                    )
                }
            }
            item { Spacer(Modifier.height(84.dp)) }
        }

        ExtendedFloatingActionButton(
            onClick = onAddProject,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Proyek") }
        )
    }

    if (pendingDelete != null) {
        ConfirmDeleteDialog(
            message = "Proyek \"${pendingDelete?.name}\" akan dihapus.",
            onConfirm = {
                pendingDelete?.let(viewModel::delete)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}
