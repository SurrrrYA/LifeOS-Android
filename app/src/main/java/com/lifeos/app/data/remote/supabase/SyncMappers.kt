package com.lifeos.app.data.remote.supabase

import com.lifeos.app.data.local.entity.NoteEntity
import com.lifeos.app.data.local.entity.Priority
import com.lifeos.app.data.local.entity.ProjectEntity
import com.lifeos.app.data.local.entity.ProjectStatus
import com.lifeos.app.data.local.entity.SyncStatus
import com.lifeos.app.data.local.entity.TaskEntity
import com.lifeos.app.data.local.entity.TaskStatus
import com.lifeos.app.data.local.entity.WorkItemEntity
import com.lifeos.app.data.local.entity.WorkStatus
import com.lifeos.app.data.local.entity.WorkType
import java.time.Instant
import java.time.OffsetDateTime

internal fun Long?.toIsoTimestamp(): String? =
    this?.let { Instant.ofEpochMilli(it).toString() }

internal fun String?.toEpochMillis(): Long? =
    this?.let { value ->
        runCatching { Instant.parse(value).toEpochMilli() }.getOrElse {
            runCatching { OffsetDateTime.parse(value).toInstant().toEpochMilli() }.getOrDefault(0L)
        }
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
