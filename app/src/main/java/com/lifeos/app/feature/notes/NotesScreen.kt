package com.lifeos.app.feature.notes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Description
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
import com.lifeos.app.data.local.entity.NoteEntity
import com.lifeos.app.feature.notes.components.NoteCard

@Composable
fun NotesScreen(
    onAddNote: () -> Unit,
    onEditNote: (String) -> Unit,
    viewModel: NotesViewModel = hiltViewModel()
) {
    var pendingDelete by remember { mutableStateOf<NoteEntity?>(null) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScreenTitle(
                    title = if (viewModel.showArchived) "Arsip Catatan" else "Catatan",
                    subtitle = "${viewModel.filtered.size} catatan • ${viewModel.favoriteCount} favorit"
                )
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LifeOSSearchField(
                        value = viewModel.query,
                        onValueChange = { viewModel.query = it },
                        placeholder = "Cari judul, isi, atau tag...",
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.height(0.dp))
                    IconButton(onClick = { viewModel.showArchived = !viewModel.showArchived }) {
                        Icon(
                            imageVector = Icons.Outlined.Archive,
                            contentDescription = if (viewModel.showArchived) "Kembali ke catatan" else "Lihat arsip",
                            tint = if (viewModel.showArchived) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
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
            item {
                SectionHeader(
                    title = if (viewModel.showArchived) "Catatan diarsipkan" else "Catatan terbaru",
                    subtitle = "${viewModel.archivedCount} catatan di arsip"
                )
            }
            if (viewModel.filtered.isEmpty()) {
                item {
                    EmptyState(
                        title = if (viewModel.showArchived) "Arsip kosong" else "Belum ada catatan",
                        message = if (viewModel.showArchived) {
                            "Catatan yang kamu arsipkan akan muncul di sini."
                        } else {
                            "Simpan ide, informasi, dan catatan pribadimu di sini."
                        },
                        actionLabel = if (!viewModel.showArchived) "Tulis catatan" else null,
                        onAction = if (!viewModel.showArchived) onAddNote else null,
                        icon = if (viewModel.showArchived) Icons.Outlined.Archive else Icons.Outlined.Description
                    )
                }
            } else {
                items(viewModel.filtered, key = { it.id }) { note ->
                    NoteCard(
                        note = note,
                        onClick = { onEditNote(note.id) },
                        onTogglePin = { viewModel.togglePin(note) },
                        onToggleFavorite = { viewModel.toggleFavorite(note) },
                        onToggleArchive = { viewModel.toggleArchive(note) },
                        onDelete = { pendingDelete = note }
                    )
                }
            }
            item { Spacer(Modifier.height(84.dp)) }
        }

        ExtendedFloatingActionButton(
            onClick = onAddNote,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Catatan") }
        )
    }

    if (pendingDelete != null) {
        ConfirmDeleteDialog(
            message = "Catatan \"${pendingDelete?.title}\" akan dihapus.",
            onConfirm = {
                pendingDelete?.let(viewModel::delete)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}
