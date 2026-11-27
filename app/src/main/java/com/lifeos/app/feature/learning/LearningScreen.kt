package com.lifeos.app.feature.learning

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
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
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
import com.lifeos.app.core.designsystem.component.LifeOSProgressRing
import com.lifeos.app.core.designsystem.component.LifeOSSearchField
import com.lifeos.app.core.designsystem.component.ScreenTitle
import com.lifeos.app.core.designsystem.component.SectionHeader
import com.lifeos.app.data.local.entity.LearningTrackEntity
import com.lifeos.app.feature.learning.components.LearningTrackCard

@Composable
fun LearningScreen(
    onAddTrack: () -> Unit,
    onEditTrack: (String) -> Unit,
    viewModel: LearningViewModel = hiltViewModel()
) {
    var pendingDelete by remember { mutableStateOf<LearningTrackEntity?>(null) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScreenTitle(
                    title = "Pembelajaran",
                    subtitle = "${viewModel.tracks.size} track • ${viewModel.completedModules}/${viewModel.totalModules} modul selesai"
                )
            }
            item {
                LifeOSCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LifeOSProgressRing(progress = viewModel.overallProgress) {
                            Text(
                                text = "${viewModel.overallProgress.toInt()}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Overall progress",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Terus lanjutkan modul pembelajaranmu.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item {
                LifeOSSearchField(
                    value = viewModel.query,
                    onValueChange = { viewModel.query = it },
                    placeholder = "Cari track atau topik..."
                )
            }
            item {
                SectionHeader(
                    title = "Learning track",
                    subtitle = "${viewModel.filtered.size} track ditampilkan"
                )
            }
            if (viewModel.filtered.isEmpty()) {
                item {
                    EmptyState(
                        title = "Belum ada learning track",
                        message = "Catat topik yang sedang dipelajari dan pantau progress modulnya.",
                        actionLabel = "Tambah track",
                        onAction = onAddTrack
                    )
                }
            } else {
                items(viewModel.filtered, key = { it.id }) { track ->
                    LearningTrackCard(
                        track = track,
                        progress = viewModel.progressFor(track),
                        onClick = { onEditTrack(track.id) },
                        onAddModule = { viewModel.addModule(track) },
                        onDelete = { pendingDelete = track }
                    )
                }
            }
            item { Spacer(Modifier.height(84.dp)) }
        }

        ExtendedFloatingActionButton(
            onClick = onAddTrack,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Track") }
        )
    }

    if (pendingDelete != null) {
        ConfirmDeleteDialog(
            message = "Learning track \"${pendingDelete?.title}\" akan dihapus.",
            onConfirm = {
                pendingDelete?.let(viewModel::delete)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}
