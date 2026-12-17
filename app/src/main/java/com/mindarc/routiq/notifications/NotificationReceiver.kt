package com.mindarc.routiq.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val dateStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val tomorrowDateStr = LocalDate.now().plusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)

        when (intent.action) {
            AlarmScheduler.ACTION_MORNING_REMINDER -> {
                NotificationHelper.showMorningSabhaNotification(context, dateStr)
            }
            AlarmScheduler.ACTION_EVENING_REMINDER -> {
                NotificationHelper.showEveningSabhaNotification(context, dateStr)
            }
            AlarmScheduler.ACTION_BREAKFAST_REMINDER -> {
                NotificationHelper.showBreakfastReminderNotification(context, tomorrowDateStr)
            }
        }
    }
}
