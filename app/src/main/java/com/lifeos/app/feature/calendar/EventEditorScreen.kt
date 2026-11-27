package com.lifeos.app.feature.calendar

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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.DatePickerField
import com.lifeos.app.core.designsystem.component.DetailScaffold
import com.lifeos.app.core.designsystem.component.LifeOSDropdown
import com.lifeos.app.core.designsystem.component.LifeOSTextField
import com.lifeos.app.core.designsystem.component.LoadingState
import com.lifeos.app.core.designsystem.component.TimePickerField
import com.lifeos.app.core.util.combineDateTime
import com.lifeos.app.core.util.label
import com.lifeos.app.data.local.entity.EventCategory

@Composable
fun EventEditorScreen(
    onBack: () -> Unit,
    viewModel: EventEditorViewModel = hiltViewModel()
) {
    DetailScaffold(
        title = if (viewModel.isEditing) "Edit Agenda" else "Agenda Baru",
        onBack = onBack,
        actions = {
            if (viewModel.isEditing) {
                IconButton(onClick = { viewModel.showDeleteDialog = true }) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Hapus agenda")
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
                        Text("Simpan Agenda")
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
                        value = viewModel.title,
                        onValueChange = {
                            viewModel.title = it
                            viewModel.titleError = false
                        },
                        label = "Judul agenda",
                        isError = viewModel.titleError,
                        supportingText = if (viewModel.titleError) "Judul wajib diisi" else null
                    )
                }
                item {
                    LifeOSDropdown(
                        label = "Kategori",
                        options = EventCategory.entries,
                        selected = viewModel.category,
                        optionLabel = { it.label() },
                        onSelect = { viewModel.category = it }
                    )
                }
                item {
                    DatePickerField(
                        label = "Tanggal mulai",
                        dateMillis = viewModel.startDate,
                        onDateSelected = {
                            viewModel.startDate = it
                            viewModel.timeError = false
                        }
                    )
                }
                item {
                    TimePickerField(
                        label = "Waktu mulai",
                        timeMillis = combineDateTime(viewModel.startDate, viewModel.startHour, viewModel.startMinute),
                        onTimeSelected = { hour, minute ->
                            viewModel.startHour = hour
                            viewModel.startMinute = minute
                            viewModel.timeError = false
                        }
                    )
                }
                item {
                    DatePickerField(
                        label = "Tanggal selesai",
                        dateMillis = viewModel.endDate,
                        onDateSelected = {
                            viewModel.endDate = it
                            viewModel.timeError = false
                        }
                    )
                }
                item {
                    TimePickerField(
                        label = "Waktu selesai",
                        timeMillis = combineDateTime(viewModel.endDate, viewModel.endHour, viewModel.endMinute),
                        onTimeSelected = { hour, minute ->
                            viewModel.endHour = hour
                            viewModel.endMinute = minute
                            viewModel.timeError = false
                        }
                    )
                    if (viewModel.timeError) {
                        Text(
                            text = "Waktu selesai tidak boleh sebelum waktu mulai",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                        )
                    }
                }
                item {
                    LifeOSTextField(
                        value = viewModel.location,
                        onValueChange = { viewModel.location = it },
                        label = "Lokasi atau link",
                        placeholder = "Ruang rapat, Google Meet, ..."
                    )
                }
                item {
                    LifeOSTextField(
                        value = viewModel.notes,
                        onValueChange = { viewModel.notes = it },
                        label = "Catatan",
                        singleLine = false,
                        minLines = 3,
                        maxLines = 6
                    )
                }
            }
        }
    }

    if (viewModel.showDeleteDialog) {
        ConfirmDeleteDialog(
            message = "Agenda ini akan dihapus.",
            onConfirm = {
                viewModel.showDeleteDialog = false
                viewModel.delete(onBack)
            },
            onDismiss = { viewModel.showDeleteDialog = false }
        )
    }
}
