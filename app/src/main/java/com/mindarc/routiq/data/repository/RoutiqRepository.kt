package com.mindarc.routiq.data.repository

import com.mindarc.routiq.data.local.dao.AttendanceDao
import com.mindarc.routiq.data.local.dao.BreakfastDao
import com.mindarc.routiq.data.local.dao.LeaveDao
import com.mindarc.routiq.data.local.entity.AttendanceEntity
import com.mindarc.routiq.data.local.entity.BreakfastEntity
import com.mindarc.routiq.data.local.entity.LeaveEntity
import com.mindarc.routiq.data.preferences.UserPreferencesRepository
import com.mindarc.routiq.domain.model.AttendanceStatus
import com.mindarc.routiq.domain.model.MonthlyReport
import com.mindarc.routiq.domain.model.SabhaSession
import com.mindarc.routiq.domain.model.UserSettings
import com.mindarc.routiq.domain.usecase.CalculateFinesUseCase
import com.mindarc.routiq.domain.usecase.EvaluateLeaveCoverageUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class RoutiqRepository(
    private val attendanceDao: AttendanceDao,
    private val leaveDao: LeaveDao,
    private val breakfastDao: BreakfastDao,
    private val preferencesRepository: UserPreferencesRepository,
    private val calculateFinesUseCase: CalculateFinesUseCase = CalculateFinesUseCase(),
    private val evaluateLeaveCoverageUseCase: EvaluateLeaveCoverageUseCase = EvaluateLeaveCoverageUseCase()
) {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    val userSettingsFlow: Flow<UserSettings> = preferencesRepository.userSettingsFlow

    suspend fun updateUserSettings(settings: UserSettings) {
        preferencesRepository.updateSettings(settings)
    }

    fun getAttendanceForDate(date: LocalDate): Flow<List<AttendanceEntity>> {
        val dateStr = date.format(dateFormatter)
        return attendanceDao.getAttendanceForDate(dateStr)
    }

    fun getAllAttendance(): Flow<List<AttendanceEntity>> = attendanceDao.getAllAttendance()

    suspend fun recordAttendance(
        date: LocalDate,
        session: SabhaSession,
        status: AttendanceStatus,
        note: String? = null
    ) {
        val dateStr = date.format(dateFormatter)
        val entity = AttendanceEntity(
            date = dateStr,
            session = session.name,
            status = status.name,
            note = note,
            updatedAt = System.currentTimeMillis()
        )
        attendanceDao.insertOrUpdate(entity)
    }

    suspend fun deleteAttendance(id: Long) {
        attendanceDao.deleteById(id)
    }

    fun getLeaves(): Flow<List<LeaveEntity>> = leaveDao.getAllLeaves()

    suspend fun addOrUpdateLeave(leave: LeaveEntity) {
        leaveDao.insertOrUpdate(leave)
    }

    suspend fun deleteLeave(leaveId: Long) {
        leaveDao.deleteById(leaveId)
    }

    fun getBreakfastForDate(date: LocalDate): Flow<BreakfastEntity?> {
        val dateStr = date.format(dateFormatter)
        return breakfastDao.getBreakfastForDateFlow(dateStr)
    }

    fun getBreakfastForMonth(monthPrefix: String): Flow<List<BreakfastEntity>> {
        return breakfastDao.getBreakfastForMonth(monthPrefix)
    }

    suspend fun getBreakfastRecord(date: LocalDate): BreakfastEntity? {
        val dateStr = date.format(dateFormatter)
        return breakfastDao.getByDate(dateStr)
    }

    fun isBreakfastLocked(date: LocalDate, settings: UserSettings, now: LocalDateTime = LocalDateTime.now()): Boolean {
        val deadlineDateTime = LocalDateTime.of(date.minusDays(1), settings.breakfastDeadlineTime)
        return !now.isBefore(deadlineDateTime)
    }

    suspend fun recordBreakfastSelection(
        date: LocalDate,
        status: String, // "YES" or "NO"
        settings: UserSettings,
        ignoreLock: Boolean = false
    ): Boolean {
        if (!ignoreLock && isBreakfastLocked(date, settings)) {
            return false // Locked
        }
        val dateStr = date.format(dateFormatter)
        val entity = BreakfastEntity(
            date = dateStr,
            status = status,
            isLocked = isBreakfastLocked(date, settings),
            updatedAt = System.currentTimeMillis()
        )
        breakfastDao.insertOrUpdate(entity)
        return true
    }

    fun getMonthlyReportFlow(yearMonth: YearMonth): Flow<MonthlyReport> {
        val monthPrefix = yearMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"))
        return combine(
            attendanceDao.getAttendanceForMonth(monthPrefix),
            leaveDao.getAllLeaves(),
            breakfastDao.getBreakfastForMonth(monthPrefix),
            userSettingsFlow
        ) { attendances, leaves, breakfastRecords, settings ->
            buildMonthlyReport(yearMonth, attendances, leaves, breakfastRecords, settings)
        }
    }

    suspend fun getMonthlyReportSync(yearMonth: YearMonth): MonthlyReport {
        val monthPrefix = yearMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"))
        val attendances = attendanceDao.getAttendanceForMonthSync(monthPrefix)
        val leaves = leaveDao.getAllLeavesSync()
        val breakfastRecords = breakfastDao.getBreakfastForMonthSync(monthPrefix)
        val settings = userSettingsFlow.first()
        return buildMonthlyReport(yearMonth, attendances, leaves, breakfastRecords, settings)
    }

    private fun buildMonthlyReport(
        yearMonth: YearMonth,
        attendances: List<AttendanceEntity>,
        leaves: List<LeaveEntity>,
        breakfastRecords: List<BreakfastEntity>,
        settings: UserSettings,
        currentDate: LocalDate = LocalDate.now()
    ): MonthlyReport {
        val fineSummary = calculateFinesUseCase.calculateMonthlyFine(
            yearMonth = yearMonth,
            attendances = attendances,
            leaves = leaves,
            settings = settings,
            currentDate = currentDate
        )

        val daysInMonth = yearMonth.lengthOfMonth()
        val daysToConsider = if (yearMonth == YearMonth.from(currentDate)) {
            currentDate.dayOfMonth.coerceAtMost(daysInMonth)
        } else {
            daysInMonth
        }

        val breakfastMap = breakfastRecords.associateBy { it.date }

        var totalBreakfastDays = 0
        var totalSkippedBreakfasts = 0
        var totalLeaveBreakfasts = 0
        var totalBreakfastExpense = 0.0

        for (day in 1..daysToConsider) {
            val date = yearMonth.atDay(day)
            val dateStr = date.format(dateFormatter)

            val isOnLeave = evaluateLeaveCoverageUseCase.isBreakfastOnLeave(date, leaves, settings)
            if (isOnLeave) {
                totalLeaveBreakfasts++
            } else {
                val record = breakfastMap[dateStr]
                val status = record?.status ?: "YES"
                if (status == "YES") {
                    totalBreakfastDays++
                    totalBreakfastExpense += settings.breakfastCost
                } else if (status == "NO") {
                    totalSkippedBreakfasts++
                }
            }
        }

        val combinedTotalExpense = fineSummary.totalSabhaFine + totalBreakfastExpense

        return MonthlyReport(
            yearMonth = yearMonth,
            fineSummary = fineSummary,
            totalBreakfastDays = totalBreakfastDays,
            totalSkippedBreakfasts = totalSkippedBreakfasts,
            totalLeaveBreakfasts = totalLeaveBreakfasts,
            totalBreakfastExpense = totalBreakfastExpense,
            combinedTotalExpense = combinedTotalExpense,
            breakfastRecords = breakfastRecords
        )
    }
}
