package com.mindarc.routiq.domain.model

import com.mindarc.routiq.data.local.entity.BreakfastEntity
import com.mindarc.routiq.domain.usecase.MonthlyFineSummary
import java.time.YearMonth

data class MonthlyReport(
    val yearMonth: YearMonth,
    val fineSummary: MonthlyFineSummary,
    val totalBreakfastDays: Int,
    val totalSkippedBreakfasts: Int,
    val totalLeaveBreakfasts: Int,
    val totalBreakfastExpense: Double,
    val combinedTotalExpense: Double,
    val breakfastRecords: List<BreakfastEntity>
)
