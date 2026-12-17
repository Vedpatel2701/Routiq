package com.mindarc.routiq.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.mindarc.routiq.domain.model.UserSettings
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object AlarmScheduler {

    const val ACTION_MORNING_REMINDER = "com.mindarc.routiq.ACTION_MORNING_REMINDER"
    const val ACTION_EVENING_REMINDER = "com.mindarc.routiq.ACTION_EVENING_REMINDER"
    const val ACTION_BREAKFAST_REMINDER = "com.mindarc.routiq.ACTION_BREAKFAST_REMINDER"

    private const val REQ_MORNING = 2001
    private const val REQ_EVENING = 2002
    private const val REQ_BREAKFAST = 2003

    fun scheduleAllReminders(context: Context, settings: UserSettings) {
        if (!settings.notificationsEnabled) {
            cancelAllReminders(context)
            return
        }

        scheduleDailyReminder(
            context = context,
            action = ACTION_MORNING_REMINDER,
            requestCode = REQ_MORNING,
            time = settings.morningReminderTime
        )

        scheduleDailyReminder(
            context = context,
            action = ACTION_EVENING_REMINDER,
            requestCode = REQ_EVENING,
            time = settings.eveningReminderTime
        )

        scheduleDailyReminder(
            context = context,
            action = ACTION_BREAKFAST_REMINDER,
            requestCode = REQ_BREAKFAST,
            time = settings.breakfastReminderTime
        )
    }

    private fun scheduleDailyReminder(
        context: Context,
        action: String,
        requestCode: Int,
        time: LocalTime
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, NotificationReceiver::class.java).apply {
            this.action = action
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        var triggerDateTime = LocalDateTime.of(LocalDate.now(), time)
        if (triggerDateTime.isBefore(LocalDateTime.now())) {
            triggerDateTime = triggerDateTime.plusDays(1)
        }

        val triggerAtMillis = triggerDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (e: Exception) {
            // Permission catch fallback
        }
    }

    fun cancelAllReminders(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val actions = listOf(
            ACTION_MORNING_REMINDER to REQ_MORNING,
            ACTION_EVENING_REMINDER to REQ_EVENING,
            ACTION_BREAKFAST_REMINDER to REQ_BREAKFAST
        )

        for ((action, reqCode) in actions) {
            val intent = Intent(context, NotificationReceiver::class.java).apply {
                this.action = action
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
    }
}
