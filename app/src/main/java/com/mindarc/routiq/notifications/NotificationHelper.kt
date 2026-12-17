package com.mindarc.routiq.notifications

import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.mindarc.routiq.MainActivity

object NotificationHelper {

    const val CHANNEL_ID_ATTENDANCE = "routiq_attendance_channel"
    const val CHANNEL_ID_BREAKFAST = "routiq_breakfast_channel"

    const val EXTRA_NAV_TARGET = "nav_target"
    const val EXTRA_SESSION = "session"
    const val EXTRA_DATE = "date"

    const val NAV_ATTENDANCE = "attendance"
    const val NAV_BREAKFAST = "breakfast"

    const val NOTIF_ID_MORNING = 1001
    const val NOTIF_ID_EVENING = 1002
    const val NOTIF_ID_BREAKFAST = 1003

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val attendanceChannel = NotificationChannel(
                CHANNEL_ID_ATTENDANCE,
                "Sabha Attendance Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders to mark Morning and Evening Sabha attendance"
                enableVibration(true)
            }

            val breakfastChannel = NotificationChannel(
                CHANNEL_ID_BREAKFAST,
                "Breakfast Selection Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders to select tomorrow's breakfast before deadline"
            }

            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(attendanceChannel)
            notificationManager.createNotificationChannel(breakfastChannel)
        }
    }

    fun showMorningSabhaNotification(context: Context, dateStr: String) {
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_TARGET, NAV_ATTENDANCE)
            putExtra(EXTRA_SESSION, "MORNING")
            putExtra(EXTRA_DATE, dateStr)
        }

        val pendingTapIntent = PendingIntent.getActivity(
            context,
            NOTIF_ID_MORNING,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Actions
        val presentIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_MARK_ATTENDANCE
            putExtra(EXTRA_SESSION, "MORNING")
            putExtra(EXTRA_DATE, dateStr)
            putExtra(NotificationActionReceiver.EXTRA_STATUS, "PRESENT")
        }
        val presentPending = PendingIntent.getBroadcast(
            context,
            NOTIF_ID_MORNING + 1,
            presentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val absentIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_MARK_ATTENDANCE
            putExtra(EXTRA_SESSION, "MORNING")
            putExtra(EXTRA_DATE, dateStr)
            putExtra(NotificationActionReceiver.EXTRA_STATUS, "ABSENT")
        }
        val absentPending = PendingIntent.getBroadcast(
            context,
            NOTIF_ID_MORNING + 2,
            absentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val leaveIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_MARK_ATTENDANCE
            putExtra(EXTRA_SESSION, "MORNING")
            putExtra(EXTRA_DATE, dateStr)
            putExtra(NotificationActionReceiver.EXTRA_STATUS, "LEAVE")
        }
        val leavePending = PendingIntent.getBroadcast(
            context,
            NOTIF_ID_MORNING + 3,
            leaveIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_ATTENDANCE)
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentTitle("Morning Sabha Attendance")
            .setContentText("Did you attend today's Morning Sabha? Tap to respond.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingTapIntent)
            .addAction(R.drawable.ic_input_add, "Present", presentPending)
            .addAction(R.drawable.ic_delete, "Absent", absentPending)
            .addAction(R.drawable.ic_menu_today, "Leave", leavePending)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIF_ID_MORNING, builder.build())
    }

    fun showEveningSabhaNotification(context: Context, dateStr: String) {
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_TARGET, NAV_ATTENDANCE)
            putExtra(EXTRA_SESSION, "EVENING")
            putExtra(EXTRA_DATE, dateStr)
        }

        val pendingTapIntent = PendingIntent.getActivity(
            context,
            NOTIF_ID_EVENING,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Actions
        val presentIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_MARK_ATTENDANCE
            putExtra(EXTRA_SESSION, "EVENING")
            putExtra(EXTRA_DATE, dateStr)
            putExtra(NotificationActionReceiver.EXTRA_STATUS, "PRESENT")
        }
        val presentPending = PendingIntent.getBroadcast(
            context,
            NOTIF_ID_EVENING + 1,
            presentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val absentIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_MARK_ATTENDANCE
            putExtra(EXTRA_SESSION, "EVENING")
            putExtra(EXTRA_DATE, dateStr)
            putExtra(NotificationActionReceiver.EXTRA_STATUS, "ABSENT")
        }
        val absentPending = PendingIntent.getBroadcast(
            context,
            NOTIF_ID_EVENING + 2,
            absentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val leaveIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_MARK_ATTENDANCE
            putExtra(EXTRA_SESSION, "EVENING")
            putExtra(EXTRA_DATE, dateStr)
            putExtra(NotificationActionReceiver.EXTRA_STATUS, "LEAVE")
        }
        val leavePending = PendingIntent.getBroadcast(
            context,
            NOTIF_ID_EVENING + 3,
            leaveIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_ATTENDANCE)
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentTitle("Evening Sabha Attendance")
            .setContentText("Did you attend today's Evening Sabha? Tap to respond.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingTapIntent)
            .addAction(R.drawable.ic_input_add, "Present", presentPending)
            .addAction(R.drawable.ic_delete, "Absent", absentPending)
            .addAction(R.drawable.ic_menu_today, "Leave", leavePending)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIF_ID_EVENING, builder.build())
    }

    fun showBreakfastReminderNotification(context: Context, tomorrowDateStr: String) {
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_TARGET, NAV_BREAKFAST)
            putExtra(EXTRA_DATE, tomorrowDateStr)
        }

        val pendingTapIntent = PendingIntent.getActivity(
            context,
            NOTIF_ID_BREAKFAST,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Actions
        val yesIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_MARK_BREAKFAST
            putExtra(EXTRA_DATE, tomorrowDateStr)
            putExtra(NotificationActionReceiver.EXTRA_STATUS, "YES")
        }
        val yesPending = PendingIntent.getBroadcast(
            context,
            NOTIF_ID_BREAKFAST + 1,
            yesIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val noIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationActionReceiver.ACTION_MARK_BREAKFAST
            putExtra(EXTRA_DATE, tomorrowDateStr)
            putExtra(NotificationActionReceiver.EXTRA_STATUS, "NO")
        }
        val noPending = PendingIntent.getBroadcast(
            context,
            NOTIF_ID_BREAKFAST + 2,
            noIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID_BREAKFAST)
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentTitle("Tomorrow's Breakfast Selection")
            .setContentText("Will you have breakfast tomorrow? Tap Yes or Skip.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingTapIntent)
            .addAction(R.drawable.ic_input_add, "Yes (₹25)", yesPending)
            .addAction(R.drawable.ic_delete, "Skip (₹0)", noPending)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIF_ID_BREAKFAST, builder.build())
    }
}
