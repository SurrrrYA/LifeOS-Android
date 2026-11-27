package com.lifeos.app.di

import com.lifeos.app.data.repository.birthday.ImportantDateRepositoryImpl
import com.lifeos.app.data.repository.calendar.CalendarRepositoryImpl
import com.lifeos.app.data.repository.career.CareerRepositoryImpl
import com.lifeos.app.data.repository.finance.FinanceRepositoryImpl
import com.lifeos.app.data.repository.investment.InvestmentRepositoryImpl
import com.lifeos.app.data.repository.learning.LearningRepositoryImpl
import com.lifeos.app.data.repository.note.NoteRepositoryImpl
import com.lifeos.app.data.repository.notification.NotificationRepositoryImpl
import com.lifeos.app.data.repository.project.ProjectRepositoryImpl
import com.lifeos.app.data.repository.task.TaskRepositoryImpl
import com.lifeos.app.data.repository.work.WorkRepositoryImpl
import com.lifeos.app.domain.repository.CalendarRepository
import com.lifeos.app.domain.repository.CareerRepository
import com.lifeos.app.domain.repository.FinanceRepository
import com.lifeos.app.domain.repository.ImportantDateRepository
import com.lifeos.app.domain.repository.InvestmentRepository
import com.lifeos.app.domain.repository.LearningRepository
import com.lifeos.app.domain.repository.NoteRepository
import com.lifeos.app.domain.repository.NotificationRepository
import com.lifeos.app.domain.repository.ProjectRepository
import com.lifeos.app.domain.repository.TaskRepository
import com.lifeos.app.domain.repository.WorkRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository

    @Binds
    @Singleton
    abstract fun bindNoteRepository(impl: NoteRepositoryImpl): NoteRepository

    @Binds
    @Singleton
    abstract fun bindWorkRepository(impl: WorkRepositoryImpl): WorkRepository

    @Binds
    @Singleton
    abstract fun bindProjectRepository(impl: ProjectRepositoryImpl): ProjectRepository

    @Binds
    @Singleton
    abstract fun bindCalendarRepository(impl: CalendarRepositoryImpl): CalendarRepository

    @Binds
    @Singleton
    abstract fun bindImportantDateRepository(impl: ImportantDateRepositoryImpl): ImportantDateRepository

    @Binds
    @Singleton
    abstract fun bindFinanceRepository(impl: FinanceRepositoryImpl): FinanceRepository

    @Binds
    @Singleton
    abstract fun bindLearningRepository(impl: LearningRepositoryImpl): LearningRepository

    @Binds
    @Singleton
    abstract fun bindCareerRepository(impl: CareerRepositoryImpl): CareerRepository

    @Binds
    @Singleton
    abstract fun bindInvestmentRepository(impl: InvestmentRepositoryImpl): InvestmentRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(impl: NotificationRepositoryImpl): NotificationRepository
}
