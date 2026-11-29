package com.lifeos.app.feature.investments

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.DatePickerField
import com.lifeos.app.core.designsystem.component.DetailScaffold
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.designsystem.component.LifeOSTextField
import com.lifeos.app.core.designsystem.component.LoadingState
import com.lifeos.app.core.designsystem.component.SectionHeader

@Composable
fun HoldingEditorScreen(
    onBack: () -> Unit,
    viewModel: HoldingEditorViewModel = hiltViewModel()
) {
    DetailScaffold(
        title = if (viewModel.isEditing) "Edit Holding" else "Holding Baru",
        onBack = onBack,
        actions = {
            if (viewModel.isEditing) {
                IconButton(onClick = { viewModel.showDeleteDialog = true }) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Hapus holding")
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
                        Text("Simpan Holding")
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
                        value = viewModel.ticker,
                        onValueChange = {
                            viewModel.ticker = it.uppercase()
                            viewModel.tickerError = false
                        },
                        label = "Ticker",
                        placeholder = "BBCA, BBRI, TLKM",
                        isError = viewModel.tickerError,
                        supportingText = if (viewModel.tickerError) "Ticker wajib diisi" else null
                    )
                }
                item {
                    LifeOSTextField(
                        value = viewModel.companyName,
                        onValueChange = { viewModel.companyName = it },
                        label = "Nama perusahaan (opsional)",
                        placeholder = "Bank Central Asia"
                    )
                }
                if (!viewModel.isEditing) {
                    item {
                        LifeOSCard {
                            Text(
                                text = "Posisi awal",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "1 lot = 100 lembar. Kosongkan jika belum ada posisi.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                LifeOSTextField(
                                    value = viewModel.initialLotsText,
                                    onValueChange = {
                                        viewModel.initialLotsText = it.filter(Char::isDigit).take(8)
                                        viewModel.initialError = false
                                    },
                                    label = "Lot awal",
                                    keyboardType = KeyboardType.Number,
                                    modifier = Modifier.weight(1f)
                                )
                                LifeOSTextField(
                                    value = viewModel.initialPriceText,
                                    onValueChange = {
                                        viewModel.initialPriceText = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' }
                                        viewModel.initialError = false
                                    },
                                    label = "Harga / lembar",
                                    keyboardType = KeyboardType.Decimal,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            DatePickerField(
                                label = "Tanggal beli",
                                dateMillis = viewModel.initialDate,
                                onDateSelected = { viewModel.initialDate = it }
                            )
                            if (viewModel.initialError) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Isi lot dan harga beli dengan benar",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
                item {
                    SectionHeader(
                        title = "Target",
                        subtitle = "Opsional, untuk pantau jarak TP/CL"
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        LifeOSTextField(
                            value = viewModel.takeProfitText,
                            onValueChange = {
                                viewModel.takeProfitText = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' }
                            },
                            label = "Take Profit",
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                        LifeOSTextField(
                            value = viewModel.cutLossText,
                            onValueChange = {
                                viewModel.cutLossText = it.filter { ch -> ch.isDigit() || ch == ',' || ch == '.' }
                            },
                            label = "Cut Loss",
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                    }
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
                if (viewModel.formError != null) {
                    item {
                        Text(
                            text = viewModel.formError.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                item {
                    Text(
                        text = "Harga saham bersifat informatif dan tidak digunakan sebagai rekomendasi investasi.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (viewModel.showDeleteDialog) {
        ConfirmDeleteDialog(
            message = "Holding ini beserta transaksinya akan dihapus.",
            onConfirm = {
                viewModel.showDeleteDialog = false
                viewModel.delete(onBack)
            },
            onDismiss = { viewModel.showDeleteDialog = false }
        )
    }

    viewModel.pendingRevive?.let { archived ->
        AlertDialog(
            onDismissRequest = viewModel::cancelRevive,
            title = { Text("Aktifkan kembali ${archived.ticker}?") },
            text = {
                Text(
                    "Holding ini ada di arsip. Posisi akan dimulai dari 0 " +
                        "dan transaksi lama tetap diarsipkan."
                )
            },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmRevive(onBack) }) {
                    Text("Aktifkan")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelRevive) {
                    Text("Batal")
                }
            }
        )
    }
}
