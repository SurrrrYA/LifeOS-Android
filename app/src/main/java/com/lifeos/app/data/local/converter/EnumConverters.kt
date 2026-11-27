package com.lifeos.app.data.local.converter

import androidx.room.TypeConverter
import com.lifeos.app.data.local.entity.ApplicationStatus
import com.lifeos.app.data.local.entity.EventCategory
import com.lifeos.app.data.local.entity.ImportantDateCategory
import com.lifeos.app.data.local.entity.Priority
import com.lifeos.app.data.local.entity.ProjectStatus
import com.lifeos.app.data.local.entity.ReminderType
import com.lifeos.app.data.local.entity.StockTransactionType
import com.lifeos.app.data.local.entity.SyncStatus
import com.lifeos.app.data.local.entity.TaskStatus
import com.lifeos.app.data.local.entity.TransactionType
import com.lifeos.app.data.local.entity.WorkStatus
import com.lifeos.app.data.local.entity.WorkType

class EnumConverters {
    @TypeConverter
    fun fromTaskStatus(value: TaskStatus): String = value.name

    @TypeConverter
    fun toTaskStatus(value: String): TaskStatus = enumValueOrDefault(value, TaskStatus.TODO)

    @TypeConverter
    fun fromPriority(value: Priority): String = value.name

    @TypeConverter
    fun toPriority(value: String): Priority = enumValueOrDefault(value, Priority.MEDIUM)

    @TypeConverter
    fun fromWorkType(value: WorkType): String = value.name

    @TypeConverter
    fun toWorkType(value: String): WorkType = enumValueOrDefault(value, WorkType.OTHER)

    @TypeConverter
    fun fromWorkStatus(value: WorkStatus): String = value.name

    @TypeConverter
    fun toWorkStatus(value: String): WorkStatus = enumValueOrDefault(value, WorkStatus.PLANNED)

    @TypeConverter
    fun fromProjectStatus(value: ProjectStatus): String = value.name

    @TypeConverter
    fun toProjectStatus(value: String): ProjectStatus = enumValueOrDefault(value, ProjectStatus.PLANNED)

    @TypeConverter
    fun fromEventCategory(value: EventCategory): String = value.name

    @TypeConverter
    fun toEventCategory(value: String): EventCategory = enumValueOrDefault(value, EventCategory.GENERAL)

    @TypeConverter
    fun fromImportantDateCategory(value: ImportantDateCategory): String = value.name

    @TypeConverter
    fun toImportantDateCategory(value: String): ImportantDateCategory =
        enumValueOrDefault(value, ImportantDateCategory.LAINNYA)

    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType =
        enumValueOrDefault(value, TransactionType.EXPENSE)

    @TypeConverter
    fun fromApplicationStatus(value: ApplicationStatus): String = value.name

    @TypeConverter
    fun toApplicationStatus(value: String): ApplicationStatus =
        enumValueOrDefault(value, ApplicationStatus.APPLIED)

    @TypeConverter
    fun fromStockTransactionType(value: StockTransactionType): String = value.name

    @TypeConverter
    fun toStockTransactionType(value: String): StockTransactionType =
        enumValueOrDefault(value, StockTransactionType.BUY)

    @TypeConverter
    fun fromReminderType(value: ReminderType): String = value.name

    @TypeConverter
    fun toReminderType(value: String): ReminderType = enumValueOrDefault(value, ReminderType.GENERAL)

    @TypeConverter
    fun fromSyncStatus(value: SyncStatus): String = value.name

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus = enumValueOrDefault(value, SyncStatus.PENDING)

    private inline fun <reified T : Enum<T>> enumValueOrDefault(value: String, fallback: T): T =
        runCatching { enumValueOf<T>(value) }.getOrDefault(fallback)
}
