package com.lifeos.app.feature.investments.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lifeos.app.core.designsystem.component.BadgeStyle
import com.lifeos.app.core.designsystem.component.LifeOSBadge
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.util.formatDecimal
import com.lifeos.app.core.util.formatRupiah
import com.lifeos.app.data.local.entity.StockHoldingEntity
import com.lifeos.app.data.remote.stock.StockQuote
import com.lifeos.app.domain.usecase.investment.InvestmentCalculator
import com.lifeos.app.domain.usecase.investment.InvestmentPosition
import kotlin.math.roundToLong

@Composable
fun HoldingCard(
    holding: StockHoldingEntity,
    position: InvestmentPosition,
    quote: StockQuote?,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val currentPrice = quote?.price
    val marketValue = (currentPrice ?: position.averagePrice) * position.shares
    val unrealized = if (currentPrice != null) {
        (currentPrice - position.averagePrice) * position.shares
    } else {
        0.0
    }
    val percent = if (currentPrice != null && position.averagePrice > 0.0) {
        (currentPrice - position.averagePrice) / position.averagePrice * 100.0
    } else {
        0.0
    }
    val nearTp = InvestmentCalculator.isNearTarget(holding.takeProfit, currentPrice)
    val nearCl = InvestmentCalculator.isNearTarget(holding.cutLoss, currentPrice)

    LifeOSCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = holding.ticker,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(6.dp))
                    val company = quote?.companyName ?: holding.companyName
                    if (company.isNotBlank()) {
                        Text(
                            text = company,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LifeOSBadge("${position.lots} lot")
                    if (nearTp) LifeOSBadge("Dekat TP", BadgeStyle.TERTIARY)
                    if (nearCl) LifeOSBadge("Dekat CL", BadgeStyle.DANGER)
                }
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Outlined.MoreVert, contentDescription = "Menu investasi")
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Hapus") },
                        leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Harga beli rata-rata",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Rp ${formatDecimal(position.averagePrice)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Nilai portofolio",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatRupiah(marketValue.roundToLong()),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Harga kini",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (currentPrice != null) "Rp ${formatDecimal(currentPrice)}" else "—",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Unrealized P/L",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (currentPrice != null) {
                        "${formatRupiah(unrealized.roundToLong())} (${formatDecimal(percent)}%)"
                    } else {
                        "Harga tidak tersedia"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = when {
                        currentPrice == null -> MaterialTheme.colorScheme.onSurfaceVariant
                        unrealized >= 0 -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.error
                    }
                )
            }
        }
    }
}
