package com.lifeos.app.feature.projects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.Composable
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
import com.lifeos.app.core.util.label
import com.lifeos.app.data.local.entity.Priority
import com.lifeos.app.data.local.entity.ProjectStatus

@Composable
fun ProjectEditorScreen(
    onBack: () -> Unit,
    viewModel: ProjectEditorViewModel = hiltViewModel()
) {
    DetailScaffold(
        title = if (viewModel.isEditing) "Edit Proyek" else "Proyek Baru",
        onBack = onBack,
        actions = {
            if (viewModel.isEditing) {
                IconButton(onClick = { viewModel.showDeleteDialog = true }) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Hapus proyek")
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
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Proyek")
                    }
                }
            }
        }
    ) { padding ->
        if (viewModel.isLoading) {
            LoadingState(Modifier.padding(padding))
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
                        value = viewModel.name,
                        onValueChange = {
                            viewModel.name = it
                            viewModel.nameError = false
                        },
                        label = "Nama proyek",
                        placeholder = "LifeOS, Portofolio Web, ...",
                        isError = viewModel.nameError,
                        supportingText = if (viewModel.nameError) "Nama proyek wajib diisi" else null
                    )
                }
                item {
                    LifeOSTextField(
                        value = viewModel.description,
                        onValueChange = { viewModel.description = it },
                        label = "Deskripsi",
                        singleLine = false,
                        minLines = 3,
                        maxLines = 6
                    )
                }
                item {
                    CategoryPicker(
                        label = "Kategori",
                        value = viewModel.category,
                        options = (CategoryPresets.projects + viewModel.existingCategories).distinct(),
                        onValueChange = { viewModel.category = it }
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LifeOSDropdown(
                            label = "Status",
                            options = ProjectStatus.entries,
                            selected = viewModel.status,
                            optionLabel = { it.label() },
                            onSelect = { viewModel.status = it },
                            modifier = Modifier.weight(1f)
                        )
                        LifeOSDropdown(
                            label = "Prioritas",
                            options = Priority.entries,
                            selected = viewModel.priority,
                            optionLabel = { it.label() },
                            onSelect = { viewModel.priority = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    DatePickerField(
                        label = "Tanggal mulai",
                        dateMillis = viewModel.startDate,
                        onDateSelected = {
                            viewModel.startDate = it
                            viewModel.dateError = false
                        }
                    )
                }
                item {
                    DatePickerField(
                        label = "Target selesai",
                        dateMillis = viewModel.targetDate,
                        onDateSelected = {
                            viewModel.targetDate = it
                            viewModel.dateError = false
                        }
                    )
                    if (viewModel.dateError) {
                        Text(
                            text = "Target selesai tidak boleh sebelum tanggal mulai",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                        )
                    }
                }
                item {
                    LifeOSTextField(
                        value = viewModel.githubUrl,
                        onValueChange = { viewModel.githubUrl = it },
                        label = "GitHub URL",
                        placeholder = "github.com/username/project",
                        keyboardType = KeyboardType.Uri
                    )
                }
                item {
                    LifeOSTextField(
                        value = viewModel.demoUrl,
                        onValueChange = { viewModel.demoUrl = it },
                        label = "Demo URL",
                        placeholder = "project.example.com",
                        keyboardType = KeyboardType.Uri
                    )
                }
            }
        }
    }

    if (viewModel.showDeleteDialog) {
        ConfirmDeleteDialog(
            message = "Proyek ini akan dihapus.",
            onConfirm = {
                viewModel.showDeleteDialog = false
                viewModel.delete(onBack)
            },
            onDismiss = { viewModel.showDeleteDialog = false }
        )
    }
}
