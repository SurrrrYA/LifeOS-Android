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
data class RemoteMilestone(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("work_item_id") val workItemId: String,
    val title: String,
    val description: String = "",
    @SerialName("due_date") val dueDate: String? = null,
    @SerialName("is_completed") val isCompleted: Boolean = false,
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("sync_status") val syncStatus: String = "SYNCED",
    @SerialName("deleted_at") val deletedAt: String? = null
)

@Serializable
data class RemoteCalendarEvent(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    val title: String,
    val category: String = "GENERAL",
    val location: String = "",
    @SerialName("start_at") val startAt: String,
    @SerialName("end_at") val endAt: String,
    val notes: String = "",
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("sync_status") val syncStatus: String = "SYNCED",
    @SerialName("deleted_at") val deletedAt: String? = null
)

@Serializable
data class RemoteImportantDate(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    val name: String,
    val category: String = "LAINNYA",
    val date: String,
    @SerialName("month_day") val monthDay: Int,
    @SerialName("birth_year") val birthYear: Int? = null,
    val notes: String = "",
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("sync_status") val syncStatus: String = "SYNCED",
    @SerialName("deleted_at") val deletedAt: String? = null
)

@Serializable
data class RemoteTransaction(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    val type: String = "EXPENSE",
    val amount: Long,
    val category: String = "Umum",
    val description: String = "",
    val date: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("sync_status") val syncStatus: String = "SYNCED",
    @SerialName("deleted_at") val deletedAt: String? = null
)

@Serializable
data class RemoteLearningTrack(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    val title: String,
    val topic: String = "",
    @SerialName("total_modules") val totalModules: Int = 0,
    @SerialName("completed_modules") val completedModules: Int = 0,
    val notes: String = "",
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("sync_status") val syncStatus: String = "SYNCED",
    @SerialName("deleted_at") val deletedAt: String? = null
)

@Serializable
data class RemoteJobApplication(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    val company: String,
    val position: String,
    val source: String = "",
    @SerialName("applied_date") val appliedDate: String,
    val status: String = "APPLIED",
    @SerialName("job_url") val jobUrl: String = "",
    val notes: String = "",
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("sync_status") val syncStatus: String = "SYNCED",
    @SerialName("deleted_at") val deletedAt: String? = null
)

@Serializable
data class RemoteApplicationEvent(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("application_id") val applicationId: String,
    val status: String,
    val note: String = "",
    @SerialName("event_date") val eventDate: String,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("sync_status") val syncStatus: String = "SYNCED",
    @SerialName("deleted_at") val deletedAt: String? = null
)

@Serializable
data class RemoteStockHolding(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    val ticker: String,
    @SerialName("company_name") val companyName: String = "",
    @SerialName("take_profit") val takeProfit: Double? = null,
    @SerialName("cut_loss") val cutLoss: Double? = null,
    val notes: String = "",
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("sync_status") val syncStatus: String = "SYNCED",
    @SerialName("deleted_at") val deletedAt: String? = null
)

@Serializable
data class RemoteStockTransaction(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("holding_id") val holdingId: String,
    val type: String = "BUY",
    val date: String,
    val lots: Int,
    @SerialName("price_per_share") val pricePerShare: Double,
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
