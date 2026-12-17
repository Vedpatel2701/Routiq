package com.mindarc.routiq

import android.app.Application
import com.mindarc.routiq.data.local.RoutiqDatabase
import com.mindarc.routiq.data.preferences.UserPreferencesRepository
import com.mindarc.routiq.data.repository.RoutiqRepository
import com.mindarc.routiq.notifications.AlarmScheduler
import com.mindarc.routiq.notifications.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class RoutiqApplication : Application() {

    lateinit var database: RoutiqDatabase
        private set

    lateinit var preferencesRepository: UserPreferencesRepository
        private set

    lateinit var repository: RoutiqRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = RoutiqDatabase.getDatabase(this)
        preferencesRepository = UserPreferencesRepository(this)
        repository = RoutiqRepository(
            attendanceDao = database.attendanceDao(),
            leaveDao = database.leaveDao(),
            breakfastDao = database.breakfastDao(),
            preferencesRepository = preferencesRepository
        )

        NotificationHelper.createNotificationChannels(this)

        CoroutineScope(Dispatchers.IO).launch {
            val settings = preferencesRepository.userSettingsFlow.first()
            AlarmScheduler.scheduleAllReminders(this@RoutiqApplication, settings)
        }
    }
}
