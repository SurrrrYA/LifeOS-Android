package com.lifeos.app.core.util

import com.lifeos.app.data.local.entity.ApplicationStatus
import com.lifeos.app.data.local.entity.EventCategory
import com.lifeos.app.data.local.entity.ImportantDateCategory
import com.lifeos.app.data.local.entity.Priority
import com.lifeos.app.data.local.entity.ProjectStatus
import com.lifeos.app.data.local.entity.ReminderType
import com.lifeos.app.data.local.entity.StockTransactionType
import com.lifeos.app.data.local.entity.TaskStatus
import com.lifeos.app.data.local.entity.TransactionType
import com.lifeos.app.data.local.entity.WorkStatus
import com.lifeos.app.data.local.entity.WorkType

fun TaskStatus.label(): String = when (this) {
    TaskStatus.TODO -> "Akan dikerjakan"
    TaskStatus.IN_PROGRESS -> "Dikerjakan"
    TaskStatus.COMPLETED -> "Selesai"
    TaskStatus.CANCELLED -> "Dibatalkan"
}

fun TaskStatus.shortLabel(): String = when (this) {
    TaskStatus.TODO -> "Todo"
    TaskStatus.IN_PROGRESS -> "Proses"
    TaskStatus.COMPLETED -> "Selesai"
    TaskStatus.CANCELLED -> "Batal"
}

fun Priority.label(): String = when (this) {
    Priority.LOW -> "Rendah"
    Priority.MEDIUM -> "Sedang"
    Priority.HIGH -> "Tinggi"
    Priority.URGENT -> "Mendesak"
}

fun WorkType.label(): String = when (this) {
    WorkType.INTERNSHIP -> "Magang"
    WorkType.FULL_TIME -> "Full-time"
    WorkType.PART_TIME -> "Part-time"
    WorkType.FREELANCE -> "Freelance"
    WorkType.ORGANIZATION -> "Organisasi"
    WorkType.OTHER -> "Lainnya"
}

fun WorkStatus.label(): String = when (this) {
    WorkStatus.PLANNED -> "Direncanakan"
    WorkStatus.ACTIVE -> "Aktif"
    WorkStatus.ON_HOLD -> "Ditunda"
    WorkStatus.COMPLETED -> "Selesai"
    WorkStatus.CANCELLED -> "Dibatalkan"
}

fun ProjectStatus.label(): String = when (this) {
    ProjectStatus.PLANNED -> "Direncanakan"
    ProjectStatus.IN_PROGRESS -> "Dikerjakan"
    ProjectStatus.ON_HOLD -> "Ditunda"
    ProjectStatus.COMPLETED -> "Selesai"
    ProjectStatus.ARCHIVED -> "Diarsipkan"
}

fun EventCategory.label(): String = when (this) {
    EventCategory.GENERAL -> "Umum"
    EventCategory.WORK -> "Pekerjaan"
    EventCategory.MEETING -> "Rapat"
    EventCategory.INTERVIEW -> "Interview"
    EventCategory.LEARNING -> "Pembelajaran"
    EventCategory.PERSONAL -> "Pribadi"
}

fun ImportantDateCategory.label(): String = when (this) {
    ImportantDateCategory.KELUARGA -> "Keluarga"
    ImportantDateCategory.TEMAN -> "Teman"
    ImportantDateCategory.PASANGAN -> "Pasangan"
    ImportantDateCategory.PENTING -> "Penting"
    ImportantDateCategory.LAINNYA -> "Lainnya"
}

fun ApplicationStatus.label(): String = when (this) {
    ApplicationStatus.WISHLIST -> "Wishlist"
    ApplicationStatus.APPLIED -> "Dilamar"
    ApplicationStatus.SCREENING -> "Screening"
    ApplicationStatus.INTERVIEW -> "Interview"
    ApplicationStatus.TECHNICAL_TEST -> "Tes Teknis"
    ApplicationStatus.OFFERING -> "Penawaran"
    ApplicationStatus.ACCEPTED -> "Diterima"
    ApplicationStatus.REJECTED -> "Ditolak"
    ApplicationStatus.WITHDRAWN -> "Ditarik"
}

fun ApplicationStatus.isActiveProcess(): Boolean = this !in listOf(
    ApplicationStatus.ACCEPTED,
    ApplicationStatus.REJECTED,
    ApplicationStatus.WITHDRAWN
)

fun TransactionType.label(): String = when (this) {
    TransactionType.INCOME -> "Pemasukan"
    TransactionType.EXPENSE -> "Pengeluaran"
}

fun StockTransactionType.label(): String = when (this) {
    StockTransactionType.BUY -> "Beli"
    StockTransactionType.SELL -> "Jual"
}

fun ReminderType.label(): String = when (this) {
    ReminderType.TASK -> "Tugas"
    ReminderType.EVENT -> "Agenda"
    ReminderType.BIRTHDAY -> "Ulang tahun"
    ReminderType.INTERVIEW -> "Interview"
    ReminderType.GENERAL -> "Pengingat"
}
