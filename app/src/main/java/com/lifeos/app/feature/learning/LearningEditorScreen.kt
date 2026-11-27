package com.lifeos.app.feature.learning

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
import com.lifeos.app.core.designsystem.component.DetailScaffold
import com.lifeos.app.core.designsystem.component.LifeOSTextField
import com.lifeos.app.core.designsystem.component.LoadingState

@Composable
fun LearningEditorScreen(
    onBack: () -> Unit,
    viewModel: LearningEditorViewModel = hiltViewModel()
) {
    DetailScaffold(
        title = if (viewModel.isEditing) "Edit Track" else "Track Baru",
        onBack = onBack,
        actions = {
            if (viewModel.isEditing) {
                IconButton(onClick = { viewModel.showDeleteDialog = true }) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Hapus track")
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
                        Text("Simpan Track")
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
                        label = "Judul track",
                        isError = viewModel.titleError,
                        supportingText = if (viewModel.titleError) "Judul wajib diisi" else null
                    )
                }
                item {
                    LifeOSTextField(
                        value = viewModel.topic,
                        onValueChange = { viewModel.topic = it },
                        label = "Topik",
                        placeholder = "Kotlin, Android, Machine Learning, ..."
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LifeOSTextField(
                            value = viewModel.totalModulesText,
                            onValueChange = {
                                viewModel.totalModulesText = it.filter(Char::isDigit).take(3)
                                viewModel.moduleError = false
                            },
                            label = "Total modul",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                        LifeOSTextField(
                            value = viewModel.completedModulesText,
                            onValueChange = {
                                viewModel.completedModulesText = it.filter(Char::isDigit).take(3)
                                viewModel.moduleError = false
                            },
                            label = "Modul selesai",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (viewModel.moduleError) {
                        Text(
                            text = "Modul selesai tidak boleh melebihi total modul",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                        )
                    }
                }
                item {
                    LifeOSTextField(
                        value = viewModel.notes,
                        onValueChange = { viewModel.notes = it },
                        label = "Catatan",
                        singleLine = false,
                        minLines = 4,
                        maxLines = 8
                    )
                }
            }
        }
    }

    if (viewModel.showDeleteDialog) {
        ConfirmDeleteDialog(
            message = "Learning track ini akan dihapus.",
            onConfirm = {
                viewModel.showDeleteDialog = false
                viewModel.delete(onBack)
            },
            onDismiss = { viewModel.showDeleteDialog = false }
        )
    }
}
