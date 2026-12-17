package com.mindarc.routiq.ui.breakfast

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindarc.routiq.ui.components.M3DatePickerDialog
import com.mindarc.routiq.ui.components.StatCard
import com.mindarc.routiq.ui.theme.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreakfastScreen(
    viewModel: BreakfastViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val monthTitle = uiState.selectedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
    val deadlineFormatted = uiState.settings.breakfastDeadlineTime.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.getDefault()))
    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Breakfast Expense Tracking", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = "Pick Date")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                // Month Selector Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(monthTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Row {
                        IconButton(onClick = { viewModel.selectMonth(uiState.selectedMonth.minusMonths(1)) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Prev")
                        }
                        IconButton(onClick = { viewModel.selectMonth(uiState.selectedMonth.plusMonths(1)) }) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Summary Row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        title = "Breakfast Expense",
                        value = "₹%.0f".format(uiState.totalExpense),
                        subtitle = "Cost: ₹%.0f/day".format(uiState.settings.breakfastCost),
                        accentColor = PrimaryTeal,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Breakfast Days",
                        value = "${uiState.totalDays}",
                        subtitle = "Skipped: ${uiState.totalSkipped}",
                        accentColor = StatusPresent,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Daily Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.items, key = { it.date.toString() }) { item ->
                        BreakfastDayRow(
                            item = item,
                            cost = uiState.settings.breakfastCost,
                            deadlineTimeStr = deadlineFormatted,
                            onUpdate = { status -> viewModel.updateSelection(item.date, status) }
                        )
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        M3DatePickerDialog(
            initialDate = uiState.selectedMonth.atDay(1),
            onDateSelected = { picked -> viewModel.selectMonth(YearMonth.from(picked)) },
            onDismiss = { showDatePicker = false }
        )
    }
}

@Composable
fun BreakfastDayRow(
    item: BreakfastDayItem,
    cost: Double,
    deadlineTimeStr: String,
    onUpdate: (String) -> Unit
) {
    val dateStr = item.date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.getDefault()))
    val today = LocalDate.now()
    val deadlineDate = item.date.minusDays(1)

    val subtitleText = when {
        item.isOnLeave -> "Covered by Leave"
        item.date.isBefore(today) -> "Locked (Past Date)"
        item.date == today -> "Locked (Deadline was $deadlineTimeStr on ${deadlineDate.format(DateTimeFormatter.ofPattern("d MMM"))})"
        item.date == today.plusDays(1) -> {
            if (item.isLocked) {
                "Locked (Deadline was $deadlineTimeStr today)"
            } else {
                "Editable until $deadlineTimeStr today"
            }
        }
        else -> {
            if (item.isLocked) {
                "Locked (Deadline was $deadlineTimeStr on ${deadlineDate.format(DateTimeFormatter.ofPattern("d MMM"))})"
            } else {
                "Editable until $deadlineTimeStr on ${deadlineDate.format(DateTimeFormatter.ofPattern("d MMM"))}"
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(dateStr, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (item.isLocked && !item.isOnLeave) StatusAbsent else if (item.isOnLeave) StatusLeave else StatusPresent
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (item.isOnLeave) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(StatusLeaveBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("LEAVE (₹0)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = StatusLeave)
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val isYes = item.status == "YES"
                    Button(
                        onClick = { if (!item.isLocked) onUpdate("YES") },
                        enabled = !item.isLocked,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isYes) StatusPresent else StatusPresentBg,
                            contentColor = if (isYes) Color.White else StatusPresent
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("HAVING", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    val isNo = item.status == "NO"
                    Button(
                        onClick = { if (!item.isLocked) onUpdate("NO") },
                        enabled = !item.isLocked,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isNo) StatusAbsent else StatusAbsentBg,
                            contentColor = if (isNo) Color.White else StatusAbsent
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("SKIP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
