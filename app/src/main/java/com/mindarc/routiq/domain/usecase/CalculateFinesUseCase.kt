package com.mindarc.routiq.domain.usecase

import com.mindarc.routiq.data.local.entity.AttendanceEntity
import com.mindarc.routiq.data.local.entity.LeaveEntity
import com.mindarc.routiq.domain.model.AttendanceStatus
import com.mindarc.routiq.domain.model.SabhaSession
import com.mindarc.routiq.domain.model.UserSettings
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

data class SabhaFineResult(
    val session: SabhaSession,
    val totalScheduled: Int,
    val leaveCount: Int,
    val eligibleCount: Int,
    val absentCount: Int,
    val presentCount: Int,
    val pendingCount: Int,
    val absencePercentage: Double,
    val finePerAbsence: Double,
    val totalFine: Double
)

data class MonthlyFineSummary(
    val yearMonth: YearMonth,
    val morningResult: SabhaFineResult,
    val eveningResult: SabhaFineResult,
    val totalSabhaFine: Double,
    val overallAttendancePct: Double
)

class CalculateFinesUseCase(
    private val evaluateLeaveCoverageUseCase: EvaluateLeaveCoverageUseCase = EvaluateLeaveCoverageUseCase()
) {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun calculateMonthlyFine(
        yearMonth: YearMonth,
        attendances: List<AttendanceEntity>,
        leaves: List<LeaveEntity>,
        settings: UserSettings,
        currentDate: LocalDate = LocalDate.now()
    ): MonthlyFineSummary {
        val daysInMonth = yearMonth.lengthOfMonth()
        val morningResult = calculateForSession(
            yearMonth = yearMonth,
            session = SabhaSession.MORNING,
            daysInMonth = daysInMonth,
            attendances = attendances,
            leaves = leaves,
            settings = settings,
            currentDate = currentDate
        )
        val eveningResult = calculateForSession(
            yearMonth = yearMonth,
            session = SabhaSession.EVENING,
            daysInMonth = daysInMonth,
            attendances = attendances,
            leaves = leaves,
            settings = settings,
            currentDate = currentDate
        )

        val totalSabhaFine = morningResult.totalFine + eveningResult.totalFine

        val totalEligible = morningResult.eligibleCount + eveningResult.eligibleCount
        val totalPresent = morningResult.presentCount + eveningResult.presentCount

        val overallAttendancePct = if (totalEligible > 0) {
            (totalPresent.toDouble() / totalEligible.toDouble()) * 100.0
        } else {
            100.0
        }

        return MonthlyFineSummary(
            yearMonth = yearMonth,
            morningResult = morningResult,
            eveningResult = eveningResult,
            totalSabhaFine = totalSabhaFine,
            overallAttendancePct = overallAttendancePct
        )
    }

    private fun calculateForSession(
        yearMonth: YearMonth,
        session: SabhaSession,
        daysInMonth: Int,
        attendances: List<AttendanceEntity>,
        leaves: List<LeaveEntity>,
        settings: UserSettings,
        currentDate: LocalDate
    ): SabhaFineResult {
        var leaveCount = 0
        var absentCount = 0
        var presentCount = 0
        var pendingCount = 0

        // Build a map of date to attendance record for fast lookup
        val attendanceMap = attendances
            .filter { it.session == session.name }
            .associateBy { it.date }

        // Only count scheduled sessions up to today if looking at current month, or all days if past month
        val daysToConsider = if (yearMonth == YearMonth.from(currentDate)) {
            currentDate.dayOfMonth.coerceAtMost(daysInMonth)
        } else {
            daysInMonth
        }

        for (day in 1..daysToConsider) {
            val date = yearMonth.atDay(day)
            val dateStr = date.format(dateFormatter)

            val isCoveredByLeave = evaluateLeaveCoverageUseCase.isSabhaOnLeave(date, session, leaves, settings)
            val record = attendanceMap[dateStr]

            if (isCoveredByLeave || record?.status == AttendanceStatus.LEAVE.name) {
                leaveCount++
            } else if (record != null) {
                when (record.status) {
                    AttendanceStatus.PRESENT.name -> presentCount++
                    AttendanceStatus.ABSENT.name -> absentCount++
                    AttendanceStatus.PENDING.name -> pendingCount++
                    AttendanceStatus.LEAVE.name -> leaveCount++
                }
            } else {
                pendingCount++
            }
        }

        val totalScheduled = daysToConsider
        val eligibleCount = (totalScheduled - leaveCount).coerceAtLeast(0)

        val absencePercentage = if (eligibleCount > 0) {
            (absentCount.toDouble() / eligibleCount.toDouble()) * 100.0
        } else {
            0.0
        }

        val finePerAbsence = determineFinePerAbsence(session, absencePercentage, settings)
        val totalFine = absentCount * finePerAbsence

        return SabhaFineResult(
            session = session,
            totalScheduled = totalScheduled,
            leaveCount = leaveCount,
            eligibleCount = eligibleCount,
            absentCount = absentCount,
            presentCount = presentCount,
            pendingCount = pendingCount,
            absencePercentage = absencePercentage,
            finePerAbsence = finePerAbsence,
            totalFine = totalFine
        )
    }

    private fun determineFinePerAbsence(
        session: SabhaSession,
        absencePct: Double,
        settings: UserSettings
    ): Double {
        return when (session) {
            SabhaSession.MORNING -> {
                when {
                    absencePct < settings.morningTier1ThresholdPct -> settings.morningTier1Fine
                    absencePct < settings.morningTier2ThresholdPct -> settings.morningTier2Fine
                    else -> settings.morningTier3Fine
                }
            }
            SabhaSession.EVENING -> {
                when {
                    absencePct < settings.eveningTier1ThresholdPct -> settings.eveningTier1Fine
                    absencePct < settings.eveningTier2ThresholdPct -> settings.eveningTier2Fine
                    else -> settings.eveningTier3Fine
                }
            }
        }
    }
}
