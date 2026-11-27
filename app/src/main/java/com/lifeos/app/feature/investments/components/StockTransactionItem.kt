package com.lifeos.app.feature.investments.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lifeos.app.core.designsystem.component.LifeOSBadge
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.designsystem.component.badgeStyle
import com.lifeos.app.core.util.formatDateShort
import com.lifeos.app.core.util.formatDecimal
import com.lifeos.app.core.util.formatRupiah
import com.lifeos.app.core.util.label
import com.lifeos.app.data.local.entity.StockTransactionEntity
import kotlin.math.roundToLong

@Composable
fun StockTransactionItem(
    transaction: StockTransactionEntity,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    LifeOSCard(modifier = modifier, contentPadding = androidx.compose.foundation.layout.PaddingValues(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LifeOSBadge(transaction.type.label(), transaction.type.badgeStyle())
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "${transaction.lots} lot × Rp ${formatDecimal(transaction.pricePerShare)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${formatDateShort(transaction.date)} • ${formatRupiah((transaction.lots * 100 * transaction.pricePerShare).roundToLong())}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Hapus transaksi",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
