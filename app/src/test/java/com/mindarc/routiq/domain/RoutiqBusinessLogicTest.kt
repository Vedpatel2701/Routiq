package com.mindarc.routiq.domain

import com.mindarc.routiq.data.local.entity.AttendanceEntity
import com.mindarc.routiq.data.local.entity.LeaveEntity
import com.mindarc.routiq.domain.model.AttendanceStatus
import com.mindarc.routiq.domain.model.SabhaSession
import com.mindarc.routiq.domain.model.UserSettings
import com.mindarc.routiq.domain.usecase.CalculateFinesUseCase
import com.mindarc.routiq.domain.usecase.EvaluateLeaveCoverageUseCase
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

class RoutiqBusinessLogicTest {

    private val evaluateLeaveCoverageUseCase = EvaluateLeaveCoverageUseCase()
    private val calculateFinesUseCase = CalculateFinesUseCase(evaluateLeaveCoverageUseCase)
    private val defaultSettings = UserSettings() // Morning 07:30, Evening 19:00, Breakfast 08:30, Deadline 14:00

    @Test
    fun testBreakfastCutoffAt137PM() {
        // Today is 17 Dec 2026 at 1:37 PM (13:37)
        val now137pm = LocalDateTime.of(2026, 12, 17, 13, 37)

        // 1. Tomorrow's breakfast (18 Dec 2026):
        // Deadline is 17 Dec at 14:00 (2:00 PM). At 1:37 PM today, 18 Dec breakfast MUST BE EDITABLE (isLocked = false)!
        val deadlineTomorrow = LocalDateTime.of(LocalDate.of(2026, 12, 18).minusDays(1), defaultSettings.breakfastDeadlineTime)
        val isTomorrowLocked = !now137pm.isBefore(deadlineTomorrow)
        assertFalse("At 1:37 PM today, tomorrow's breakfast MUST NOT be locked", isTomorrowLocked)

        // 2. Today's breakfast (17 Dec 2026):
        // Deadline was 16 Dec at 14:00. At 1:37 PM today, 17 Dec breakfast IS LOCKED (isLocked = true).
        val deadlineToday = LocalDateTime.of(LocalDate.of(2026, 12, 17).minusDays(1), defaultSettings.breakfastDeadlineTime)
        val isTodayLocked = !now137pm.isBefore(deadlineToday)
        assertTrue("Today's breakfast is locked because cutoff was yesterday at 2 PM", isTodayLocked)

        // 3. Exactly at 2:00 PM (14:00) on 17 Dec:
        val now200pm = LocalDateTime.of(2026, 12, 17, 14, 0)
        val isTomorrowLockedAt2pm = !now200pm.isBefore(deadlineTomorrow)
        assertTrue("At exactly 2:00 PM today, tomorrow's breakfast MUST become locked", isTomorrowLockedAt2pm)
    }

    @Test
    fun testBreakfastLockingLogic() {
        // Selection for date D (e.g. 2026-12-19)
        val dateD = LocalDate.of(2026, 12, 19)

        // Deadline is 2:00 PM on D-1 (2026-12-18 14:00)
        val beforeDeadline = LocalDateTime.of(2026, 12, 18, 13, 59)
        val exactDeadline = LocalDateTime.of(2026, 12, 18, 14, 0)
        val afterDeadline = LocalDateTime.of(2026, 12, 18, 14, 1)
        val sameDay = LocalDateTime.of(2026, 12, 19, 8, 0)

        // Rule check: deadline = D-1 at 14:00
        val deadlineDateTime = LocalDateTime.of(dateD.minusDays(1), defaultSettings.breakfastDeadlineTime)

        assertFalse("Before 2 PM on D-1 should NOT be locked", !beforeDeadline.isBefore(deadlineDateTime))
        assertTrue("At 2 PM on D-1 SHOULD be locked", !exactDeadline.isBefore(deadlineDateTime))
        assertTrue("After 2 PM on D-1 SHOULD be locked", !afterDeadline.isBefore(deadlineDateTime))
        assertTrue("Same day SHOULD be locked", !sameDay.isBefore(deadlineDateTime))
    }

