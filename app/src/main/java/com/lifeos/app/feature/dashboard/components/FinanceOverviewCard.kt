package com.lifeos.app.feature.dashboard.components

import androidx.compose.foundation.layout.Arrangement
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
import com.lifeos.app.core.designsystem.component.BarPoint
import com.lifeos.app.core.designsystem.component.GroupedBarChart
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.util.formatCompactRupiah
import com.lifeos.app.core.util.formatRupiah
import com.lifeos.app.domain.usecase.finance.DailyFinance
import com.lifeos.app.domain.usecase.finance.FinanceTotals

@Composable
fun FinanceOverviewCard(
    totals: FinanceTotals,
    days: List<DailyFinance>,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    LifeOSCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Keuangan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onSeeAll) { Text("Detail") }
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = formatRupiah(totals.balance),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(0.dp))
        }
        Text(
            text = "Saldo bersih",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Text(
                text = "Masuk ${formatCompactRupiah(totals.income)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Keluar ${formatCompactRupiah(totals.expense)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        Spacer(Modifier.height(10.dp))
        GroupedBarChart(
            points = days.map {
                BarPoint(
                    label = it.date.dayOfMonth.toString(),
                    first = it.income.toFloat(),
                    second = it.expense.toFloat()
                )
            },
            height = 100.dp,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
