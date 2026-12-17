package com.mindarc.routiq.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mindarc.routiq.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            NotificationHelper.createNotificationChannels(context)
            val preferencesRepository = UserPreferencesRepository(context)
            CoroutineScope(Dispatchers.IO).launch {
                val settings = preferencesRepository.userSettingsFlow.first()
                AlarmScheduler.scheduleAllReminders(context, settings)
            }
        }
    }
}
