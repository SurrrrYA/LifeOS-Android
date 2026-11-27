package com.lifeos.app.feature.investments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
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
import com.lifeos.app.core.designsystem.component.EmptyState
import com.lifeos.app.core.designsystem.component.GradientCard
import com.lifeos.app.core.designsystem.component.LifeOSSearchField
import com.lifeos.app.core.designsystem.component.ScreenTitle
import com.lifeos.app.core.designsystem.component.SectionHeader
import com.lifeos.app.core.util.formatDecimal
import com.lifeos.app.core.util.formatRupiah
import com.lifeos.app.data.local.entity.StockHoldingEntity
import com.lifeos.app.feature.investments.components.HoldingCard
import kotlin.math.roundToLong

@Composable
fun InvestmentsScreen(
    onAddHolding: () -> Unit,
    onOpenHolding: (String) -> Unit,
    onEditHolding: (String) -> Unit,
    viewModel: InvestmentsViewModel = hiltViewModel()
) {
    var pendingDelete by remember { mutableStateOf<StockHoldingEntity?>(null) }
    LaunchedEffect(Unit) { viewModel.refreshPrices() }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ScreenTitle(
                    title = "Investasi",
                    subtitle = "${viewModel.holdings.size} holding saham"
                )
            }
            item {
                GradientCard {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Nilai portofolio",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatRupiah(viewModel.totals.marketValue.roundToLong()),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Modal ${formatRupiah(viewModel.totals.cost.roundToLong())}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = viewModel::refreshPrices) {
                            if (viewModel.isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Outlined.Refresh, contentDescription = "Perbarui harga")
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Column {
                            Text(
                                text = "Unrealized",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val unrealized = viewModel.totals.unrealized
                            Text(
                                text = "${formatRupiah(unrealized.roundToLong())} (${formatDecimal(viewModel.totals.unrealizedPercent)}%)",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (unrealized >= 0) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.error
                            )
                        }
                        Column {
                            Text(
                                text = "Realized",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatRupiah(viewModel.totals.realized.roundToLong()),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (viewModel.totals.realized >= 0) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    if (viewModel.hasPriceError && viewModel.holdings.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Harga saham tidak tersedia. Portofolio memakai harga beli rata-rata.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
            item {
                LifeOSSearchField(
                    value = viewModel.query,
                    onValueChange = { viewModel.query = it },
                    placeholder = "Cari ticker atau perusahaan..."
                )
            }
            item {
                SectionHeader(
                    title = "Holding",
                    subtitle = "Harga cache 60 detik • informasi saja, bukan rekomendasi"
                )
            }
            if (viewModel.filtered.isEmpty()) {
                item {
                    EmptyState(
                        title = "Belum ada holding",
                        message = "Tambahkan saham yang kamu miliki untuk memantau nilai dan untung/rugi.",
                        actionLabel = "Tambah holding",
                        onAction = onAddHolding
                    )
                }
            } else {
                items(viewModel.filtered, key = { it.id }) { holding ->
                    HoldingCard(
                        holding = holding,
                        position = viewModel.positionFor(holding),
                        quote = viewModel.quoteFor(holding),
                        onClick = { onOpenHolding(holding.id) },
                        onEdit = { onEditHolding(holding.id) },
                        onDelete = { pendingDelete = holding }
                    )
                }
            }
            item {
                Text(
                    text = "Harga saham bersifat informatif dan tidak digunakan sebagai rekomendasi investasi.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            item { Spacer(Modifier.height(84.dp)) }
        }

        ExtendedFloatingActionButton(
            onClick = onAddHolding,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
            text = { Text("Saham") }
        )
    }

    if (pendingDelete != null) {
        ConfirmDeleteDialog(
            message = "Holding ${pendingDelete?.ticker} beserta transaksinya akan dihapus.",
            onConfirm = {
                pendingDelete?.let(viewModel::delete)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}
