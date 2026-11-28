package com.lifeos.app.feature.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.lifeos.app.core.designsystem.component.LifeOSFilterChipRow
import com.lifeos.app.core.designsystem.component.LifeOSTextField
import com.lifeos.app.core.designsystem.component.LoadingState
import com.lifeos.app.core.util.CategoryPresets
import com.lifeos.app.core.util.formatRupiah
import com.lifeos.app.core.util.label
import com.lifeos.app.core.util.parseAmount
import com.lifeos.app.data.local.entity.TransactionType

@Composable
fun TransactionEditorScreen(
    onBack: () -> Unit,
    viewModel: TransactionEditorViewModel = hiltViewModel()
) {
    DetailScaffold(
        title = if (viewModel.isEditing) "Edit Transaksi" else "Transaksi Baru",
        onBack = onBack,
        actions = {
            if (viewModel.isEditing) {
                IconButton(onClick = { viewModel.showDeleteDialog = true }) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Hapus transaksi")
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
                        Text("Simpan Transaksi")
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
                    LifeOSFilterChipRow(
                        options = TransactionType.entries.map { it.label() },
                        selected = viewModel.type.label(),
                        onSelect = { label ->
                            TransactionType.entries.firstOrNull { it.label() == label }?.let { viewModel.type = it }
                        },
                        includeAll = false
                    )
                }
                item {
                    LifeOSTextField(
                        value = viewModel.amountText,
                        onValueChange = {
                            viewModel.amountText = it.filter(Char::isDigit)
                            viewModel.amountError = false
                        },
                        label = "Nominal (Rp)",
                        placeholder = "0",
                        keyboardType = KeyboardType.Number,
                        isError = viewModel.amountError,
                        supportingText = if (viewModel.amountError) "Nominal harus lebih dari 0"
                        else viewModel.amountText.takeIf { it.isNotBlank() }?.let { "Rp ${formatRupiah(parseAmount(it)).removePrefix("Rp ")}" }
                    )
                }
                item {
                    val isExpense = viewModel.type == TransactionType.EXPENSE
                    val presetCategories = if (isExpense) {
                        CategoryPresets.expense
                    } else {
                        CategoryPresets.income
                    }
                    val usedCategories = if (isExpense) {
                        viewModel.existingExpenseCategories
                    } else {
                        viewModel.existingIncomeCategories
                    }
                    CategoryPicker(
                        label = "Kategori",
                        value = viewModel.category,
                        options = (presetCategories + usedCategories).distinct(),
                        onValueChange = { viewModel.category = it }
                    )
                }
                item {
                    LifeOSTextField(
                        value = viewModel.description,
                        onValueChange = { viewModel.description = it },
                        label = "Deskripsi",
                        singleLine = false,
                        minLines = 2,
                        maxLines = 4
                    )
                }
                item {
                    DatePickerField(
                        label = "Tanggal transaksi",
                        dateMillis = viewModel.date,
                        onDateSelected = { viewModel.date = it }
                    )
                }
                item {
                    Column {
                        Text(
                            text = "Transaksi tersimpan lokal dan tidak dapat diubah dari perangkat lain.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (viewModel.showDeleteDialog) {
        ConfirmDeleteDialog(
            message = "Transaksi ini akan dihapus.",
            onConfirm = {
                viewModel.showDeleteDialog = false
                viewModel.delete(onBack)
            },
            onDismiss = { viewModel.showDeleteDialog = false }
        )
    }
}
