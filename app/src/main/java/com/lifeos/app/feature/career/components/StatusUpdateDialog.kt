package com.lifeos.app.feature.career.components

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
import com.lifeos.app.core.designsystem.component.LifeOSDropdown
import com.lifeos.app.core.designsystem.component.LifeOSTextField
import com.lifeos.app.core.util.label
import com.lifeos.app.core.util.today
import com.lifeos.app.core.util.toMillis
import com.lifeos.app.data.local.entity.ApplicationStatus

@Composable
fun StatusUpdateDialog(
    currentStatus: ApplicationStatus,
    onDismiss: () -> Unit,
    onSave: (ApplicationStatus, String, Long) -> Unit
) {
    var status by remember { mutableStateOf(currentStatus) }
    var note by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(today().toMillis()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Perbarui Status") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                LifeOSDropdown(
                    label = "Status baru",
                    options = ApplicationStatus.entries,
                    selected = status,
                    optionLabel = { it.label() },
                    onSelect = { status = it }
                )
                Spacer(Modifier.height(12.dp))
                DatePickerField(
                    label = "Tanggal perubahan",
                    dateMillis = date,
                    onDateSelected = { date = it }
                )
                Spacer(Modifier.height(12.dp))
                LifeOSTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = "Catatan (opsional)",
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(status, note.trim(), date) }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
