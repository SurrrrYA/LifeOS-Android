package com.lifeos.app.feature.investments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifeos.app.core.designsystem.component.ConfirmDeleteDialog
import com.lifeos.app.core.designsystem.component.DetailScaffold
import com.lifeos.app.core.designsystem.component.EmptyState
import com.lifeos.app.core.designsystem.component.GradientCard
import com.lifeos.app.core.designsystem.component.LifeOSBadge
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.designsystem.component.LoadingState
import com.lifeos.app.core.designsystem.component.SectionHeader
import com.lifeos.app.core.util.formatDecimal
import com.lifeos.app.core.util.formatRupiah
import com.lifeos.app.data.local.entity.StockTransactionEntity
import com.lifeos.app.domain.usecase.investment.InvestmentCalculator
import com.lifeos.app.feature.investments.components.StockTransactionDialog
import com.lifeos.app.feature.investments.components.StockTransactionItem
import kotlin.math.roundToLong

@Composable
fun HoldingDetailScreen(
    onBack: () -> Unit,
    onEditHolding: (String) -> Unit,
    viewModel: HoldingDetailViewModel = hiltViewModel()
) {
    var showTransactionDialog by remember { mutableStateOf(false) }
    var pendingDeleteTransaction by remember { mutableStateOf<StockTransactionEntity?>(null) }
    LaunchedEffect(Unit) { viewModel.refreshPrice() }

    val holding = viewModel.holding
    DetailScaffold(
        title = holding?.ticker ?: "Detail Saham",
        onBack = onBack,
        actions = {
            IconButton(onClick = viewModel::refreshPrice) {
                if (viewModel.isRefreshing) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Outlined.Refresh, contentDescription = "Perbarui harga")
                }
            }
            IconButton(onClick = { onEditHolding(viewModel.holdingId) }) {
                Icon(Icons.Outlined.Edit, contentDescription = "Edit holding")
            }
            IconButton(onClick = { viewModel.showDeleteDialog = true }) {
                Icon(Icons.Outlined.Delete, contentDescription = "Hapus holding")
            }
        }
    ) { padding ->
        if (viewModel.isLoading) {
            LoadingState(Modifier.padding(padding))
        } else if (holding == null) {
            EmptyState(
                title = "Holding tidak ditemukan",
                message = "Data mungkin sudah dihapus.",
                modifier = Modifier.padding(padding)
            )
        } else {
            val position = viewModel.position
            val currentPrice = viewModel.quote?.price
            val marketValue = (currentPrice ?: position.averagePrice) * position.shares
            val unrealized = if (currentPrice != null) {
                (currentPrice - position.averagePrice) * position.shares
            } else {
                0.0
            }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GradientCard {
                        Text(
                            text = holding.companyName.ifBlank {
                                viewModel.quote?.companyName ?: "Saham"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (currentPrice != null) "Rp ${formatDecimal(currentPrice)}" else "Harga tidak tersedia",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LifeOSBadge("${position.lots} lot")
                            LifeOSBadge("${position.shares} lembar")
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                            Column {
                                Text(
                                    "Nilai portofolio",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    formatRupiah(marketValue.roundToLong()),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Column {
                                Text(
                                    "Unrealized P/L",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    formatRupiah(unrealized.roundToLong()),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = when {
                                        currentPrice == null -> MaterialTheme.colorScheme.onSurfaceVariant
                                        unrealized >= 0 -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.error
                                    }
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Avg Rp ${formatDecimal(position.averagePrice)} • Realized ${formatRupiah(position.realizedPl.roundToLong())}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                item {
                    LifeOSCard {
                        Text("Target TP / CL", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(10.dp))
                        TargetRow(
                            label = "Take Profit",
                            target = holding.takeProfit,
                            current = currentPrice,
                            isTakeProfit = true
                        )
                        HorizontalDivider(Modifier.padding(vertical = 10.dp))
                        TargetRow(
                            label = "Cut Loss",
                            target = holding.cutLoss,
                            current = currentPrice,
                            isTakeProfit = false
                        )
                    }
                }
                item {
                    SectionHeader(
                        title = "Transaksi",
                        subtitle = "${viewModel.transactions.size} transaksi tercatat",
                        actionLabel = "Tambah",
                        onAction = { showTransactionDialog = true }
                    )
                }
                if (viewModel.transactions.isEmpty()) {
                    item {
                        LifeOSCard {
                            Text(
                                text = "Belum ada transaksi. Tambahkan pembelian atau penjualan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(viewModel.transactions, key = { it.id }) { transaction ->
                        StockTransactionItem(
                            transaction = transaction,
                            onDelete = { pendingDeleteTransaction = transaction }
                        )
                    }
                }
                if (holding.notes.isNotBlank()) {
                    item {
                        LifeOSCard {
                            Text("Catatan", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                holding.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                item {
                    Text(
                        text = "Harga saham bersifat informatif dan tidak digunakan sebagai rekomendasi investasi.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    if (showTransactionDialog) {
        StockTransactionDialog(
            onDismiss = { showTransactionDialog = false },
            onSave = { type, date, lots, price ->
                viewModel.addTransaction(type, date, lots, price)
                showTransactionDialog = false
            }
        )
    }

    if (pendingDeleteTransaction != null) {
        ConfirmDeleteDialog(
            message = "Transaksi ini akan dihapus dan posisi dihitung ulang.",
            onConfirm = {
                pendingDeleteTransaction?.let(viewModel::deleteTransaction)
                pendingDeleteTransaction = null
            },
            onDismiss = { pendingDeleteTransaction = null }
        )
    }

    if (viewModel.showDeleteDialog) {
        ConfirmDeleteDialog(
            message = "Holding ini beserta transaksinya akan dihapus.",
            onConfirm = {
                viewModel.showDeleteDialog = false
                viewModel.deleteHolding(onBack)
            },
            onDismiss = { viewModel.showDeleteDialog = false }
        )
    }
}

@Composable
private fun TargetRow(
    label: String,
    target: Double?,
    current: Double?,
    isTakeProfit: Boolean
) {
    val distance = InvestmentCalculator.distanceToTarget(target, current)
    val near = InvestmentCalculator.isNearTarget(target, current)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (target != null) "Rp ${formatDecimal(target)}" else "Belum diatur",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            if (distance != null) {
                Text(
                    text = "${formatDecimal(distance)}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isTakeProfit) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.error
                )
            }
            if (near) {
                Spacer(Modifier.height(4.dp))
                LifeOSBadge(
                    text = if (isTakeProfit) "Dekat TP" else "Dekat CL",
                    style = if (isTakeProfit) com.lifeos.app.core.designsystem.component.BadgeStyle.TERTIARY
                    else com.lifeos.app.core.designsystem.component.BadgeStyle.DANGER
                )
            }
        }
    }
}
