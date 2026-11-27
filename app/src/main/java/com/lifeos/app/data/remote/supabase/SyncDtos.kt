package com.lifeos.app.data.remote.supabase

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteTask(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    val title: String,
    val description: String = "",
    val category: String = "Umum",
    val priority: String = "MEDIUM",
    val status: String = "TODO",
    @SerialName("due_date") val dueDate: String? = null,
    @SerialName("work_item_id") val workItemId: String? = null,
    @SerialName("project_id") val projectId: String? = null,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("sync_status") val syncStatus: String = "SYNCED",
    @SerialName("deleted_at") val deletedAt: String? = null
)

@Serializable
data class RemoteNote(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    val title: String,
    val content: String = "",
    val category: String = "Umum",
    val tags: List<String> = emptyList(),
    @SerialName("is_pinned") val isPinned: Boolean = false,
    @SerialName("is_favorite") val isFavorite: Boolean = false,
    @SerialName("is_archived") val isArchived: Boolean = false,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("sync_status") val syncStatus: String = "SYNCED",
    @SerialName("deleted_at") val deletedAt: String? = null
)

@Serializable
data class RemoteProject(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    val name: String,
    val description: String = "",
    val category: String = "Umum",
    val status: String = "PLANNED",
    val priority: String = "MEDIUM",
    @SerialName("start_date") val startDate: String? = null,
    @SerialName("target_date") val targetDate: String? = null,
    @SerialName("github_url") val githubUrl: String = "",
    @SerialName("demo_url") val demoUrl: String = "",
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("sync_status") val syncStatus: String = "SYNCED",
    @SerialName("deleted_at") val deletedAt: String? = null
)

@Serializable
data class RemoteWorkItem(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    val name: String,
    val type: String = "OTHER",
    val organization: String = "",
    val description: String = "",
    val status: String = "PLANNED",
    @SerialName("start_date") val startDate: String? = null,
    @SerialName("end_date") val endDate: String? = null,
    @SerialName("target_outcome") val targetOutcome: String = "",
    val notes: String = "",
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("sync_status") val syncStatus: String = "SYNCED",
    @SerialName("deleted_at") val deletedAt: String? = null
)

@Serializable
internal data class PostgrestError(
    val message: String? = null,
    val code: String? = null,
    val details: String? = null,
    val hint: String? = null
)
