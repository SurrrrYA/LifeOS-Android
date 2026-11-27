package com.lifeos.app.feature.birthdays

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
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.DatePickerField
import com.lifeos.app.core.designsystem.component.DetailScaffold
import com.lifeos.app.core.designsystem.component.LifeOSDropdown
import com.lifeos.app.core.designsystem.component.LifeOSTextField
import com.lifeos.app.core.designsystem.component.LoadingState
import com.lifeos.app.core.util.label
import com.lifeos.app.data.local.entity.ImportantDateCategory

@Composable
fun BirthdayEditorScreen(
    onBack: () -> Unit,
    viewModel: BirthdayEditorViewModel = hiltViewModel()
) {
    DetailScaffold(
        title = if (viewModel.isEditing) "Edit Tanggal" else "Tanggal Baru",
        onBack = onBack,
        actions = {
            if (viewModel.isEditing) {
                IconButton(onClick = { viewModel.showDeleteDialog = true }) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Hapus tanggal")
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
                        Text("Simpan Tanggal")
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
                        label = "Nama",
                        isError = viewModel.nameError,
                        supportingText = if (viewModel.nameError) "Nama wajib diisi" else null
                    )
                }
                item {
                    LifeOSDropdown(
                        label = "Kategori / hubungan",
                        options = ImportantDateCategory.entries,
                        selected = viewModel.category,
                        optionLabel = { it.label() },
                        onSelect = { viewModel.category = it }
                    )
                }
                item {
                    DatePickerField(
                        label = "Tanggal",
                        dateMillis = viewModel.date,
                        onDateSelected = { viewModel.date = it }
                    )
                }
                item {
                    LifeOSTextField(
                        value = viewModel.birthYearText,
                        onValueChange = {
                            viewModel.birthYearText = it.filter(Char::isDigit).take(4)
                            viewModel.yearError = false
                        },
                        label = "Tahun lahir (opsional)",
                        keyboardType = KeyboardType.Number,
                        isError = viewModel.yearError,
                        supportingText = if (viewModel.yearError) "Masukkan tahun yang valid" else null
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
            message = "Tanggal penting ini akan dihapus.",
            onConfirm = {
                viewModel.showDeleteDialog = false
                viewModel.delete(onBack)
            },
            onDismiss = { viewModel.showDeleteDialog = false }
        )
    }
}
