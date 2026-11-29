package com.lifeos.app.data.remote.supabase

import com.lifeos.app.core.util.WIB
import com.lifeos.app.data.local.entity.ApplicationEventEntity
import com.lifeos.app.data.local.entity.ApplicationStatus
import com.lifeos.app.data.local.entity.CalendarEventEntity
import com.lifeos.app.data.local.entity.EventCategory
import com.lifeos.app.data.local.entity.ImportantDateCategory
import com.lifeos.app.data.local.entity.ImportantDateEntity
import com.lifeos.app.data.local.entity.JobApplicationEntity
import com.lifeos.app.data.local.entity.LearningTrackEntity
import com.lifeos.app.data.local.entity.MilestoneEntity
import com.lifeos.app.data.local.entity.NoteEntity
import com.lifeos.app.data.local.entity.Priority
import com.lifeos.app.data.local.entity.ProjectEntity
import com.lifeos.app.data.local.entity.ProjectStatus
import com.lifeos.app.data.local.entity.StockHoldingEntity
import com.lifeos.app.data.local.entity.StockTransactionEntity
import com.lifeos.app.data.local.entity.StockTransactionType
import com.lifeos.app.data.local.entity.SyncStatus
import com.lifeos.app.data.local.entity.TaskEntity
import com.lifeos.app.data.local.entity.TaskStatus
import com.lifeos.app.data.local.entity.TransactionEntity
import com.lifeos.app.data.local.entity.TransactionType
import com.lifeos.app.data.local.entity.WorkItemEntity
import com.lifeos.app.data.local.entity.WorkStatus
import com.lifeos.app.data.local.entity.WorkType
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime

internal fun Long?.toIsoTimestamp(): String? =
    this?.let { Instant.ofEpochMilli(it).toString() }

internal fun Long?.toIsoDate(): String? =
    this?.let { Instant.ofEpochMilli(it).atZone(WIB).toLocalDate().toString() }

internal fun String?.toEpochMillis(): Long? =
    this?.let { value ->
        runCatching { Instant.parse(value).toEpochMilli() }.getOrElse {
            runCatching { OffsetDateTime.parse(value).toInstant().toEpochMilli() }.getOrDefault(0L)
        }
    }

internal fun String?.toEpochMillisFromDate(): Long? =
    this?.let { value ->
        runCatching {
            LocalDate.parse(value).atStartOfDay(WIB).toInstant().toEpochMilli()
        }.getOrDefault(0L)
    }

internal fun TaskEntity.toRemote(userId: String) = RemoteTask(
    id = id,
    userId = userId,
    title = title,
    description = description,
    category = category,
    priority = priority.name,
    status = status.name,
    dueDate = dueDate.toIsoTimestamp(),
    workItemId = workItemId,
    projectId = projectId,
    completedAt = completedAt.toIsoTimestamp(),
    createdAt = createdAt.toIsoTimestamp() ?: Instant.now().toString(),
    updatedAt = updatedAt.toIsoTimestamp() ?: Instant.now().toString(),
    syncStatus = SyncStatus.SYNCED.name,
    deletedAt = deletedAt.toIsoTimestamp()
)

internal fun RemoteTask.toEntity() = TaskEntity(
    id = id,
    title = title,
    description = description,
    category = category,
    priority = runCatching { Priority.valueOf(priority) }.getOrDefault(Priority.MEDIUM),
    status = runCatching { TaskStatus.valueOf(status) }.getOrDefault(TaskStatus.TODO),
    dueDate = dueDate.toEpochMillis(),
    workItemId = workItemId,
    projectId = projectId,
    completedAt = completedAt.toEpochMillis(),
    createdAt = createdAt.toEpochMillis() ?: System.currentTimeMillis(),
    updatedAt = updatedAt.toEpochMillis() ?: System.currentTimeMillis(),
    syncStatus = SyncStatus.SYNCED,
    deletedAt = deletedAt.toEpochMillis()
)

internal fun NoteEntity.toRemote(userId: String) = RemoteNote(
    id = id,
    userId = userId,
    title = title,
    content = content,
    category = category,
    tags = tags,
    isPinned = isPinned,
    isFavorite = isFavorite,
    isArchived = isArchived,
    createdAt = createdAt.toIsoTimestamp() ?: Instant.now().toString(),
    updatedAt = updatedAt.toIsoTimestamp() ?: Instant.now().toString(),
    syncStatus = SyncStatus.SYNCED.name,
    deletedAt = deletedAt.toIsoTimestamp()
)

internal fun RemoteNote.toEntity() = NoteEntity(
    id = id,
    title = title,
    content = content,
    category = category,
    tags = tags,
    isPinned = isPinned,
    isFavorite = isFavorite,
    isArchived = isArchived,
    createdAt = createdAt.toEpochMillis() ?: System.currentTimeMillis(),
    updatedAt = updatedAt.toEpochMillis() ?: System.currentTimeMillis(),
    syncStatus = SyncStatus.SYNCED,
    deletedAt = deletedAt.toEpochMillis()
)

