package com.mindarc.routiq.domain.usecase

import com.mindarc.routiq.data.local.entity.LeaveEntity
import com.mindarc.routiq.domain.model.SabhaSession
import com.mindarc.routiq.domain.model.UserSettings
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class EvaluateLeaveCoverageUseCase {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun isSabhaOnLeave(
        date: LocalDate,
        session: SabhaSession,
        leaves: List<LeaveEntity>,
        settings: UserSettings
    ): Boolean {
        val serviceTime = when (session) {
            SabhaSession.MORNING -> settings.morningSabhaTime
            SabhaSession.EVENING -> settings.eveningSabhaTime
        }
        val serviceDateTime = LocalDateTime.of(date, serviceTime)
        return isServiceCoveredByLeaves(serviceDateTime, leaves)
    }

    fun isBreakfastOnLeave(
        date: LocalDate,
        leaves: List<LeaveEntity>,
        settings: UserSettings
    ): Boolean {
        val serviceDateTime = LocalDateTime.of(date, settings.breakfastServiceTime)
        return isServiceCoveredByLeaves(serviceDateTime, leaves)
    }

    private fun isServiceCoveredByLeaves(
        serviceDateTime: LocalDateTime,
        leaves: List<LeaveEntity>
    ): Boolean {
        for (leave in leaves) {
            try {
                val startDate = LocalDate.parse(leave.startDate, dateFormatter)
                val startTime = LocalTime.parse(leave.startTime, timeFormatter)
                val leaveStart = LocalDateTime.of(startDate, startTime)

                val endDate = LocalDate.parse(leave.endDate, dateFormatter)
                val endTime = LocalTime.parse(leave.endTime, timeFormatter)
                val leaveEnd = LocalDateTime.of(endDate, endTime)

                // Rule: Leave Start <= Service Time < Leave End
                if (!serviceDateTime.isBefore(leaveStart) && serviceDateTime.isBefore(leaveEnd)) {
                    return true
                }
            } catch (e: Exception) {
                // Ignore malformed leave
            }
        }
        return false
    }
}
