package com.mindarc.routiq.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mindarc.routiq.data.local.entity.AttendanceEntity
import com.mindarc.routiq.data.local.entity.BreakfastEntity
import com.mindarc.routiq.data.local.entity.LeaveEntity
import com.mindarc.routiq.data.repository.RoutiqRepository
import com.mindarc.routiq.domain.model.AttendanceStatus
import com.mindarc.routiq.domain.model.MonthlyReport
import com.mindarc.routiq.domain.model.SabhaSession
import com.mindarc.routiq.domain.model.UserSettings
import com.mindarc.routiq.domain.usecase.EvaluateLeaveCoverageUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

data class DashboardUiState(
    val currentDate: LocalDate = LocalDate.now(),
    val settings: UserSettings = UserSettings(),
    val morningStatus: AttendanceStatus = AttendanceStatus.PENDING,
    val morningNote: String? = null,
    val eveningStatus: AttendanceStatus = AttendanceStatus.PENDING,
    val eveningNote: String? = null,
    val tomorrowBreakfastStatus: String = "YES", // "YES", "NO", "LEAVE"
    val isBreakfastLocked: Boolean = false,
    val tomorrowIsOnLeave: Boolean = false,
    val monthlyReport: MonthlyReport? = null,
    val isLoading: Boolean = true
)

class DashboardViewModel(
    private val repository: RoutiqRepository,
    private val evaluateLeaveCoverageUseCase: EvaluateLeaveCoverageUseCase = EvaluateLeaveCoverageUseCase()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            val today = LocalDate.now()
            val tomorrow = today.plusDays(1)
            val currentMonth = YearMonth.from(today)

            combine(
                repository.getAttendanceForDate(today),
                repository.getLeaves(),
                repository.getBreakfastForDate(tomorrow),
                repository.userSettingsFlow,
                repository.getMonthlyReportFlow(currentMonth)
            ) { attendances, leaves, tomorrowBreakfast, settings, report ->
                val morningRecord = attendances.find { it.session == SabhaSession.MORNING.name }
                val eveningRecord = attendances.find { it.session == SabhaSession.EVENING.name }

                val morningIsOnLeave = evaluateLeaveCoverageUseCase.isSabhaOnLeave(today, SabhaSession.MORNING, leaves, settings)
                val eveningIsOnLeave = evaluateLeaveCoverageUseCase.isSabhaOnLeave(today, SabhaSession.EVENING, leaves, settings)

                val morningStatus = when {
                    morningIsOnLeave || morningRecord?.status == AttendanceStatus.LEAVE.name -> AttendanceStatus.LEAVE
                    morningRecord != null -> parseStatus(morningRecord.status)
                    else -> AttendanceStatus.PENDING
                }

                val eveningStatus = when {
                    eveningIsOnLeave || eveningRecord?.status == AttendanceStatus.LEAVE.name -> AttendanceStatus.LEAVE
                    eveningRecord != null -> parseStatus(eveningRecord.status)
                    else -> AttendanceStatus.PENDING
                }

                val tomorrowIsOnLeave = evaluateLeaveCoverageUseCase.isBreakfastOnLeave(tomorrow, leaves, settings)
                val bfStatus = if (tomorrowIsOnLeave) "LEAVE" else tomorrowBreakfast?.status ?: "YES"
                val isLocked = repository.isBreakfastLocked(tomorrow, settings)

                DashboardUiState(
                    currentDate = today,
                    settings = settings,
                    morningStatus = morningStatus,
                    morningNote = morningRecord?.note,
                    eveningStatus = eveningStatus,
                    eveningNote = eveningRecord?.note,
                    tomorrowBreakfastStatus = bfStatus,
                    isBreakfastLocked = isLocked,
                    tomorrowIsOnLeave = tomorrowIsOnLeave,
                    monthlyReport = report,
                    isLoading = false
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    fun recordSabhaAttendance(session: SabhaSession, status: AttendanceStatus, note: String?) {
        viewModelScope.launch {
            val today = LocalDate.now()
            repository.recordAttendance(today, session, status, note)
        }
    }

    fun updateTomorrowBreakfast(status: String) {
        viewModelScope.launch {
            val tomorrow = LocalDate.now().plusDays(1)
            val settings = _uiState.value.settings
            repository.recordBreakfastSelection(tomorrow, status, settings)
        }
    }

    private fun parseStatus(statusStr: String): AttendanceStatus {
        return try {
            AttendanceStatus.valueOf(statusStr)
        } catch (e: Exception) {
            AttendanceStatus.PENDING
        }
    }

    class Factory(private val repository: RoutiqRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(repository) as T
        }
    }
}
