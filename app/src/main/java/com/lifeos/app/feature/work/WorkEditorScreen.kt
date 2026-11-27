package com.lifeos.app.feature.work

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.DatePickerField
import com.lifeos.app.core.designsystem.component.DetailScaffold
import com.lifeos.app.core.designsystem.component.LifeOSDropdown
import com.lifeos.app.core.designsystem.component.LifeOSTextField
import com.lifeos.app.core.designsystem.component.LoadingState
import com.lifeos.app.core.util.label
import com.lifeos.app.data.local.entity.WorkStatus
import com.lifeos.app.data.local.entity.WorkType

@Composable
fun WorkEditorScreen(
    onBack: () -> Unit,
    viewModel: WorkEditorViewModel = hiltViewModel()
) {
    DetailScaffold(
        title = if (viewModel.isEditing) "Edit Program" else "Program Baru",
        onBack = onBack,
        actions = {
            if (viewModel.isEditing) {
                IconButton(onClick = { viewModel.showDeleteDialog = true }) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Hapus program")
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
                            .padding(vertical = 0.dp)
                    ) {
                        Text("Simpan Program")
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
                        label = "Nama program",
                        placeholder = "Magang Backend, Freelance Web, ...",
                        isError = viewModel.nameError,
                        supportingText = if (viewModel.nameError) "Nama program wajib diisi" else null
                    )
                }
                item {
                    LifeOSTextField(
                        value = viewModel.organization,
                        onValueChange = { viewModel.organization = it },
                        label = "Organisasi / perusahaan"
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LifeOSDropdown(
                            label = "Jenis",
                            options = WorkType.entries,
                            selected = viewModel.type,
                            optionLabel = { it.label() },
                            onSelect = { viewModel.type = it },
                            modifier = Modifier.weight(1f)
                        )
                        LifeOSDropdown(
                            label = "Status",
                            options = WorkStatus.entries,
                            selected = viewModel.status,
                            optionLabel = { it.label() },
                            onSelect = { viewModel.status = it },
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
                        label = "Tanggal selesai",
                        dateMillis = viewModel.endDate,
                        onDateSelected = {
                            viewModel.endDate = it
                            viewModel.dateError = false
                        }
                    )
                    if (viewModel.dateError) {
                        Text(
                            text = "Tanggal selesai tidak boleh sebelum tanggal mulai",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                        )
                    }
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
                    LifeOSTextField(
                        value = viewModel.targetOutcome,
                        onValueChange = { viewModel.targetOutcome = it },
                        label = "Target hasil",
                        singleLine = false,
                        minLines = 2,
                        maxLines = 4
                    )
                }
                item {
                    LifeOSTextField(
                        value = viewModel.notes,
                        onValueChange = { viewModel.notes = it },
                        label = "Catatan",
                        singleLine = false,
                        minLines = 3,
                        maxLines = 8
                    )
                }
            }
        }
    }

    if (viewModel.showDeleteDialog) {
        ConfirmDeleteDialog(
            message = "Program ini akan dihapus.",
            onConfirm = {
                viewModel.showDeleteDialog = false
                viewModel.delete(onBack)
            },
            onDismiss = { viewModel.showDeleteDialog = false }
        )
    }
}
