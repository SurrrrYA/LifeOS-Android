package com.lifeos.app.data.repository.backup

import androidx.room.withTransaction
import com.lifeos.app.data.local.database.LifeOSDatabase
import com.lifeos.app.data.local.seed.HolidaySeed
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataMaintenanceRepository @Inject constructor(
    private val db: LifeOSDatabase
) {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    suspend fun seedHolidaysIfEmpty() {
        val dao = db.holidayDao()
        if (dao.count() == 0) {
            dao.insertAll(HolidaySeed.holidays())
        }
    }

    suspend fun exportJson(): String {
        val payload = BackupPayload(
            tasks = db.taskDao().getAll(),
            notes = db.noteDao().getAll(),
            workItems = db.workDao().getAll(),
            milestones = db.milestoneDao().getAll(),
            projects = db.projectDao().getAll(),
            calendarEvents = db.calendarEventDao().getAll(),
            importantDates = db.importantDateDao().getAll(),
            holidays = db.holidayDao().getAll(),
            transactions = db.transactionDao().getAll(),
            learningTracks = db.learningTrackDao().getAll(),
            jobApplications = db.jobApplicationDao().getAll(),
            applicationEvents = db.applicationEventDao().getAll(),
            stockHoldings = db.stockHoldingDao().getAll(),
            stockTransactions = db.stockTransactionDao().getAll(),
            notifications = db.notificationDao().getAll()
        )
        return json.encodeToString(BackupPayload.serializer(), payload)
    }

    suspend fun importJson(raw: String) {
        val payload = json.decodeFromString(BackupPayload.serializer(), raw)
        db.withTransaction {
            clearAllTables()
            db.taskDao().upsertAll(payload.tasks)
            db.noteDao().upsertAll(payload.notes)
            db.workDao().upsertAll(payload.workItems)
            db.milestoneDao().upsertAll(payload.milestones)
            db.projectDao().upsertAll(payload.projects)
            db.calendarEventDao().upsertAll(payload.calendarEvents)
            db.importantDateDao().upsertAll(payload.importantDates)
            if (payload.holidays.isNotEmpty()) db.holidayDao().insertAll(payload.holidays)
            db.transactionDao().upsertAll(payload.transactions)
            db.learningTrackDao().upsertAll(payload.learningTracks)
            db.jobApplicationDao().upsertAll(payload.jobApplications)
            db.applicationEventDao().upsertAll(payload.applicationEvents)
            db.stockHoldingDao().upsertAll(payload.stockHoldings)
            db.stockTransactionDao().upsertAll(payload.stockTransactions)
            payload.notifications.forEach { db.notificationDao().upsert(it) }
        }
        seedHolidaysIfEmpty()
    }

    suspend fun deleteAllData() {
        db.withTransaction { clearAllTables() }
        seedHolidaysIfEmpty()
    }

    private suspend fun clearAllTables() {
        db.taskDao().clearAll()
        db.noteDao().clearAll()
        db.workDao().clearAll()
        db.milestoneDao().clearAll()
        db.projectDao().clearAll()
        db.calendarEventDao().clearAll()
        db.importantDateDao().clearAll()
        db.holidayDao().clearAll()
        db.transactionDao().clearAll()
        db.learningTrackDao().clearAll()
        db.jobApplicationDao().clearAll()
        db.applicationEventDao().clearAll()
        db.stockHoldingDao().clearAll()
        db.stockTransactionDao().clearAll()
        db.notificationDao().clearAll()
    }
}
