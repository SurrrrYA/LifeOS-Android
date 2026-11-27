package com.lifeos.app.core.designsystem.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lifeos.app.data.local.entity.ApplicationStatus
import com.lifeos.app.data.local.entity.EventCategory
import com.lifeos.app.data.local.entity.Priority
import com.lifeos.app.data.local.entity.ProjectStatus
import com.lifeos.app.data.local.entity.StockTransactionType
import com.lifeos.app.data.local.entity.TaskStatus
import com.lifeos.app.data.local.entity.TransactionType
import com.lifeos.app.data.local.entity.WorkStatus

enum class BadgeStyle { NEUTRAL, PRIMARY, SECONDARY, TERTIARY, DANGER }

@Composable
fun LifeOSBadge(
    text: String,
    style: BadgeStyle = BadgeStyle.NEUTRAL,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val container: Color
    val content: Color
    when (style) {
        BadgeStyle.NEUTRAL -> {
            container = colors.surfaceContainerHighest
            content = colors.onSurfaceVariant
        }
        BadgeStyle.PRIMARY -> {
            container = colors.primaryContainer
            content = colors.onPrimaryContainer
        }
        BadgeStyle.SECONDARY -> {
            container = colors.secondaryContainer
            content = colors.onSecondaryContainer
        }
        BadgeStyle.TERTIARY -> {
            container = colors.tertiaryContainer
            content = colors.onTertiaryContainer
        }
        BadgeStyle.DANGER -> {
            container = colors.errorContainer
            content = colors.onErrorContainer
        }
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = container
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = content
        )
    }
}

fun TaskStatus.badgeStyle(): BadgeStyle = when (this) {
    TaskStatus.TODO -> BadgeStyle.NEUTRAL
    TaskStatus.IN_PROGRESS -> BadgeStyle.SECONDARY
    TaskStatus.COMPLETED -> BadgeStyle.PRIMARY
    TaskStatus.CANCELLED -> BadgeStyle.DANGER
}

fun Priority.badgeStyle(): BadgeStyle = when (this) {
    Priority.LOW -> BadgeStyle.NEUTRAL
    Priority.MEDIUM -> BadgeStyle.SECONDARY
    Priority.HIGH -> BadgeStyle.TERTIARY
    Priority.URGENT -> BadgeStyle.DANGER
}

fun WorkStatus.badgeStyle(): BadgeStyle = when (this) {
    WorkStatus.PLANNED -> BadgeStyle.SECONDARY
    WorkStatus.ACTIVE -> BadgeStyle.PRIMARY
    WorkStatus.ON_HOLD -> BadgeStyle.TERTIARY
    WorkStatus.COMPLETED -> BadgeStyle.PRIMARY
    WorkStatus.CANCELLED -> BadgeStyle.DANGER
}

fun ProjectStatus.badgeStyle(): BadgeStyle = when (this) {
    ProjectStatus.PLANNED -> BadgeStyle.SECONDARY
    ProjectStatus.IN_PROGRESS -> BadgeStyle.PRIMARY
    ProjectStatus.ON_HOLD -> BadgeStyle.TERTIARY
    ProjectStatus.COMPLETED -> BadgeStyle.PRIMARY
    ProjectStatus.ARCHIVED -> BadgeStyle.NEUTRAL
}

fun ApplicationStatus.badgeStyle(): BadgeStyle = when (this) {
    ApplicationStatus.WISHLIST -> BadgeStyle.NEUTRAL
    ApplicationStatus.APPLIED -> BadgeStyle.SECONDARY
    ApplicationStatus.SCREENING -> BadgeStyle.SECONDARY
    ApplicationStatus.INTERVIEW -> BadgeStyle.TERTIARY
    ApplicationStatus.TECHNICAL_TEST -> BadgeStyle.TERTIARY
    ApplicationStatus.OFFERING -> BadgeStyle.TERTIARY
    ApplicationStatus.ACCEPTED -> BadgeStyle.PRIMARY
    ApplicationStatus.REJECTED -> BadgeStyle.DANGER
    ApplicationStatus.WITHDRAWN -> BadgeStyle.NEUTRAL
}

fun EventCategory.badgeStyle(): BadgeStyle = when (this) {
    EventCategory.GENERAL -> BadgeStyle.NEUTRAL
    EventCategory.WORK -> BadgeStyle.SECONDARY
    EventCategory.MEETING -> BadgeStyle.SECONDARY
    EventCategory.INTERVIEW -> BadgeStyle.TERTIARY
    EventCategory.LEARNING -> BadgeStyle.PRIMARY
    EventCategory.PERSONAL -> BadgeStyle.NEUTRAL
}

fun TransactionType.badgeStyle(): BadgeStyle = when (this) {
    TransactionType.INCOME -> BadgeStyle.PRIMARY
    TransactionType.EXPENSE -> BadgeStyle.DANGER
}

fun StockTransactionType.badgeStyle(): BadgeStyle = when (this) {
    StockTransactionType.BUY -> BadgeStyle.PRIMARY
    StockTransactionType.SELL -> BadgeStyle.TERTIARY
}
