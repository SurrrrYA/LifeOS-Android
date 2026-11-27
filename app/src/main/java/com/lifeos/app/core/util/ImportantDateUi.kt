package com.lifeos.app.core.util

import com.lifeos.app.data.local.entity.ImportantDateEntity
import java.time.LocalDate

data class ImportantDateUi(
    val item: ImportantDateEntity,
    val nextDate: LocalDate,
    val daysUntil: Long
)
