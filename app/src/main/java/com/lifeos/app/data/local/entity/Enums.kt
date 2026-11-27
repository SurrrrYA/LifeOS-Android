package com.lifeos.app.data.local.entity

enum class SyncStatus { SYNCED, PENDING, DELETED }

enum class TaskStatus { TODO, IN_PROGRESS, COMPLETED, CANCELLED }

enum class Priority { LOW, MEDIUM, HIGH, URGENT }

enum class WorkType { INTERNSHIP, FULL_TIME, PART_TIME, FREELANCE, ORGANIZATION, OTHER }

enum class WorkStatus { PLANNED, ACTIVE, ON_HOLD, COMPLETED, CANCELLED }

enum class ProjectStatus { PLANNED, IN_PROGRESS, ON_HOLD, COMPLETED, ARCHIVED }

enum class EventCategory { GENERAL, WORK, MEETING, INTERVIEW, LEARNING, PERSONAL }

enum class ImportantDateCategory { KELUARGA, TEMAN, PASANGAN, PENTING, LAINNYA }

enum class TransactionType { INCOME, EXPENSE }

enum class ApplicationStatus {
    WISHLIST, APPLIED, SCREENING, INTERVIEW, TECHNICAL_TEST, OFFERING, ACCEPTED, REJECTED, WITHDRAWN
}

enum class StockTransactionType { BUY, SELL }

enum class ReminderType { TASK, EVENT, BIRTHDAY, INTERVIEW, GENERAL }
