package com.mindarc.routiq.ui.breakfast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mindarc.routiq.data.local.entity.BreakfastEntity
import com.mindarc.routiq.data.local.entity.LeaveEntity
import com.mindarc.routiq.data.repository.RoutiqRepository
import com.mindarc.routiq.domain.model.UserSettings
import com.mindarc.routiq.domain.usecase.EvaluateLeaveCoverageUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class BreakfastDayItem(
    val date: LocalDate,
    val status: String, // "YES", "NO", "LEAVE"
    val isLocked: Boolean,
    val isOnLeave: Boolean
)

data class BreakfastUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val settings: UserSettings = UserSettings(),
    val items: List<BreakfastDayItem> = emptyList(),
    val totalExpense: Double = 0.0,
    val totalDays: Int = 0,
    val totalSkipped: Int = 0,
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class BreakfastViewModel(
    private val repository: RoutiqRepository,
    private val evaluateLeaveCoverageUseCase: EvaluateLeaveCoverageUseCase = EvaluateLeaveCoverageUseCase()
) : ViewModel() {

    private val _selectedMonth = MutableStateFlow(YearMonth.now())

    private val _uiState = MutableStateFlow(BreakfastUiState())
    val uiState: StateFlow<BreakfastUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _selectedMonth.flatMapLatest { month ->
                combine(
                    repository.userSettingsFlow,
                    repository.getLeaves(),
                    repository.getBreakfastForMonth(month.toString())
                ) { settings: UserSettings, leaves: List<LeaveEntity>, breakfastRecords: List<BreakfastEntity> ->
                    val map = breakfastRecords.associateBy { it.date }
                    val daysInMonth = month.lengthOfMonth()
                    val today = LocalDate.now()

                    val itemsList = mutableListOf<BreakfastDayItem>()
                    var expense = 0.0
                    var daysCount = 0
                    var skippedCount = 0

                    for (d in 1..daysInMonth) {
                        val date = month.atDay(d)
                        val dateStr = date.toString()

                        val isOnLeave = evaluateLeaveCoverageUseCase.isBreakfastOnLeave(date, leaves, settings)
                        val record = map[dateStr]

                        val status = if (isOnLeave) "LEAVE" else record?.status ?: "YES"
                        val isLocked = repository.isBreakfastLocked(date, settings)

                        if (!date.isAfter(today)) {
                            if (status == "YES") {
                                daysCount++
                                expense += settings.breakfastCost
                            } else if (status == "NO") {
                                skippedCount++
                            }
                        }

                        itemsList.add(BreakfastDayItem(date, status, isLocked, isOnLeave))
                    }

                    BreakfastUiState(
                        selectedMonth = month,
                        settings = settings,
                        items = itemsList,
                        totalExpense = expense,
                        totalDays = daysCount,
                        totalSkipped = skippedCount,
                        isLoading = false
                    )
                }
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun selectMonth(month: YearMonth) {
        _selectedMonth.value = month
    }

    fun updateSelection(date: LocalDate, status: String) {
        viewModelScope.launch {
            val settings = _uiState.value.settings
            repository.recordBreakfastSelection(date, status, settings)
        }
    }

    class Factory(private val repository: RoutiqRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BreakfastViewModel(repository) as T
        }
    }
}
