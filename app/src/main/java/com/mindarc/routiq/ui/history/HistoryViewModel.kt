package com.mindarc.routiq.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mindarc.routiq.data.local.entity.AttendanceEntity
import com.mindarc.routiq.data.local.entity.BreakfastEntity
import com.mindarc.routiq.data.local.entity.LeaveEntity
import com.mindarc.routiq.data.repository.RoutiqRepository
import com.mindarc.routiq.domain.model.AttendanceStatus
import com.mindarc.routiq.domain.model.SabhaSession
import com.mindarc.routiq.domain.model.UserSettings
import com.mindarc.routiq.domain.usecase.EvaluateLeaveCoverageUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class SelectedDateDetail(
    val date: LocalDate,
    val morningStatus: AttendanceStatus,
    val morningNote: String?,
    val eveningStatus: AttendanceStatus,
    val eveningNote: String?,
    val breakfastStatus: String, // "YES", "NO", "LEAVE"
    val isMorningOnLeave: Boolean,
    val isEveningOnLeave: Boolean,
    val isBreakfastOnLeave: Boolean
)

data class HistoryUiState(
    val yearMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val attendances: List<AttendanceEntity> = emptyList(),
    val leaves: List<LeaveEntity> = emptyList(),
    val breakfasts: List<BreakfastEntity> = emptyList(),
    val settings: UserSettings = UserSettings(),
    val selectedDateDetail: SelectedDateDetail? = null,
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(
    private val repository: RoutiqRepository,
    private val evaluateLeaveCoverageUseCase: EvaluateLeaveCoverageUseCase = EvaluateLeaveCoverageUseCase()
) : ViewModel() {

    private val _yearMonth = MutableStateFlow(YearMonth.now())
    private val _selectedDate = MutableStateFlow(LocalDate.now())

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(_yearMonth, _selectedDate) { month, selDate ->
                month to selDate
            }.flatMapLatest { (month, selDate) ->
                combine(
                    repository.getAllAttendance(),
                    repository.getLeaves(),
                    repository.getBreakfastForMonth(month.toString()),
                    repository.userSettingsFlow
                ) { attendances: List<AttendanceEntity>, leaves: List<LeaveEntity>, breakfasts: List<BreakfastEntity>, settings: UserSettings ->
                    val dateStr = selDate.toString()
                    val dayAttendances = attendances.filter { it.date == dateStr }

                    val morningRecord = dayAttendances.find { it.session == SabhaSession.MORNING.name }
                    val eveningRecord = dayAttendances.find { it.session == SabhaSession.EVENING.name }

                    val morningOnLeave = evaluateLeaveCoverageUseCase.isSabhaOnLeave(selDate, SabhaSession.MORNING, leaves, settings)
                    val eveningOnLeave = evaluateLeaveCoverageUseCase.isSabhaOnLeave(selDate, SabhaSession.EVENING, leaves, settings)
                    val breakfastOnLeave = evaluateLeaveCoverageUseCase.isBreakfastOnLeave(selDate, leaves, settings)

                    val breakfastRecord = breakfasts.find { it.date == dateStr }
                    val bfStatus = if (breakfastOnLeave) "LEAVE" else breakfastRecord?.status ?: "YES"

                    val morningStatus = when {
                        morningOnLeave || morningRecord?.status == AttendanceStatus.LEAVE.name -> AttendanceStatus.LEAVE
                        morningRecord != null -> parseStatus(morningRecord.status)
                        else -> AttendanceStatus.PENDING
                    }

                    val eveningStatus = when {
                        eveningOnLeave || eveningRecord?.status == AttendanceStatus.LEAVE.name -> AttendanceStatus.LEAVE
                        eveningRecord != null -> parseStatus(eveningRecord.status)
                        else -> AttendanceStatus.PENDING
                    }

                    val detail = SelectedDateDetail(
                        date = selDate,
                        morningStatus = morningStatus,
                        morningNote = morningRecord?.note,
                        eveningStatus = eveningStatus,
                        eveningNote = eveningRecord?.note,
                        breakfastStatus = bfStatus,
                        isMorningOnLeave = morningOnLeave,
                        isEveningOnLeave = eveningOnLeave,
                        isBreakfastOnLeave = breakfastOnLeave
                    )

                    HistoryUiState(
                        yearMonth = month,
                        selectedDate = selDate,
                        attendances = attendances,
                        leaves = leaves,
                        breakfasts = breakfasts,
                        settings = settings,
                        selectedDateDetail = detail,
                        isLoading = false
                    )
                }
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun selectMonth(month: YearMonth) {
        _yearMonth.value = month
        _selectedDate.value = month.atDay(1)
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        if (YearMonth.from(date) != _yearMonth.value) {
            _yearMonth.value = YearMonth.from(date)
        }
    }

    fun updateAttendance(session: SabhaSession, status: AttendanceStatus, note: String?) {
        viewModelScope.launch {
            repository.recordAttendance(_selectedDate.value, session, status, note)
        }
    }

    private fun parseStatus(str: String): AttendanceStatus {
        return try {
            AttendanceStatus.valueOf(str)
        } catch (e: Exception) {
            AttendanceStatus.PENDING
        }
    }

    class Factory(private val repository: RoutiqRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HistoryViewModel(repository) as T
        }
    }
}
