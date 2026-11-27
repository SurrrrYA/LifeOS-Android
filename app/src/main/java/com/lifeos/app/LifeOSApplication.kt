package com.lifeos.app

import android.app.Application
import com.lifeos.app.core.notification.NotificationChannels
import com.lifeos.app.core.notification.NotificationScheduler
import com.lifeos.app.data.sync.SyncScheduler
import com.lifeos.app.data.repository.backup.DataMaintenanceRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class LifeOSApplication : Application() {

    @Inject
    lateinit var maintenanceRepository: DataMaintenanceRepository

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.ensure(this)
        NotificationScheduler.schedule(this)
        SyncScheduler.schedule(this)
        applicationScope.launch {
            maintenanceRepository.seedHolidaysIfEmpty()
        }
    }
}
