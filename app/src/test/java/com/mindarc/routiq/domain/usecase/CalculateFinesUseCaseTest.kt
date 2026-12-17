package com.mindarc.routiq.domain.usecase

import com.mindarc.routiq.data.local.entity.AttendanceEntity
import com.mindarc.routiq.domain.model.AttendanceStatus
import com.mindarc.routiq.domain.model.SabhaSession
import com.mindarc.routiq.domain.model.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class CalculateFinesUseCaseTest {

    private val calculateFinesUseCase = CalculateFinesUseCase()
    private val settings = UserSettings()

    @Test
    fun testMorningFineThresholds() {
        // Month with 30 days
        val yearMonth = YearMonth.of(2026, 11) // November 2026 (past month)
        val currentDate = LocalDate.of(2026, 12, 1)

        // Case 1: Absence < 50% (e.g. 10 absent out of 30 eligible) -> 33.3% -> Tier 1 (₹3 / absent) -> 10 * 3 = 30
        val attendances = mutableListOf<AttendanceEntity>()
        for (d in 1..10) {
            attendances.add(AttendanceEntity(date = "2026-11-%02d".format(d), session = SabhaSession.MORNING.name, status = AttendanceStatus.ABSENT.name))
        }
        for (d in 11..30) {
            attendances.add(AttendanceEntity(date = "2026-11-%02d".format(d), session = SabhaSession.MORNING.name, status = AttendanceStatus.PRESENT.name))
        }

        val summary = calculateFinesUseCase.calculateMonthlyFine(yearMonth, attendances, emptyList(), settings, currentDate)
        assertEquals(30.0, summary.morningResult.totalFine, 0.01)
        assertEquals(3.0, summary.morningResult.finePerAbsence, 0.01)

        // Case 2: Absence 50% to <75% (e.g. 15 absent out of 30 eligible) -> 50% -> Tier 2 (₹10 / absent) -> 15 * 10 = 150
        attendances.clear()
        for (d in 1..15) {
            attendances.add(AttendanceEntity(date = "2026-11-%02d".format(d), session = SabhaSession.MORNING.name, status = AttendanceStatus.ABSENT.name))
        }
        for (d in 16..30) {
            attendances.add(AttendanceEntity(date = "2026-11-%02d".format(d), session = SabhaSession.MORNING.name, status = AttendanceStatus.PRESENT.name))
        }

        val summary2 = calculateFinesUseCase.calculateMonthlyFine(yearMonth, attendances, emptyList(), settings, currentDate)
        assertEquals(150.0, summary2.morningResult.totalFine, 0.01)
        assertEquals(10.0, summary2.morningResult.finePerAbsence, 0.01)

        // Case 3: Absence >= 75% (e.g. 23 absent out of 30 eligible) -> 76.6% -> Tier 3 (₹20 / absent) -> 23 * 20 = 460
        attendances.clear()
        for (d in 1..23) {
            attendances.add(AttendanceEntity(date = "2026-11-%02d".format(d), session = SabhaSession.MORNING.name, status = AttendanceStatus.ABSENT.name))
        }
        for (d in 24..30) {
            attendances.add(AttendanceEntity(date = "2026-11-%02d".format(d), session = SabhaSession.MORNING.name, status = AttendanceStatus.PRESENT.name))
        }

        val summary3 = calculateFinesUseCase.calculateMonthlyFine(yearMonth, attendances, emptyList(), settings, currentDate)
        assertEquals(460.0, summary3.morningResult.totalFine, 0.01)
        assertEquals(20.0, summary3.morningResult.finePerAbsence, 0.01)
    }

    @Test
    fun testEveningFineThresholds() {
        val yearMonth = YearMonth.of(2026, 11)
        val currentDate = LocalDate.of(2026, 12, 1)

        // Case 1: Absence < 25% (e.g. 6 absent out of 30 eligible) -> 20% -> Tier 1 (₹5 / absent) -> 6 * 5 = 30
        val attendances = mutableListOf<AttendanceEntity>()
        for (d in 1..6) {
            attendances.add(AttendanceEntity(date = "2026-11-%02d".format(d), session = SabhaSession.EVENING.name, status = AttendanceStatus.ABSENT.name))
        }
        for (d in 7..30) {
            attendances.add(AttendanceEntity(date = "2026-11-%02d".format(d), session = SabhaSession.EVENING.name, status = AttendanceStatus.PRESENT.name))
        }

        val summary = calculateFinesUseCase.calculateMonthlyFine(yearMonth, attendances, emptyList(), settings, currentDate)
        assertEquals(30.0, summary.eveningResult.totalFine, 0.01)
        assertEquals(5.0, summary.eveningResult.finePerAbsence, 0.01)

        // Case 2: Absence 25% to <50% (e.g. 9 absent out of 30 eligible) -> 30% -> Tier 2 (₹10 / absent) -> 9 * 10 = 90
        attendances.clear()
        for (d in 1..9) {
            attendances.add(AttendanceEntity(date = "2026-11-%02d".format(d), session = SabhaSession.EVENING.name, status = AttendanceStatus.ABSENT.name))
        }
        for (d in 10..30) {
            attendances.add(AttendanceEntity(date = "2026-11-%02d".format(d), session = SabhaSession.EVENING.name, status = AttendanceStatus.PRESENT.name))
        }

        val summary2 = calculateFinesUseCase.calculateMonthlyFine(yearMonth, attendances, emptyList(), settings, currentDate)
        assertEquals(90.0, summary2.eveningResult.totalFine, 0.01)
        assertEquals(10.0, summary2.eveningResult.finePerAbsence, 0.01)

        // Case 3: Absence >= 50% (e.g. 15 absent out of 30 eligible) -> 50% -> Tier 3 (₹20 / absent) -> 15 * 20 = 300
        attendances.clear()
        for (d in 1..15) {
            attendances.add(AttendanceEntity(date = "2026-11-%02d".format(d), session = SabhaSession.EVENING.name, status = AttendanceStatus.ABSENT.name))
        }

        val summary3 = calculateFinesUseCase.calculateMonthlyFine(yearMonth, attendances, emptyList(), settings, currentDate)
        assertEquals(300.0, summary3.eveningResult.totalFine, 0.01)
        assertEquals(20.0, summary3.eveningResult.finePerAbsence, 0.01)
    }
}
