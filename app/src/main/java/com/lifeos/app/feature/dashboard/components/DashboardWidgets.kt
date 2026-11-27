package com.lifeos.app.feature.dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lifeos.app.core.designsystem.component.LifeOSCard
import com.lifeos.app.core.util.formatDateShort
import com.lifeos.app.core.util.formatTime
import com.lifeos.app.core.util.label
import com.lifeos.app.data.local.entity.CalendarEventEntity
import com.lifeos.app.feature.calendar.components.eventCategoryColor

@Composable
fun AgendaWidget(
    events: List<CalendarEventEntity>,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    LifeOSCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Agenda terdekat",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onSeeAll) { Text("Lihat") }
        }
        if (events.isEmpty()) {
            Text(
                text = "Tidak ada agenda mendatang.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            events.forEach { event ->
                val color = eventCategoryColor(event.category)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(34.dp)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(2.dp))
                            .background(color)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = event.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                        Text(
                            text = "${formatDateShort(event.startAt)} • ${formatTime(event.startAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = event.category.label(),
                        style = MaterialTheme.typography.labelSmall,
                        color = eventCategoryColor(event.category)
                    )
                }
            }
        }
    }
}

@Composable
fun BirthdayWidget(
    entry: com.lifeos.app.core.util.ImportantDateUi?,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    LifeOSCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Ulang tahun",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onSeeAll) { Text("Lihat") }
        }
        if (entry == null) {
            Text(
                text = "Belum ada tanggal penting.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = entry.item.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = formatDateShort(entry.item.date),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = if (entry.daysUntil == 0L) "Hari ini" else "${entry.daysUntil} hari lagi",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

@Composable
fun MilestoneWidget(
    workName: String?,
    progress: Float,
    completed: Int,
    total: Int,
    onOpenWork: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    LifeOSCard(modifier = modifier) {
        Text(
            text = "Progress milestone",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        if (workName == null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Belum ada program kerja aktif.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Spacer(Modifier.height(6.dp))
            Text(
                text = workName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(8.dp))
            com.lifeos.app.core.designsystem.component.LifeOSProgressBar(progress = progress)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$completed dari $total milestone selesai",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${progress.toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (onOpenWork != null) {
                TextButton(onClick = onOpenWork, modifier = Modifier.padding(top = 0.dp)) {
                    Text("Buka program")
                }
            }
        }
    }
}