internal fun ProjectEntity.toRemote(userId: String) = RemoteProject(
    id = id,
    userId = userId,
    name = name,
    description = description,
    category = category,
    status = status.name,
    priority = priority.name,
    startDate = startDate.toIsoTimestamp(),
    targetDate = targetDate.toIsoTimestamp(),
    githubUrl = githubUrl,
    demoUrl = demoUrl,
    createdAt = createdAt.toIsoTimestamp() ?: Instant.now().toString(),
    updatedAt = updatedAt.toIsoTimestamp() ?: Instant.now().toString(),
    syncStatus = SyncStatus.SYNCED.name,
    deletedAt = deletedAt.toIsoTimestamp()
)

internal fun RemoteProject.toEntity() = ProjectEntity(
    id = id,
    name = name,
    description = description,
    category = category,
    status = runCatching { ProjectStatus.valueOf(status) }.getOrDefault(ProjectStatus.PLANNED),
    priority = runCatching { Priority.valueOf(priority) }.getOrDefault(Priority.MEDIUM),
    startDate = startDate.toEpochMillis(),
    targetDate = targetDate.toEpochMillis(),
    githubUrl = githubUrl,
    demoUrl = demoUrl,
    createdAt = createdAt.toEpochMillis() ?: System.currentTimeMillis(),
    updatedAt = updatedAt.toEpochMillis() ?: System.currentTimeMillis(),
    syncStatus = SyncStatus.SYNCED,
    deletedAt = deletedAt.toEpochMillis()
)

internal fun WorkItemEntity.toRemote(userId: String) = RemoteWorkItem(
    id = id,
    userId = userId,
    name = name,
    type = type.name,
    organization = organization,
    description = description,
    status = status.name,
    startDate = startDate.toIsoTimestamp(),
    endDate = endDate.toIsoTimestamp(),
    targetOutcome = targetOutcome,
    notes = notes,
    createdAt = createdAt.toIsoTimestamp() ?: Instant.now().toString(),
    updatedAt = updatedAt.toIsoTimestamp() ?: Instant.now().toString(),
    syncStatus = SyncStatus.SYNCED.name,
    deletedAt = deletedAt.toIsoTimestamp()
)

internal fun RemoteWorkItem.toEntity() = WorkItemEntity(
    id = id,
    name = name,
    type = runCatching { WorkType.valueOf(type) }.getOrDefault(WorkType.OTHER),
    organization = organization,
    description = description,
    status = runCatching { WorkStatus.valueOf(status) }.getOrDefault(WorkStatus.PLANNED),
    startDate = startDate.toEpochMillis(),
    endDate = endDate.toEpochMillis(),
    targetOutcome = targetOutcome,
    notes = notes,
    createdAt = createdAt.toEpochMillis() ?: System.currentTimeMillis(),
    updatedAt = updatedAt.toEpochMillis() ?: System.currentTimeMillis(),
    syncStatus = SyncStatus.SYNCED,
    deletedAt = deletedAt.toEpochMillis()
)

internal fun MilestoneEntity.toRemote(userId: String) = RemoteMilestone(
    id = id,
    userId = userId,
    workItemId = workItemId,
    title = title,
    description = description,
    dueDate = dueDate.toIsoTimestamp(),
    isCompleted = isCompleted,
    completedAt = completedAt.toIsoTimestamp(),
    createdAt = createdAt.toIsoTimestamp() ?: Instant.now().toString(),
    updatedAt = updatedAt.toIsoTimestamp() ?: Instant.now().toString(),
    syncStatus = SyncStatus.SYNCED.name,
    deletedAt = deletedAt.toIsoTimestamp()
)

internal fun RemoteMilestone.toEntity() = MilestoneEntity(
    id = id,
    workItemId = workItemId,
    title = title,
    description = description,
    dueDate = dueDate.toEpochMillis(),
    isCompleted = isCompleted,
    completedAt = completedAt.toEpochMillis(),
    createdAt = createdAt.toEpochMillis() ?: System.currentTimeMillis(),
    updatedAt = updatedAt.toEpochMillis() ?: System.currentTimeMillis(),
    syncStatus = SyncStatus.SYNCED,
    deletedAt = deletedAt.toEpochMillis()
)

internal fun CalendarEventEntity.toRemote(userId: String) = RemoteCalendarEvent(
    id = id,
    userId = userId,
    title = title,
    category = category.name,
    location = location,
    startAt = startAt.toIsoTimestamp() ?: Instant.now().toString(),
    endAt = endAt.toIsoTimestamp() ?: Instant.now().toString(),
    notes = notes,
    createdAt = createdAt.toIsoTimestamp() ?: Instant.now().toString(),
    updatedAt = updatedAt.toIsoTimestamp() ?: Instant.now().toString(),
    syncStatus = SyncStatus.SYNCED.name,
    deletedAt = deletedAt.toIsoTimestamp()
)

