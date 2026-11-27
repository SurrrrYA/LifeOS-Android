package com.lifeos.app.feature.career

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
import com.lifeos.app.data.local.entity.ApplicationStatus

@Composable
fun CareerEditorScreen(
    onBack: () -> Unit,
    viewModel: CareerEditorViewModel = hiltViewModel()
) {
    DetailScaffold(
        title = if (viewModel.isEditing) "Edit Lamaran" else "Lamaran Baru",
        onBack = onBack,
        actions = {
            if (viewModel.isEditing) {
                IconButton(onClick = { viewModel.showDeleteDialog = true }) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Hapus lamaran")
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
                        Text("Simpan Lamaran")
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
                        value = viewModel.company,
                        onValueChange = {
                            viewModel.company = it
                            viewModel.companyError = false
                        },
                        label = "Nama perusahaan",
                        isError = viewModel.companyError,
                        supportingText = if (viewModel.companyError) "Perusahaan wajib diisi" else null
                    )
                }
                item {
                    LifeOSTextField(
                        value = viewModel.position,
                        onValueChange = {
                            viewModel.position = it
                            viewModel.positionError = false
                        },
                        label = "Posisi",
                        isError = viewModel.positionError,
                        supportingText = if (viewModel.positionError) "Posisi wajib diisi" else null
                    )
                }
                item {
                    LifeOSTextField(
                        value = viewModel.source,
                        onValueChange = { viewModel.source = it },
                        label = "Sumber lowongan",
                        placeholder = "LinkedIn, Glints, referral, ..."
                    )
                }
                item {
                    DatePickerField(
                        label = "Tanggal melamar",
                        dateMillis = viewModel.appliedDate,
                        onDateSelected = { viewModel.appliedDate = it }
                    )
                }
                item {
                    LifeOSDropdown(
                        label = "Status",
                        options = ApplicationStatus.entries,
                        selected = viewModel.status,
                        optionLabel = { it.label() },
                        onSelect = { viewModel.status = it }
                    )
                }
                item {
                    LifeOSTextField(
                        value = viewModel.jobUrl,
                        onValueChange = { viewModel.jobUrl = it },
                        label = "Link lowongan",
                        keyboardType = KeyboardType.Uri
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
            message = "Lamaran ini akan dihapus.",
            onConfirm = {
                viewModel.showDeleteDialog = false
                viewModel.delete(onBack)
            },
            onDismiss = { viewModel.showDeleteDialog = false }
        )
    }
}
