package com.mindarc.routiq.ui.finance

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mindarc.routiq.data.repository.RoutiqRepository
import com.mindarc.routiq.domain.model.MonthlyReport
import com.mindarc.routiq.domain.model.UserSettings
import com.mindarc.routiq.domain.usecase.ExportReportUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.YearMonth

data class FinanceUiState(
    val yearMonth: YearMonth = YearMonth.now(),
    val settings: UserSettings = UserSettings(),
    val report: MonthlyReport? = null,
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class FinanceViewModel(
    private val repository: RoutiqRepository,
    private val exportReportUseCase: ExportReportUseCase = ExportReportUseCase()
) : ViewModel() {

    private val _yearMonth = MutableStateFlow(YearMonth.now())

    private val _uiState = MutableStateFlow(FinanceUiState())
    val uiState: StateFlow<FinanceUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                _yearMonth,
                repository.userSettingsFlow
            ) { month, settings ->
                month to settings
            }.flatMapLatest { (month, settings) ->
                repository.getMonthlyReportFlow(month).map { report ->
                    FinanceUiState(
                        yearMonth = month,
                        settings = settings,
                        report = report,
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
    }

    fun exportPdf(context: Context) {
        val report = _uiState.value.report ?: return
        viewModelScope.launch {
            val file = exportReportUseCase.generatePdfReport(context, report)
            val shareIntent = exportReportUseCase.getShareIntent(context, file, "application/pdf")
            context.startActivity(Intent.createChooser(shareIntent, "Share Routiq Monthly PDF Report"))
        }
    }

    fun exportCsv(context: Context) {
        val report = _uiState.value.report ?: return
        viewModelScope.launch {
            val file = exportReportUseCase.generateCsvReport(context, report)
            val shareIntent = exportReportUseCase.getShareIntent(context, file, "text/csv")
            context.startActivity(Intent.createChooser(shareIntent, "Share Routiq Monthly CSV Report"))
        }
    }

    class Factory(private val repository: RoutiqRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FinanceViewModel(repository) as T
        }
    }
}
