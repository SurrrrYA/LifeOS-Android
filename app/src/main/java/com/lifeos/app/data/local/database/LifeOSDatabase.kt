package com.lifeos.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.lifeos.app.data.local.converter.EnumConverters
import com.lifeos.app.data.local.converter.ListConverters
import com.lifeos.app.data.local.dao.ApplicationEventDao
import com.lifeos.app.data.local.dao.CalendarEventDao
import com.lifeos.app.data.local.dao.HolidayDao
import com.lifeos.app.data.local.dao.ImportantDateDao
import com.lifeos.app.data.local.dao.JobApplicationDao
import com.lifeos.app.data.local.dao.LearningTrackDao
import com.lifeos.app.data.local.dao.MilestoneDao
import com.lifeos.app.data.local.dao.NoteDao
import com.lifeos.app.data.local.dao.NotificationDao
import com.lifeos.app.data.local.dao.ProjectDao
import com.lifeos.app.data.local.dao.StockHoldingDao
import com.lifeos.app.data.local.dao.StockTransactionDao
import com.lifeos.app.data.local.dao.TaskDao
import com.lifeos.app.data.local.dao.TransactionDao
import com.lifeos.app.data.local.dao.WorkDao
import com.lifeos.app.data.local.entity.ApplicationEventEntity
import com.lifeos.app.data.local.entity.CalendarEventEntity
import com.lifeos.app.data.local.entity.HolidayEntity
import com.lifeos.app.data.local.entity.ImportantDateEntity
import com.lifeos.app.data.local.entity.JobApplicationEntity
import com.lifeos.app.data.local.entity.LearningTrackEntity
import com.lifeos.app.data.local.entity.MilestoneEntity
import com.lifeos.app.data.local.entity.NoteEntity
import com.lifeos.app.data.local.entity.NotificationEntity
import com.lifeos.app.data.local.entity.ProjectEntity
import com.lifeos.app.data.local.entity.StockHoldingEntity
import com.lifeos.app.data.local.entity.StockTransactionEntity
import com.lifeos.app.data.local.entity.TaskEntity
import com.lifeos.app.data.local.entity.TransactionEntity
import com.lifeos.app.data.local.entity.WorkItemEntity

@Database(
    entities = [
        TaskEntity::class,
        NoteEntity::class,
        WorkItemEntity::class,
        MilestoneEntity::class,
        ProjectEntity::class,
        CalendarEventEntity::class,
        ImportantDateEntity::class,
        HolidayEntity::class,
        TransactionEntity::class,
        LearningTrackEntity::class,
        JobApplicationEntity::class,
        ApplicationEventEntity::class,
        StockHoldingEntity::class,
        StockTransactionEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(ListConverters::class, EnumConverters::class)
abstract class LifeOSDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun noteDao(): NoteDao
    abstract fun workDao(): WorkDao
    abstract fun milestoneDao(): MilestoneDao
    abstract fun projectDao(): ProjectDao
    abstract fun calendarEventDao(): CalendarEventDao
    abstract fun holidayDao(): HolidayDao
    abstract fun importantDateDao(): ImportantDateDao
    abstract fun transactionDao(): TransactionDao
    abstract fun learningTrackDao(): LearningTrackDao
    abstract fun jobApplicationDao(): JobApplicationDao
    abstract fun applicationEventDao(): ApplicationEventDao
    abstract fun stockHoldingDao(): StockHoldingDao
    abstract fun stockTransactionDao(): StockTransactionDao
    abstract fun notificationDao(): NotificationDao
}