internal fun RemoteCalendarEvent.toEntity() = CalendarEventEntity(
    id = id,
    title = title,
    category = runCatching { EventCategory.valueOf(category) }
        .getOrDefault(EventCategory.GENERAL),
    location = location,
    startAt = startAt.toEpochMillis() ?: System.currentTimeMillis(),
    endAt = endAt.toEpochMillis() ?: System.currentTimeMillis(),
    notes = notes,
    createdAt = createdAt.toEpochMillis() ?: System.currentTimeMillis(),
    updatedAt = updatedAt.toEpochMillis() ?: System.currentTimeMillis(),
    syncStatus = SyncStatus.SYNCED,
    deletedAt = deletedAt.toEpochMillis()
)

internal fun ImportantDateEntity.toRemote(userId: String) = RemoteImportantDate(
    id = id,
    userId = userId,
    name = name,
    category = category.name,
    date = date.toIsoDate() ?: Instant.now().toString(),
    monthDay = monthDay,
    birthYear = birthYear,
    notes = notes,
    createdAt = createdAt.toIsoTimestamp() ?: Instant.now().toString(),
    updatedAt = updatedAt.toIsoTimestamp() ?: Instant.now().toString(),
    syncStatus = SyncStatus.SYNCED.name,
    deletedAt = deletedAt.toIsoTimestamp()
)

internal fun RemoteImportantDate.toEntity() = ImportantDateEntity(
    id = id,
    name = name,
    category = runCatching { ImportantDateCategory.valueOf(category) }
        .getOrDefault(ImportantDateCategory.LAINNYA),
    date = date.toEpochMillisFromDate() ?: System.currentTimeMillis(),
    monthDay = monthDay,
    birthYear = birthYear,
    notes = notes,
    createdAt = createdAt.toEpochMillis() ?: System.currentTimeMillis(),
    updatedAt = updatedAt.toEpochMillis() ?: System.currentTimeMillis(),
    syncStatus = SyncStatus.SYNCED,
    deletedAt = deletedAt.toEpochMillis()
)

internal fun TransactionEntity.toRemote(userId: String) = RemoteTransaction(
    id = id,
    userId = userId,
    type = type.name,
    amount = amount,
    category = category,
    description = description,
    date = date.toIsoTimestamp() ?: Instant.now().toString(),
    createdAt = createdAt.toIsoTimestamp() ?: Instant.now().toString(),
    updatedAt = updatedAt.toIsoTimestamp() ?: Instant.now().toString(),
    syncStatus = SyncStatus.SYNCED.name,
    deletedAt = deletedAt.toIsoTimestamp()
)

internal fun RemoteTransaction.toEntity() = TransactionEntity(
    id = id,
    type = runCatching { TransactionType.valueOf(type) }
        .getOrDefault(TransactionType.EXPENSE),
    amount = amount,
    category = category,
    description = description,
    date = date.toEpochMillis() ?: System.currentTimeMillis(),
    createdAt = createdAt.toEpochMillis() ?: System.currentTimeMillis(),
    updatedAt = updatedAt.toEpochMillis() ?: System.currentTimeMillis(),
    syncStatus = SyncStatus.SYNCED,
    deletedAt = deletedAt.toEpochMillis()
)

internal fun LearningTrackEntity.toRemote(userId: String) = RemoteLearningTrack(
    id = id,
    userId = userId,
    title = title,
    topic = topic,
    totalModules = totalModules,
    completedModules = completedModules,
    notes = notes,
    createdAt = createdAt.toIsoTimestamp() ?: Instant.now().toString(),
    updatedAt = updatedAt.toIsoTimestamp() ?: Instant.now().toString(),
    syncStatus = SyncStatus.SYNCED.name,
    deletedAt = deletedAt.toIsoTimestamp()
)

internal fun RemoteLearningTrack.toEntity() = LearningTrackEntity(
    id = id,
    title = title,
    topic = topic,
    totalModules = totalModules,
    completedModules = completedModules,
    notes = notes,
    createdAt = createdAt.toEpochMillis() ?: System.currentTimeMillis(),
    updatedAt = updatedAt.toEpochMillis() ?: System.currentTimeMillis(),
    syncStatus = SyncStatus.SYNCED,
    deletedAt = deletedAt.toEpochMillis()
)

