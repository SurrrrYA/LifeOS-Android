package com.lifeos.app.feature.calendar.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import com.lifeos.app.core.designsystem.theme.Amber
import com.lifeos.app.core.designsystem.theme.Emerald
import com.lifeos.app.core.designsystem.theme.Indigo
import com.lifeos.app.core.designsystem.theme.Rose
import com.lifeos.app.core.designsystem.theme.Sky
import com.lifeos.app.data.local.entity.EventCategory

@Composable
fun eventCategoryColor(category: EventCategory): Color = when (category) {
    EventCategory.GENERAL -> MaterialTheme.colorScheme.onSurfaceVariant
    EventCategory.WORK -> Indigo
    EventCategory.MEETING -> Sky
    EventCategory.INTERVIEW -> Amber
    EventCategory.LEARNING -> Emerald
    EventCategory.PERSONAL -> Rose
}
