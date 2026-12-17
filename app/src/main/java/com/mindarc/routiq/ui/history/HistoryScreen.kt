package com.mindarc.routiq.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindarc.routiq.domain.model.SabhaSession
import com.mindarc.routiq.ui.components.AttendanceCard
import com.mindarc.routiq.ui.components.M3DatePickerDialog
import com.mindarc.routiq.ui.components.ModernCalendar
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Attendance History", fontWeight = FontWeight.Bold) },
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
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Calendar View
                ModernCalendar(
                    selectedDate = uiState.selectedDate,
                    yearMonth = uiState.yearMonth,
                    attendances = uiState.attendances,
                    leaves = uiState.leaves,
                    breakfasts = uiState.breakfasts,
                    settings = uiState.settings,
                    onDateSelected = { viewModel.selectDate(it) },
                    onMonthChanged = { viewModel.selectMonth(it) }
                )

                val detail = uiState.selectedDateDetail
                if (detail != null) {
                    val selDateFormatted = detail.date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault()))
                    Text(
                        text = "Details for $selDateFormatted",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    // Morning Sabha
                    AttendanceCard(
                        session = SabhaSession.MORNING,
                        scheduledTime = uiState.settings.morningSabhaTime.format(DateTimeFormatter.ofPattern("hh:mm a")),
                        currentStatus = detail.morningStatus,
                        note = detail.morningNote,
                        onStatusSelected = { status, note -> viewModel.updateAttendance(SabhaSession.MORNING, status, note) }
                    )

                    // Evening Sabha
                    AttendanceCard(
                        session = SabhaSession.EVENING,
                        scheduledTime = uiState.settings.eveningSabhaTime.format(DateTimeFormatter.ofPattern("hh:mm a")),
                        currentStatus = detail.eveningStatus,
                        note = detail.eveningNote,
                        onStatusSelected = { status, note -> viewModel.updateAttendance(SabhaSession.EVENING, status, note) }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showDatePicker) {
        M3DatePickerDialog(
            initialDate = uiState.selectedDate,
            onDateSelected = { picked -> viewModel.selectDate(picked) },
            onDismiss = { showDatePicker = false }
        )
    }
}
