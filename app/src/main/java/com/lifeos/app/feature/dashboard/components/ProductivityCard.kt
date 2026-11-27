package com.lifeos.app.feature.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lifeos.app.core.designsystem.component.BarPoint
import com.lifeos.app.core.designsystem.component.DonutChart
import com.lifeos.app.core.designsystem.component.DonutLegend
import com.lifeos.app.core.designsystem.component.DonutSlice
import com.lifeos.app.core.designsystem.component.GroupedBarChart
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.data.local.entity.TaskStatus
import com.lifeos.app.feature.dashboard.DashboardViewModel

@Composable
fun ProductivityCard(
    viewModel: DashboardViewModel,
    modifier: Modifier = Modifier
) {
    LifeOSCard(modifier = modifier) {
        Text(
            text = "Produktivitas",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Tugas dibuat dan diselesaikan 7 hari terakhir",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        GroupedBarChart(
            points = viewModel.createdCompletedBars.map {
                BarPoint(it.first, it.second.toFloat(), it.third.toFloat())
            },
            height = 100.dp,
            firstLabel = "Dibuat",
            secondLabel = "Selesai"
        )
        Spacer(Modifier.height(16.dp))
        val colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary,
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.error
        )
        val statuses = listOf(
            TaskStatus.COMPLETED,
            TaskStatus.IN_PROGRESS,
            TaskStatus.TODO,
            TaskStatus.CANCELLED
        )
        val slices = statuses.mapIndexedNotNull { index, status ->
            val count = viewModel.taskStatusCounts[status] ?: 0
            if (count > 0) {
                DonutSlice(
                    label = when (status) {
                        TaskStatus.COMPLETED -> "Selesai"
                        TaskStatus.IN_PROGRESS -> "Dikerjakan"
                        TaskStatus.TODO -> "Akan dikerjakan"
                        TaskStatus.CANCELLED -> "Dibatalkan"
                    },
                    value = count.toFloat(),
                    color = colors[index]
                )
            } else {
                null
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            DonutChart(
                slices = slices,
                size = 118.dp,
                strokeWidth = 14.dp
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${viewModel.productivity.toInt()}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "selesai",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            if (slices.isEmpty()) {
                Text(
                    text = "Belum ada tugas untuk dianalisis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                DonutLegend(slices = slices, modifier = Modifier.weight(1f))
            }
        }
    }
}
