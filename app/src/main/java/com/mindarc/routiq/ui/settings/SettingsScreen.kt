package com.mindarc.routiq.ui.settings

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindarc.routiq.domain.model.AppTheme
import com.mindarc.routiq.domain.model.UserSettings
import com.mindarc.routiq.ui.components.M3TimePickerDialog
import com.mindarc.routiq.ui.theme.*
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var morningTime by remember(uiState.settings) { mutableStateOf(uiState.settings.morningSabhaTime.toString()) }
    var eveningTime by remember(uiState.settings) { mutableStateOf(uiState.settings.eveningSabhaTime.toString()) }
    var bfServiceTime by remember(uiState.settings) { mutableStateOf(uiState.settings.breakfastServiceTime.toString()) }
    var bfDeadlineTime by remember(uiState.settings) { mutableStateOf(uiState.settings.breakfastDeadlineTime.toString()) }

    var morningTier1Fine by remember(uiState.settings) { mutableStateOf(uiState.settings.morningTier1Fine.toString()) }
    var morningTier2Fine by remember(uiState.settings) { mutableStateOf(uiState.settings.morningTier2Fine.toString()) }
    var morningTier3Fine by remember(uiState.settings) { mutableStateOf(uiState.settings.morningTier3Fine.toString()) }

    var eveningTier1Fine by remember(uiState.settings) { mutableStateOf(uiState.settings.eveningTier1Fine.toString()) }
    var eveningTier2Fine by remember(uiState.settings) { mutableStateOf(uiState.settings.eveningTier2Fine.toString()) }
    var eveningTier3Fine by remember(uiState.settings) { mutableStateOf(uiState.settings.eveningTier3Fine.toString()) }

    var breakfastCost by remember(uiState.settings) { mutableStateOf(uiState.settings.breakfastCost.toString()) }
    var notificationsEnabled by remember(uiState.settings) { mutableStateOf(uiState.settings.notificationsEnabled) }
    var selectedTheme by remember(uiState.settings) { mutableStateOf(uiState.settings.theme) }

    var activePickerField by remember { mutableStateOf<String?>(null) } // "morning", "evening", "bfService", "bfDeadline"

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Preferences", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Service Times Section
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("SABHA & SERVICE TIMES", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                        OutlinedTextField(
                            value = morningTime,
                            onValueChange = { morningTime = it },
                            label = { Text("Morning Sabha Time (HH:mm)") },
                            singleLine = true,
                            trailingIcon = {
                                IconButton(onClick = { activePickerField = "morning" }) {
                                    Icon(Icons.Default.Schedule, contentDescription = "Pick Time")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = eveningTime,
                            onValueChange = { eveningTime = it },
                            label = { Text("Evening Sabha Time (HH:mm)") },
                            singleLine = true,
                            trailingIcon = {
                                IconButton(onClick = { activePickerField = "evening" }) {
                                    Icon(Icons.Default.Schedule, contentDescription = "Pick Time")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = bfServiceTime,
                            onValueChange = { bfServiceTime = it },
                            label = { Text("Breakfast Service Time (HH:mm)") },
                            singleLine = true,
                            trailingIcon = {
                                IconButton(onClick = { activePickerField = "bfService" }) {
                                    Icon(Icons.Default.Schedule, contentDescription = "Pick Time")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = bfDeadlineTime,
                            onValueChange = { bfDeadlineTime = it },
                            label = { Text("Breakfast Selection Deadline (HH:mm)") },
                            singleLine = true,
                            trailingIcon = {
                                IconButton(onClick = { activePickerField = "bfDeadline" }) {
                                    Icon(Icons.Default.Schedule, contentDescription = "Pick Time")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Fine Rates Section
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("FINE RATES & THRESHOLDS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                        Text("Morning Sabha Fines", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = morningTier1Fine, onValueChange = { morningTier1Fine = it }, label = { Text("< 50%") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = morningTier2Fine, onValueChange = { morningTier2Fine = it }, label = { Text("50%-75%") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = morningTier3Fine, onValueChange = { morningTier3Fine = it }, label = { Text(">= 75%") }, modifier = Modifier.weight(1f))
                        }

                        Text("Evening Sabha Fines", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = eveningTier1Fine, onValueChange = { eveningTier1Fine = it }, label = { Text("< 25%") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = eveningTier2Fine, onValueChange = { eveningTier2Fine = it }, label = { Text("25%-50%") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = eveningTier3Fine, onValueChange = { eveningTier3Fine = it }, label = { Text(">= 50%") }, modifier = Modifier.weight(1f))
                        }
                    }
                }

                // Breakfast & Theme Settings
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("BREAKFAST & APP PREFERENCES", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                        OutlinedTextField(
                            value = breakfastCost,
                            onValueChange = { breakfastCost = it },
                            label = { Text("Breakfast Cost per Day (₹)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Notifications & Reminders", style = MaterialTheme.typography.bodyLarge)
                            Switch(checked = notificationsEnabled, onCheckedChange = { notificationsEnabled = it })
                        }
                    }
                }

                // Save Button
                Button(
                    onClick = {
                        val newSettings = uiState.settings.copy(
                            morningSabhaTime = runCatching { LocalTime.parse(morningTime) }.getOrDefault(uiState.settings.morningSabhaTime),
                            eveningSabhaTime = runCatching { LocalTime.parse(eveningTime) }.getOrDefault(uiState.settings.eveningSabhaTime),
                            breakfastServiceTime = runCatching { LocalTime.parse(bfServiceTime) }.getOrDefault(uiState.settings.breakfastServiceTime),
                            breakfastDeadlineTime = runCatching { LocalTime.parse(bfDeadlineTime) }.getOrDefault(uiState.settings.breakfastDeadlineTime),

                            morningTier1Fine = morningTier1Fine.toDoubleOrNull() ?: uiState.settings.morningTier1Fine,
                            morningTier2Fine = morningTier2Fine.toDoubleOrNull() ?: uiState.settings.morningTier2Fine,
                            morningTier3Fine = morningTier3Fine.toDoubleOrNull() ?: uiState.settings.morningTier3Fine,

                            eveningTier1Fine = eveningTier1Fine.toDoubleOrNull() ?: uiState.settings.eveningTier1Fine,
                            eveningTier2Fine = eveningTier2Fine.toDoubleOrNull() ?: uiState.settings.eveningTier2Fine,
                            eveningTier3Fine = eveningTier3Fine.toDoubleOrNull() ?: uiState.settings.eveningTier3Fine,

                            breakfastCost = breakfastCost.toDoubleOrNull() ?: uiState.settings.breakfastCost,
                            notificationsEnabled = notificationsEnabled,
                            theme = selectedTheme
                        )
                        viewModel.updateSettings(context, newSettings)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Save Settings", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (activePickerField != null) {
        val currentParsed = when (activePickerField) {
            "morning" -> runCatching { LocalTime.parse(morningTime) }.getOrDefault(LocalTime.of(7, 30))
            "evening" -> runCatching { LocalTime.parse(eveningTime) }.getOrDefault(LocalTime.of(19, 0))
            "bfService" -> runCatching { LocalTime.parse(bfServiceTime) }.getOrDefault(LocalTime.of(8, 30))
            "bfDeadline" -> runCatching { LocalTime.parse(bfDeadlineTime) }.getOrDefault(LocalTime.of(14, 0))
            else -> LocalTime.now()
        }

        M3TimePickerDialog(
            initialTime = currentParsed,
            onTimeSelected = { picked ->
                val formatted = picked.format(DateTimeFormatter.ofPattern("HH:mm"))
                when (activePickerField) {
                    "morning" -> morningTime = formatted
                    "evening" -> eveningTime = formatted
                    "bfService" -> bfServiceTime = formatted
                    "bfDeadline" -> bfDeadlineTime = formatted
                }
                activePickerField = null
            },
            onDismiss = { activePickerField = null }
        )
    }
}
