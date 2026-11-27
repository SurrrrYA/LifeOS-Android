package com.lifeos.app.di

import android.content.Context
import androidx.room.Room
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
import com.lifeos.app.data.local.database.LifeOSDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LifeOSDatabase =
        Room.databaseBuilder(context, LifeOSDatabase::class.java, "lifeos.db").build()

    @Provides
    fun provideTaskDao(db: LifeOSDatabase): TaskDao = db.taskDao()

    @Provides
    fun provideNoteDao(db: LifeOSDatabase): NoteDao = db.noteDao()

    @Provides
    fun provideWorkDao(db: LifeOSDatabase): WorkDao = db.workDao()

    @Provides
    fun provideMilestoneDao(db: LifeOSDatabase): MilestoneDao = db.milestoneDao()

    @Provides
    fun provideProjectDao(db: LifeOSDatabase): ProjectDao = db.projectDao()

    @Provides
    fun provideCalendarEventDao(db: LifeOSDatabase): CalendarEventDao = db.calendarEventDao()

    @Provides
    fun provideHolidayDao(db: LifeOSDatabase): HolidayDao = db.holidayDao()

    @Provides
    fun provideImportantDateDao(db: LifeOSDatabase): ImportantDateDao = db.importantDateDao()

    @Provides
    fun provideTransactionDao(db: LifeOSDatabase): TransactionDao = db.transactionDao()

    @Provides
    fun provideLearningTrackDao(db: LifeOSDatabase): LearningTrackDao = db.learningTrackDao()

    @Provides
    fun provideJobApplicationDao(db: LifeOSDatabase): JobApplicationDao = db.jobApplicationDao()

    @Provides
    fun provideApplicationEventDao(db: LifeOSDatabase): ApplicationEventDao = db.applicationEventDao()

    @Provides
    fun provideStockHoldingDao(db: LifeOSDatabase): StockHoldingDao = db.stockHoldingDao()

    @Provides
    fun provideStockTransactionDao(db: LifeOSDatabase): StockTransactionDao = db.stockTransactionDao()

    @Provides
    fun provideNotificationDao(db: LifeOSDatabase): NotificationDao = db.notificationDao()
}
