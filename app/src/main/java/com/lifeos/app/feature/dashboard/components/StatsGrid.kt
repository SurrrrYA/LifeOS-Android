package com.lifeos.app.feature.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.util.ImportantDateUi

@Composable
fun StatsGrid(
    activeTasks: Int,
    activeWorks: Int,
    learningProgress: Float,
    nearestBirthday: ImportantDateUi?,
    onTasks: () -> Unit,
    onWork: () -> Unit,
    onLearning: () -> Unit,
    onBirthdays: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MiniStatCard(
                icon = Icons.Outlined.TaskAlt,
                label = "Tugas aktif",
                value = activeTasks.toString(),
                subtitle = "yang perlu dikerjakan",
                onClick = onTasks,
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                icon = Icons.Outlined.WorkOutline,
                label = "Program aktif",
                value = activeWorks.toString(),
                subtitle = "pekerjaan berjalan",
                onClick = onWork,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MiniStatCard(
                icon = Icons.Outlined.School,
                label = "Pembelajaran",
                value = "${learningProgress.toInt()}%",
                subtitle = "progress keseluruhan",
                onClick = onLearning,
                modifier = Modifier.weight(1f)
            )
            MiniStatCard(
                icon = Icons.Outlined.Cake,
                label = "Ulang tahun",
                value = nearestBirthday?.let {
                    if (it.daysUntil == 0L) "Hari ini" else "${it.daysUntil} hari"
                } ?: "—",
                subtitle = nearestBirthday?.item?.name ?: "belum ada data",
                onClick = onBirthdays,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MiniStatCard(
    icon: ImageVector,
    label: String,
    value: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LifeOSCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(34.dp)
            ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
