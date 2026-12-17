package com.mindarc.routiq.domain.usecase

import com.mindarc.routiq.data.local.entity.LeaveEntity
import com.mindarc.routiq.domain.model.SabhaSession
import com.mindarc.routiq.domain.model.UserSettings
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class EvaluateLeaveCoverageUseCaseTest {

    private val useCase = EvaluateLeaveCoverageUseCase()
    private val settings = UserSettings() // Morning 07:30, Evening 19:00, Breakfast 08:30

    @Test
    fun testLeaveCoverageInterval() {
        // Leave from 18 Dec 12:30 PM to 22 Dec 12:30 PM
        val leave = LeaveEntity(
            id = 1,
            startDate = "2026-12-18",
            startTime = "12:30",
            endDate = "2026-12-22",
            endTime = "12:30",
            reason = "Vacation"
        )
        val leaves = listOf(leave)

        // 18 Dec Morning (07:30) -> Not covered
        assertFalse(useCase.isSabhaOnLeave(LocalDate.of(2026, 12, 18), SabhaSession.MORNING, leaves, settings))
        // 18 Dec Breakfast (08:30) -> Not covered
        assertFalse(useCase.isBreakfastOnLeave(LocalDate.of(2026, 12, 18), leaves, settings))
        // 18 Dec Evening (19:00) -> Covered
        assertTrue(useCase.isSabhaOnLeave(LocalDate.of(2026, 12, 18), SabhaSession.EVENING, leaves, settings))

        // 19-21 Dec -> All covered
        assertTrue(useCase.isSabhaOnLeave(LocalDate.of(2026, 12, 19), SabhaSession.MORNING, leaves, settings))
        assertTrue(useCase.isBreakfastOnLeave(LocalDate.of(2026, 12, 19), leaves, settings))
        assertTrue(useCase.isSabhaOnLeave(LocalDate.of(2026, 12, 19), SabhaSession.EVENING, leaves, settings))

        // 22 Dec Morning (07:30 < 12:30) -> Covered
        assertTrue(useCase.isSabhaOnLeave(LocalDate.of(2026, 12, 22), SabhaSession.MORNING, leaves, settings))
        // 22 Dec Breakfast (08:30 < 12:30) -> Covered
        assertTrue(useCase.isBreakfastOnLeave(LocalDate.of(2026, 12, 22), leaves, settings))
        // 22 Dec Evening (19:00 >= 12:30) -> Not covered
        assertFalse(useCase.isSabhaOnLeave(LocalDate.of(2026, 12, 22), SabhaSession.EVENING, leaves, settings))
    }
}
