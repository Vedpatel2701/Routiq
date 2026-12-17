package com.mindarc.routiq.ui.leave

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindarc.routiq.data.local.entity.LeaveEntity
import com.mindarc.routiq.ui.components.M3DatePickerDialog
import com.mindarc.routiq.ui.components.M3TimePickerDialog
import com.mindarc.routiq.ui.theme.*
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveScreen(
    viewModel: LeaveViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var selectedLeaveForEdit by remember { mutableStateOf<LeaveEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Leave Management", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    selectedLeaveForEdit = null
                    showDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Apply Leave")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (uiState.leaves.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.EventNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Leave Records",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap '+' below to schedule new leave.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(uiState.leaves, key = { it.id }) { leave ->
                    LeaveItemCard(
                        leave = leave,
                        onEdit = {
                            selectedLeaveForEdit = leave
                            showDialog = true
                        },
                        onDelete = { viewModel.deleteLeave(leave.id) }
                    )
                }
            }
        }
    }

    if (showDialog) {
        AddEditLeaveDialog(
            leave = selectedLeaveForEdit,
            onDismiss = { showDialog = false },
            onSave = { startDate, startTime, endDate, endTime, reason ->
                viewModel.saveLeave(
                    id = selectedLeaveForEdit?.id ?: 0,
                    startDate = startDate,
                    startTime = startTime,
                    endDate = endDate,
                    endTime = endTime,
                    reason = reason
                )
                showDialog = false
            }
        )
    }
}

@Composable
fun LeaveItemCard(
    leave: LeaveEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val startParsed = runCatching { LocalDate.parse(leave.startDate) }.getOrNull()
    val endParsed = runCatching { LocalDate.parse(leave.endDate) }.getOrNull()

    val startFormatted = startParsed?.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())) ?: leave.startDate
    val endFormatted = endParsed?.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())) ?: leave.endDate

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(StatusLeaveBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("LEAVE PERIOD", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = StatusLeave)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = StatusAbsent, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "From $startFormatted at ${leave.startTime}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Event, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "To $endFormatted at ${leave.endTime}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (!leave.reason.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Reason: ${leave.reason}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditLeaveDialog(
    leave: LeaveEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String?) -> Unit
) {
    var startDate by remember { mutableStateOf(runCatching { LocalDate.parse(leave?.startDate) }.getOrDefault(LocalDate.now())) }
    var startTime by remember { mutableStateOf(runCatching { LocalTime.parse(leave?.startTime) }.getOrDefault(LocalTime.of(12, 30))) }
    var endDate by remember { mutableStateOf(runCatching { LocalDate.parse(leave?.endDate) }.getOrDefault(LocalDate.now().plusDays(2))) }
    var endTime by remember { mutableStateOf(runCatching { LocalTime.parse(leave?.endTime) }.getOrDefault(LocalTime.of(12, 30))) }
    var reason by remember { mutableStateOf(leave?.reason ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val dateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.getDefault())
    val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.getDefault())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (leave == null) "Apply for Leave" else "Edit Leave",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                // START DATE FIELD
                OutlinedTextField(
                    value = startDate.format(dateFormatter),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Start Date") },
                    trailingIcon = {
                        IconButton(onClick = { showStartDatePicker = true }) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = "Select Start Date")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showStartDatePicker = true }
                )

                // START TIME FIELD
                OutlinedTextField(
                    value = startTime.format(timeFormatter),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Start Time") },
                    trailingIcon = {
                        IconButton(onClick = { showStartTimePicker = true }) {
                            Icon(Icons.Default.Schedule, contentDescription = "Select Start Time")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showStartTimePicker = true }
                )

                // END DATE FIELD
                OutlinedTextField(
                    value = endDate.format(dateFormatter),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("End Date") },
                    trailingIcon = {
                        IconButton(onClick = { showEndDatePicker = true }) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = "Select End Date")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showEndDatePicker = true }
                )

                // END TIME FIELD
                OutlinedTextField(
                    value = endTime.format(timeFormatter),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("End Time") },
                    trailingIcon = {
                        IconButton(onClick = { showEndTimePicker = true }) {
                            Icon(Icons.Default.Schedule, contentDescription = "Select End Time")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showEndTimePicker = true }
                )

                // REASON FIELD
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason (Optional)") },
                    placeholder = { Text("e.g. Family function, Medical, Vacation") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = StatusAbsent,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (endDate.isBefore(startDate)) {
                        errorMessage = "End date cannot be earlier than start date."
                    } else if (endDate.isEqual(startDate) && endTime.isBefore(startTime)) {
                        errorMessage = "End time cannot be earlier than start time on the same date."
                    } else {
                        val isoDateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
                        val time24Formatter = DateTimeFormatter.ofPattern("HH:mm")
                        onSave(
                            startDate.format(isoDateFormatter),
                            startTime.format(time24Formatter),
                            endDate.format(isoDateFormatter),
                            endTime.format(time24Formatter),
                            reason
                        )
                    }
                }
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showStartDatePicker) {
        M3DatePickerDialog(
            initialDate = startDate,
            onDateSelected = {
                startDate = it
                if (endDate.isBefore(startDate)) {
                    endDate = startDate.plusDays(1)
                }
                errorMessage = null
            },
            onDismiss = { showStartDatePicker = false }
        )
    }

    if (showEndDatePicker) {
        M3DatePickerDialog(
            initialDate = endDate,
            onDateSelected = {
                endDate = it
                errorMessage = null
            },
            onDismiss = { showEndDatePicker = false }
        )
    }

    if (showStartTimePicker) {
        M3TimePickerDialog(
            initialTime = startTime,
            onTimeSelected = {
                startTime = it
                errorMessage = null
            },
            onDismiss = { showStartTimePicker = false }
        )
    }

    if (showEndTimePicker) {
        M3TimePickerDialog(
            initialTime = endTime,
            onTimeSelected = {
                endTime = it
                errorMessage = null
            },
            onDismiss = { showEndTimePicker = false }
        )
    }
}
