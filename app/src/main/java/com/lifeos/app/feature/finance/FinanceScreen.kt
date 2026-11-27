package com.lifeos.app.feature.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.app.core.designsystem.component.BarPoint
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.EmptyState
import com.lifeos.app.core.designsystem.component.GradientCard
import com.lifeos.app.core.designsystem.component.GroupedBarChart
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.designsystem.component.LifeOSFilterChipRow
import com.lifeos.app.core.designsystem.component.LifeOSSearchField
import com.lifeos.app.core.designsystem.component.ScreenTitle
import com.lifeos.app.core.designsystem.component.SectionHeader
import com.lifeos.app.core.util.formatCompactRupiah
import com.lifeos.app.core.util.formatRupiah
import com.lifeos.app.core.util.label
import com.lifeos.app.data.local.entity.TransactionEntity
import com.lifeos.app.data.local.entity.TransactionType
import com.lifeos.app.feature.finance.components.TransactionItem

@Composable
fun FinanceScreen(
    onAddTransaction: () -> Unit,
    onEditTransaction: (String) -> Unit,
    viewModel: FinanceViewModel = hiltViewModel()
) {
    var pendingDelete by remember { mutableStateOf<TransactionEntity?>(null) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScreenTitle(
                    title = "Keuangan",
                    subtitle = "Catat pemasukan dan pengeluaran pribadi"
                )
            }
            item {
                GradientCard {
                    Text(
                        text = "Saldo bersih",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatRupiah(viewModel.totals.balance),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Column {
                            Text(
                                text = "Pemasukan",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatCompactRupiah(viewModel.totals.income),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column {
                            Text(
                                text = "Pengeluaran",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatCompactRupiah(viewModel.totals.expense),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
            item {
                LifeOSCard {
                    Text(
                        text = "7 hari terakhir",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.height(8.dp))
                    GroupedBarChart(
                        points = viewModel.lastSevenDays.map { day ->
                            BarPoint(
                                label = day.date.dayOfMonth.toString(),
                                first = day.income.toFloat(),
                                second = day.expense.toFloat()
                            )
                        },
                        height = 120.dp
                    )
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LifeOSSearchField(
                        value = viewModel.query,
                        onValueChange = { viewModel.query = it },
                        placeholder = "Cari deskripsi atau kategori...",
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(onClick = { viewModel.showFilters = !viewModel.showFilters }) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Filter",
                            tint = if (viewModel.showFilters) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item {
                LifeOSFilterChipRow(
                    options = FinancePeriod.entries.map { it.label },
                    selected = viewModel.period.label,
                    onSelect = { label ->
                        FinancePeriod.entries.firstOrNull { it.label == label }?.let { viewModel.period = it }
                    },
                    includeAll = false
                )
            }
            if (viewModel.showFilters) {
                item {
                    LifeOSFilterChipRow(
                        options = TransactionType.entries.map { it.label() },
                        selected = viewModel.typeFilter?.label(),
                        onSelect = { label ->
                            viewModel.typeFilter = TransactionType.entries.firstOrNull { it.label() == label }
                        },
                        allLabel = "Semua tipe"
                    )
                }
                if (viewModel.categories.isNotEmpty()) {
                    item {
                        LifeOSFilterChipRow(
                            options = viewModel.categories,
                            selected = viewModel.categoryFilter,
                            onSelect = { viewModel.categoryFilter = it },
                            allLabel = "Semua kategori"
                        )
                    }
                }
            }
            item {
                SectionHeader(
                    title = "Transaksi",
                    subtitle = "${viewModel.filtered.size} transaksi • ${viewModel.period.label}"
                )
            }
            if (viewModel.filtered.isEmpty()) {
                item {
                    EmptyState(
                        title = "Belum ada transaksi",
                        message = "Mulai catat pemasukan dan pengeluaran agar arus keuangan terlihat.",
                        actionLabel = "Tambah transaksi",
                        onAction = onAddTransaction
                    )
                }
            } else {
                items(viewModel.filtered, key = { it.id }) { transaction ->
                    TransactionItem(
                        transaction = transaction,
                        onClick = { onEditTransaction(transaction.id) },
                        onDelete = { pendingDelete = transaction }
                    )
                }
            }
            item { Spacer(Modifier.height(84.dp)) }
        }

        ExtendedFloatingActionButton(
            onClick = onAddTransaction,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Transaksi") }
        )
    }

    if (pendingDelete != null) {
        val label = pendingDelete?.let { it.description.ifBlank { it.category } }.orEmpty()
        ConfirmDeleteDialog(
            message = "Transaksi \"$label\" akan dihapus.",
            onConfirm = {
                pendingDelete?.let(viewModel::delete)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}
