package com.mindarc.routiq.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindarc.routiq.data.local.entity.AttendanceEntity
import com.mindarc.routiq.data.local.entity.BreakfastEntity
import com.mindarc.routiq.data.local.entity.LeaveEntity
import com.mindarc.routiq.domain.model.AttendanceStatus
import com.mindarc.routiq.domain.model.SabhaSession
import com.mindarc.routiq.domain.model.UserSettings
import com.mindarc.routiq.domain.usecase.EvaluateLeaveCoverageUseCase
import com.mindarc.routiq.ui.theme.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ModernCalendar(
    selectedDate: LocalDate,
    yearMonth: YearMonth,
    attendances: List<AttendanceEntity>,
    leaves: List<LeaveEntity>,
    breakfasts: List<BreakfastEntity>,
    settings: UserSettings,
    onDateSelected: (LocalDate) -> Unit,
    onMonthChanged: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
    evaluateLeaveCoverageUseCase: EvaluateLeaveCoverageUseCase = EvaluateLeaveCoverageUseCase()
) {
    val daysInMonth = yearMonth.lengthOfMonth()
    val firstDayOfWeek = yearMonth.atDay(1).dayOfWeek.value % 7 // 0 for Sunday
    val monthTitle = yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))

    val attendanceMap = attendances.groupBy { it.date }
    val breakfastMap = breakfasts.associateBy { it.date }
    val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header Row with Month Title & Navigation Arrows
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row {
                    IconButton(onClick = { onMonthChanged(yearMonth.minusMonths(1)) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Month")
                    }
                    IconButton(onClick = { onMonthChanged(yearMonth.plusMonths(1)) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Month")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Days of Week Header
            Row(modifier = Modifier.fillMaxWidth()) {
                val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                for (day in daysOfWeek) {
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar Days Grid
            val totalCells = firstDayOfWeek + daysInMonth
            val rows = (totalCells + 6) / 7

            for (row in 0 until rows) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = row * 7 + col
                        val dayNumber = cellIndex - firstDayOfWeek + 1

                        if (cellIndex >= firstDayOfWeek && dayNumber <= daysInMonth) {
                            val cellDate = yearMonth.atDay(dayNumber)
                            val isSelected = cellDate == selectedDate
                            val isToday = cellDate == LocalDate.now()
                            val cellDateStr = cellDate.format(dateFormatter)

                            val dayRecords = attendanceMap[cellDateStr] ?: emptyList()
                            val morningRecord = dayRecords.find { it.session == SabhaSession.MORNING.name }
                            val eveningRecord = dayRecords.find { it.session == SabhaSession.EVENING.name }

                            val morningLeave = evaluateLeaveCoverageUseCase.isSabhaOnLeave(cellDate, SabhaSession.MORNING, leaves, settings)
                            val eveningLeave = evaluateLeaveCoverageUseCase.isSabhaOnLeave(cellDate, SabhaSession.EVENING, leaves, settings)

                            val morningColor = getStatusColor(morningRecord?.status, morningLeave)
                            val eveningColor = getStatusColor(eveningRecord?.status, eveningLeave)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                            else -> Color.Transparent
                                        }
                                    )
                                    .clickable { onDateSelected(cellDate) },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = dayNumber.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 14.sp
                                    )

                                    Spacer(modifier = Modifier.height(2.dp))

                                    // Status Dots for Morning & Evening
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) Color.White.copy(alpha = 0.9f) else morningColor)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) Color.White.copy(alpha = 0.9f) else eveningColor)
                                        )
                                    }
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

private fun getStatusColor(statusStr: String?, isOnLeave: Boolean): Color {
    if (isOnLeave || statusStr == AttendanceStatus.LEAVE.name) return StatusLeave
    return when (statusStr) {
        AttendanceStatus.PRESENT.name -> StatusPresent
        AttendanceStatus.ABSENT.name -> StatusAbsent
        else -> Slate300
    }
}
