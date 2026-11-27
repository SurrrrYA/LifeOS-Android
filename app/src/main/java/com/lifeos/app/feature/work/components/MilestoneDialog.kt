package com.lifeos.app.feature.work.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lifeos.app.core.designsystem.component.DatePickerField
import com.lifeos.app.core.designsystem.component.LifeOSTextField
import com.lifeos.app.data.local.entity.MilestoneEntity

@Composable
fun MilestoneDialog(
    milestone: MilestoneEntity?,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, dueDate: Long?) -> Unit
) {
    var title by remember(milestone?.id) { mutableStateOf(milestone?.title.orEmpty()) }
    var description by remember(milestone?.id) { mutableStateOf(milestone?.description.orEmpty()) }
    var dueDate by remember(milestone?.id) { mutableStateOf(milestone?.dueDate) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (milestone == null) "Tambah Milestone" else "Edit Milestone") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                LifeOSTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        showError = false
                    },
                    label = "Judul milestone",
                    isError = showError,
                    supportingText = if (showError) "Judul wajib diisi" else null
                )
                Spacer(Modifier.height(12.dp))
                LifeOSTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Deskripsi tahapan",
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4
                )
                Spacer(Modifier.height(12.dp))
                DatePickerField(
                    label = "Deadline",
                    dateMillis = dueDate,
                    onDateSelected = { dueDate = it }
                )
                if (dueDate != null) {
                    TextButton(onClick = { dueDate = null }) { Text("Hapus deadline") }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isBlank()) {
                        showError = true
                    } else {
                        onSave(title, description, dueDate)
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
