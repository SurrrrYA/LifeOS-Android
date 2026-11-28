package com.lifeos.app.feature.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.app.core.designsystem.component.CategoryPicker
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.DatePickerField
import com.lifeos.app.core.designsystem.component.DetailScaffold
import com.lifeos.app.core.designsystem.component.LifeOSDropdown
import com.lifeos.app.core.designsystem.component.LifeOSTextField
import com.lifeos.app.core.designsystem.component.LoadingState
import com.lifeos.app.core.util.CategoryPresets
import com.lifeos.app.core.util.formatDate
import com.lifeos.app.core.util.label
import com.lifeos.app.data.local.entity.Priority
import com.lifeos.app.data.local.entity.TaskStatus

@Composable
fun TaskEditorScreen(
    onBack: () -> Unit,
    viewModel: TaskEditorViewModel = hiltViewModel()
) {
    DetailScaffold(
        title = if (viewModel.isEditing) "Edit Tugas" else "Tugas Baru",
        onBack = onBack,
        actions = {
            if (viewModel.isEditing) {
                IconButton(onClick = { viewModel.showDeleteDialog = true }) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Hapus tugas")
                }
            }
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = { viewModel.save(onBack) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Simpan Tugas")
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
                        onValueChange = {
                            viewModel.title = it
                            viewModel.titleError = false
                        },
                        label = "Judul tugas",
                        placeholder = "Apa yang ingin diselesaikan?",
                        isError = viewModel.titleError,
                        supportingText = if (viewModel.titleError) "Judul wajib diisi" else null
                    )
                }
                item {
                    LifeOSTextField(
                        value = viewModel.description,
                        onValueChange = { viewModel.description = it },
                        label = "Deskripsi (opsional)",
                        singleLine = false,
                        minLines = 3,
                        maxLines = 6
                    )
                }
                item {
                    CategoryPicker(
                        label = "Kategori",
                        value = viewModel.category,
                        options = (CategoryPresets.tasks + viewModel.existingCategories).distinct(),
                        onValueChange = { viewModel.category = it }
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LifeOSDropdown(
                            label = "Prioritas",
                            options = Priority.entries,
                            selected = viewModel.priority,
                            optionLabel = { it.label() },
                            onSelect = { viewModel.priority = it },
                            modifier = Modifier.weight(1f)
                        )
                        LifeOSDropdown(
                            label = "Status",
                            options = TaskStatus.entries,
                            selected = viewModel.status,
                            optionLabel = { it.label() },
                            onSelect = { viewModel.status = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    DatePickerField(
                        label = "Deadline",
                        dateMillis = viewModel.dueDate,
                        onDateSelected = { viewModel.dueDate = it }
                    )
                    if (viewModel.dueDate != null) {
                        TextButton(onClick = { viewModel.dueDate = null }) {
                            Text("Hapus deadline")
                        }
                    }
                }
                item {
                    LifeOSDropdown(
                        label = "Tautkan ke pekerjaan",
                        options = listOf("") + viewModel.workItems.map { it.id },
                        selected = viewModel.workItemId,
                        optionLabel = { id ->
                            viewModel.workItems.firstOrNull { it.id == id }?.name ?: "Tidak ditautkan"
                        },
                        onSelect = { viewModel.workItemId = it }
                    )
                }
                item {
                    LifeOSDropdown(
                        label = "Tautkan ke proyek",
                        options = listOf("") + viewModel.projects.map { it.id },
                        selected = viewModel.projectId,
                        optionLabel = { id ->
                            viewModel.projects.firstOrNull { it.id == id }?.name ?: "Tidak ditautkan"
                        },
                        onSelect = { viewModel.projectId = it }
                    )
                }
                if (viewModel.createdAt != null) {
                    item {
                        Column {
                            Text(
                                text = "Dibuat ${formatDate(viewModel.createdAt)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Perubahan disimpan otomatis ke perangkat.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (viewModel.showDeleteDialog) {
        ConfirmDeleteDialog(
            message = "Tugas ini akan dihapus dari daftar.",
            onConfirm = {
                viewModel.showDeleteDialog = false
                viewModel.delete(onBack)
            },
            onDismiss = { viewModel.showDeleteDialog = false }
        )
    }
}
