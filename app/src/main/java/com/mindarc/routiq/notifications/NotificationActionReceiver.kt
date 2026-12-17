package com.mindarc.routiq.notifications

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.mindarc.routiq.RoutiqApplication
import com.mindarc.routiq.domain.model.AttendanceStatus
import com.mindarc.routiq.domain.model.SabhaSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

class NotificationActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_MARK_ATTENDANCE = "com.mindarc.routiq.ACTION_MARK_ATTENDANCE"
        const val ACTION_MARK_BREAKFAST = "com.mindarc.routiq.ACTION_MARK_BREAKFAST"

        const val EXTRA_STATUS = "status"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as RoutiqApplication
        val repository = app.repository
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_MARK_ATTENDANCE -> {
                        val sessionStr = intent.getStringExtra(NotificationHelper.EXTRA_SESSION) ?: "MORNING"
                        val dateStr = intent.getStringExtra(NotificationHelper.EXTRA_DATE) ?: LocalDate.now().toString()
                        val statusStr = intent.getStringExtra(EXTRA_STATUS) ?: "PRESENT"

                        val session = SabhaSession.valueOf(sessionStr)
                        val date = LocalDate.parse(dateStr)
                        val status = AttendanceStatus.valueOf(statusStr)

                        repository.recordAttendance(date, session, status, null)

                        val notifId = if (session == SabhaSession.MORNING) NotificationHelper.NOTIF_ID_MORNING else NotificationHelper.NOTIF_ID_EVENING
                        val notifManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                        notifManager.cancel(notifId)
                    }
                    ACTION_MARK_BREAKFAST -> {
                        val dateStr = intent.getStringExtra(NotificationHelper.EXTRA_DATE) ?: LocalDate.now().plusDays(1).toString()
                        val status = intent.getStringExtra(EXTRA_STATUS) ?: "YES"
                        val date = LocalDate.parse(dateStr)
                        val settings = repository.userSettingsFlow.first()

                        repository.recordBreakfastSelection(date, status, settings)

                        val notifManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                        notifManager.cancel(NotificationHelper.NOTIF_ID_BREAKFAST)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