    @Test
    fun testMultiDayLeaveCoverage() {
        // Leave from 18 Dec 12:30 PM to 22 Dec 12:30 PM
        val leave = LeaveEntity(
            id = 1,
            startDate = "2026-12-18",
            startTime = "12:30",
            endDate = "2026-12-22",
            endTime = "12:30",
            reason = "Conference"
        )
        val leaves = listOf(leave)

        // 18 Dec Morning Sabha (07:30 AM) -> Normal (False)
        assertFalse(evaluateLeaveCoverageUseCase.isSabhaOnLeave(LocalDate.of(2026, 12, 18), SabhaSession.MORNING, leaves, defaultSettings))
        // 18 Dec Evening Sabha (19:00 PM) -> Covered by leave (True)
        assertTrue(evaluateLeaveCoverageUseCase.isSabhaOnLeave(LocalDate.of(2026, 12, 18), SabhaSession.EVENING, leaves, defaultSettings))

        // 19-21 Dec -> All Covered
        for (day in 19..21) {
            val d = LocalDate.of(2026, 12, day)
            assertTrue(evaluateLeaveCoverageUseCase.isBreakfastOnLeave(d, leaves, defaultSettings))
            assertTrue(evaluateLeaveCoverageUseCase.isSabhaOnLeave(d, SabhaSession.MORNING, leaves, defaultSettings))
            assertTrue(evaluateLeaveCoverageUseCase.isSabhaOnLeave(d, SabhaSession.EVENING, leaves, defaultSettings))
        }

        // 22 Dec Breakfast (08:30 AM < 12:30 PM) -> Covered
        assertTrue(evaluateLeaveCoverageUseCase.isBreakfastOnLeave(LocalDate.of(2026, 12, 22), leaves, defaultSettings))
        // 22 Dec Morning Sabha (07:30 AM < 12:30 PM) -> Covered
        assertTrue(evaluateLeaveCoverageUseCase.isSabhaOnLeave(LocalDate.of(2026, 12, 22), SabhaSession.MORNING, leaves, defaultSettings))
        // 22 Dec Evening Sabha (19:00 PM >= 12:30 PM) -> Normal (False)
        assertFalse(evaluateLeaveCoverageUseCase.isSabhaOnLeave(LocalDate.of(2026, 12, 22), SabhaSession.EVENING, leaves, defaultSettings))
    }

    @Test
    fun testRetroactiveFineCalculation() {
        val yearMonth = YearMonth.of(2026, 11) // 30 days
        val currentDate = LocalDate.of(2026, 12, 1)

        // 10 absences out of 30 eligible = 33.3% (< 50% => ₹3 / absent) -> Fine = ₹30
        val attendances = mutableListOf<AttendanceEntity>()
        for (d in 1..10) {
            attendances.add(AttendanceEntity(date = "2026-11-%02d".format(d), session = SabhaSession.MORNING.name, status = AttendanceStatus.ABSENT.name))
        }
        for (d in 11..30) {
            attendances.add(AttendanceEntity(date = "2026-11-%02d".format(d), session = SabhaSession.MORNING.name, status = AttendanceStatus.PRESENT.name))
        }

        val initialSummary = calculateFinesUseCase.calculateMonthlyFine(yearMonth, attendances, emptyList(), defaultSettings, currentDate)
        assertEquals(30.0, initialSummary.morningResult.totalFine, 0.01)
        assertEquals(3.0, initialSummary.morningResult.finePerAbsence, 0.01)

        // Now edit past attendance: add 5 more absences (total 15 absences out of 30 eligible = 50% => 50-75% tier => ₹10 / absent)
        // Higher fine threshold MUST apply retroactively to ALL 15 absences -> Total = 15 * 10 = ₹150!
        for (d in 11..15) {
            attendances.removeAll { it.date == "2026-11-%02d".format(d) && it.session == SabhaSession.MORNING.name }
            attendances.add(AttendanceEntity(date = "2026-11-%02d".format(d), session = SabhaSession.MORNING.name, status = AttendanceStatus.ABSENT.name))
        }

        val updatedSummary = calculateFinesUseCase.calculateMonthlyFine(yearMonth, attendances, emptyList(), defaultSettings, currentDate)
        assertEquals(150.0, updatedSummary.morningResult.totalFine, 0.01)
        assertEquals(10.0, updatedSummary.morningResult.finePerAbsence, 0.01)
    }

    @Test
    fun testLeaveExclusionFromEligibleSessions() {
        val yearMonth = YearMonth.of(2026, 11) // 30 days
        val currentDate = LocalDate.of(2026, 12, 1)

        // Full month leave for morning sabha (30 leave days) -> 0 eligible sessions -> 0% absence -> ₹0 fine
        val leave = LeaveEntity(
            id = 1,
            startDate = "2026-11-01",
            startTime = "00:00",
            endDate = "2026-11-30",
            endTime = "23:59",
            reason = "Long vacation"
        )

        val summary = calculateFinesUseCase.calculateMonthlyFine(yearMonth, emptyList(), listOf(leave), defaultSettings, currentDate)
        assertEquals(0, summary.morningResult.eligibleCount)
        assertEquals(30, summary.morningResult.leaveCount)
        assertEquals(0.0, summary.morningResult.totalFine, 0.01)
    }
}
