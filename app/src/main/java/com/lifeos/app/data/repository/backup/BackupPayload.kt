package com.lifeos.app.data.repository.backup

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
import kotlinx.serialization.Serializable

@Serializable
data class BackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val tasks: List<TaskEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val workItems: List<WorkItemEntity> = emptyList(),
    val milestones: List<MilestoneEntity> = emptyList(),
    val projects: List<ProjectEntity> = emptyList(),
    val calendarEvents: List<CalendarEventEntity> = emptyList(),
    val importantDates: List<ImportantDateEntity> = emptyList(),
    val holidays: List<HolidayEntity> = emptyList(),
    val transactions: List<TransactionEntity> = emptyList(),
    val learningTracks: List<LearningTrackEntity> = emptyList(),
    val jobApplications: List<JobApplicationEntity> = emptyList(),
    val applicationEvents: List<ApplicationEventEntity> = emptyList(),
    val stockHoldings: List<StockHoldingEntity> = emptyList(),
    val stockTransactions: List<StockTransactionEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList()
)
