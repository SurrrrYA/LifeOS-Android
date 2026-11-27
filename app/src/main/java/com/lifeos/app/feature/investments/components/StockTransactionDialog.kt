package com.lifeos.app.feature.investments.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lifeos.app.core.designsystem.component.DatePickerField
import com.lifeos.app.core.designsystem.component.LifeOSFilterChipRow
import com.lifeos.app.core.designsystem.component.LifeOSTextField
import com.lifeos.app.core.util.label
import com.lifeos.app.core.util.parseDecimal
import com.lifeos.app.core.util.today
import com.lifeos.app.core.util.toMillis
import com.lifeos.app.data.local.entity.StockTransactionType

@Composable
fun StockTransactionDialog(
    onDismiss: () -> Unit,
    onSave: (StockTransactionType, Long, Int, Double) -> Unit
) {
    var type by remember { mutableStateOf(StockTransactionType.BUY) }
    var date by remember { mutableStateOf(today().toMillis()) }
    var lotsText by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Transaksi") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                LifeOSFilterChipRow(
                    options = StockTransactionType.entries.map { it.label() },
                    selected = type.label(),
                    onSelect = { label ->
                        StockTransactionType.entries.firstOrNull { it.label() == label }?.let { type = it }
                    },
                    includeAll = false
                )
                Spacer(Modifier.height(12.dp))
                DatePickerField(
                    label = "Tanggal transaksi",
                    dateMillis = date,
                    onDateSelected = { date = it }
                )
                Spacer(Modifier.height(12.dp))
                Row {
                    LifeOSTextField(
                        value = lotsText,
                        onValueChange = {
                            lotsText = it.filter(Char::isDigit).take(8)
                            error = false
                        },
                        label = "Lot",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.weight(0.05f))
                    LifeOSTextField(
                        value = priceText,
                        onValueChange = {
                            priceText = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' }
                            error = false
                        },
                        label = "Harga / lembar",
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (error) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Lot dan harga harus lebih dari 0",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val lots = lotsText.toIntOrNull() ?: 0
                    val price = parseDecimal(priceText)
                    if (lots <= 0 || price <= 0.0) {
                        error = true
                    } else {
                        onSave(type, date, lots, price)
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
