package com.lifeos.app.feature.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.util.formatDecimal
import com.lifeos.app.core.util.formatRupiah
import com.lifeos.app.feature.dashboard.DashboardTotals
import com.lifeos.app.feature.dashboard.HoldingSnapshot
import kotlin.math.roundToLong

@Composable
fun InvestmentWidget(
    totals: DashboardTotals,
    holdings: List<HoldingSnapshot>,
    hasPriceError: Boolean,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    LifeOSCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Investasi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onSeeAll) { Text("Lihat") }
        }
        Text(
            text = formatRupiah(totals.marketValue.roundToLong()),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "Unrealized ${formatRupiah(totals.unrealized.roundToLong())}",
                style = MaterialTheme.typography.labelSmall,
                color = if (totals.unrealized >= 0) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error
            )
            Text(
                text = "Realized ${formatRupiah(totals.realized.roundToLong())}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (holdings.isEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Belum ada holding saham.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Spacer(Modifier.height(10.dp))
            holdings.forEach { snapshot ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = snapshot.holding.ticker,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (snapshot.quote != null) {
                                "Rp ${formatDecimal(snapshot.quote.price)} • ${snapshot.position.lots} lot"
                            } else {
                                "${snapshot.position.lots} lot • harga tidak tersedia"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = formatRupiah(snapshot.value.roundToLong()),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        if (hasPriceError) {
            Text(
                text = "Harga tidak tersedia, memakai harga beli rata-rata.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