internal fun JobApplicationEntity.toRemote(userId: String) = RemoteJobApplication(
    id = id,
    userId = userId,
    company = company,
    position = position,
    source = source,
    appliedDate = appliedDate.toIsoTimestamp() ?: Instant.now().toString(),
    status = status.name,
    jobUrl = jobUrl,
    notes = notes,
    createdAt = createdAt.toIsoTimestamp() ?: Instant.now().toString(),
    updatedAt = updatedAt.toIsoTimestamp() ?: Instant.now().toString(),
    syncStatus = SyncStatus.SYNCED.name,
    deletedAt = deletedAt.toIsoTimestamp()
)

internal fun RemoteJobApplication.toEntity() = JobApplicationEntity(
    id = id,
    company = company,
    position = position,
    source = source,
    appliedDate = appliedDate.toEpochMillis() ?: System.currentTimeMillis(),
    status = runCatching { ApplicationStatus.valueOf(status) }
        .getOrDefault(ApplicationStatus.APPLIED),
    jobUrl = jobUrl,
    notes = notes,
    createdAt = createdAt.toEpochMillis() ?: System.currentTimeMillis(),
    updatedAt = updatedAt.toEpochMillis() ?: System.currentTimeMillis(),
    syncStatus = SyncStatus.SYNCED,
    deletedAt = deletedAt.toEpochMillis()
)

internal fun ApplicationEventEntity.toRemote(userId: String) = RemoteApplicationEvent(
    id = id,
    userId = userId,
    applicationId = applicationId,
    status = status.name,
    note = note,
    eventDate = eventDate.toIsoTimestamp() ?: Instant.now().toString(),
    createdAt = createdAt.toIsoTimestamp() ?: Instant.now().toString(),
    updatedAt = updatedAt.toIsoTimestamp() ?: Instant.now().toString(),
    syncStatus = SyncStatus.SYNCED.name,
    deletedAt = deletedAt.toIsoTimestamp()
)

internal fun RemoteApplicationEvent.toEntity() = ApplicationEventEntity(
    id = id,
    applicationId = applicationId,
    status = runCatching { ApplicationStatus.valueOf(status) }
        .getOrDefault(ApplicationStatus.APPLIED),
    note = note,
    eventDate = eventDate.toEpochMillis() ?: System.currentTimeMillis(),
    createdAt = createdAt.toEpochMillis() ?: System.currentTimeMillis(),
    updatedAt = updatedAt.toEpochMillis() ?: System.currentTimeMillis(),
    syncStatus = SyncStatus.SYNCED,
    deletedAt = deletedAt.toEpochMillis()
)

internal fun StockHoldingEntity.toRemote(userId: String) = RemoteStockHolding(
    id = id,
    userId = userId,
    ticker = ticker,
    companyName = companyName,
    takeProfit = takeProfit,
    cutLoss = cutLoss,
    notes = notes,
    createdAt = createdAt.toIsoTimestamp() ?: Instant.now().toString(),
    updatedAt = updatedAt.toIsoTimestamp() ?: Instant.now().toString(),
    syncStatus = SyncStatus.SYNCED.name,
    deletedAt = deletedAt.toIsoTimestamp()
)

internal fun RemoteStockHolding.toEntity() = StockHoldingEntity(
    id = id,
    ticker = ticker,
    companyName = companyName,
    takeProfit = takeProfit,
    cutLoss = cutLoss,
    notes = notes,
    createdAt = createdAt.toEpochMillis() ?: System.currentTimeMillis(),
    updatedAt = updatedAt.toEpochMillis() ?: System.currentTimeMillis(),
    syncStatus = SyncStatus.SYNCED,
    deletedAt = deletedAt.toEpochMillis()
)

internal fun StockTransactionEntity.toRemote(userId: String) = RemoteStockTransaction(
    id = id,
    userId = userId,
    holdingId = holdingId,
    type = type.name,
    date = date.toIsoTimestamp() ?: Instant.now().toString(),
    lots = lots,
    pricePerShare = pricePerShare,
    createdAt = createdAt.toIsoTimestamp() ?: Instant.now().toString(),
    updatedAt = updatedAt.toIsoTimestamp() ?: Instant.now().toString(),
    syncStatus = SyncStatus.SYNCED.name,
    deletedAt = deletedAt.toIsoTimestamp()
)

internal fun RemoteStockTransaction.toEntity() = StockTransactionEntity(
    id = id,
    holdingId = holdingId,
    type = runCatching { StockTransactionType.valueOf(type) }
        .getOrDefault(StockTransactionType.BUY),
    date = date.toEpochMillis() ?: System.currentTimeMillis(),
    lots = lots,
    pricePerShare = pricePerShare,
    createdAt = createdAt.toEpochMillis() ?: System.currentTimeMillis(),
    updatedAt = updatedAt.toEpochMillis() ?: System.currentTimeMillis(),
    syncStatus = SyncStatus.SYNCED,
    deletedAt = deletedAt.toEpochMillis()
)
