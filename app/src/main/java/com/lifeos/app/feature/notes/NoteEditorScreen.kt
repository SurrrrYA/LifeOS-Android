package com.lifeos.app.feature.notes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.lifeos.app.core.designsystem.component.CategoryPicker
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.DetailScaffold
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.designsystem.component.LifeOSSwitchRow
import com.lifeos.app.core.designsystem.component.LifeOSTextField
import com.lifeos.app.core.designsystem.component.LoadingState
import com.lifeos.app.core.util.CategoryPresets
import com.lifeos.app.core.util.formatDateTime

@Composable
fun NoteEditorScreen(
    onBack: () -> Unit,
    viewModel: NoteEditorViewModel = hiltViewModel()
) {
    var menuExpanded by remember { mutableStateOf(false) }

    DetailScaffold(
        title = if (viewModel.isEditing) "Edit Catatan" else "Catatan Baru",
        onBack = { viewModel.saveAndClose(onBack) },
        actions = {
            IconButton(onClick = { viewModel.updatePinned(!viewModel.isPinned) }) {
                Icon(
                    imageVector = Icons.Outlined.PushPin,
                    contentDescription = if (viewModel.isPinned) "Lepas sematan" else "Sematkan",
                    tint = if (viewModel.isPinned) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { viewModel.updateFavorite(!viewModel.isFavorite) }) {
                Icon(
                    imageVector = if (viewModel.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Favorit",
                    tint = if (viewModel.isFavorite) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Outlined.MoreVert, contentDescription = "Menu lainnya")
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text(if (viewModel.isArchived) "Keluarkan dari arsip" else "Arsipkan") },
                        leadingIcon = { Icon(Icons.Outlined.Archive, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            viewModel.updateArchived(!viewModel.isArchived)
                        }
                    )
                    if (viewModel.persistedId != null) {
                        DropdownMenuItem(
                            text = { Text("Hapus") },
                            leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                viewModel.showDeleteDialog = true
                            }
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val status = when (viewModel.saveState) {
                        NoteSaveState.SAVING -> "Menyimpan..."
                        NoteSaveState.SAVED -> "Tersimpan otomatis"
                        NoteSaveState.IDLE -> "Perubahan tersimpan otomatis"
                    }
                    Text(
                        text = status,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (viewModel.saveState == NoteSaveState.SAVED)
                            MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = { viewModel.saveAndClose(onBack) }) {
                        Text("Selesai")
                    }
                }
            }
        }
    ) { padding ->
        if (viewModel.isLoading) {
            LoadingState(modifier = Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    LifeOSTextField(
                        value = viewModel.title,
                        onValueChange = viewModel::updateTitle,
                        label = "Judul catatan",
                        placeholder = "Judul..."
                    )
                }
                item {
                    LifeOSTextField(
                        value = viewModel.content,
                        onValueChange = viewModel::updateContent,
                        label = "Isi catatan",
                        placeholder = "Tulis apa saja...",
                        singleLine = false,
                        minLines = 10,
                        maxLines = 30
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CategoryPicker(
                            label = "Kategori",
                            value = viewModel.category,
                            options = (CategoryPresets.notes + viewModel.existingCategories).distinct(),
                            onValueChange = viewModel::updateCategory,
                            modifier = Modifier.weight(1f)
                        )
                        LifeOSTextField(
                            value = viewModel.tagsText,
                            onValueChange = viewModel::updateTags,
                            label = "Tags",
                            placeholder = "belajar, ide",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    LifeOSCard {
                        Text(
                            text = "Atur catatan",
                            style = MaterialTheme.typography.titleSmall
                        )
                        LifeOSSwitchRow(
                            title = "Sematkan di atas",
                            checked = viewModel.isPinned,
                            onCheckedChange = viewModel::updatePinned
                        )
                        LifeOSSwitchRow(
                            title = "Favorit",
                            checked = viewModel.isFavorite,
                            onCheckedChange = viewModel::updateFavorite
                        )
                        LifeOSSwitchRow(
                            title = "Arsipkan",
                            checked = viewModel.isArchived,
                            onCheckedChange = viewModel::updateArchived
                        )
                    }
                }
                if (viewModel.lastSavedAt != null) {
                    item {
                        Text(
                            text = "Terakhir disimpan ${formatDateTime(viewModel.lastSavedAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (viewModel.showDeleteDialog) {
        ConfirmDeleteDialog(
            message = "Catatan ini akan dihapus.",
            onConfirm = {
                viewModel.showDeleteDialog = false
                viewModel.delete(onBack)
            },
            onDismiss = { viewModel.showDeleteDialog = false }
        )
    }
}
