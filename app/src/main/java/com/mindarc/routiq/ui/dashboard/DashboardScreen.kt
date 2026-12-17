package com.mindarc.routiq.ui.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mindarc.routiq.R
import com.mindarc.routiq.domain.model.MonthlyReport
import com.mindarc.routiq.domain.model.SabhaSession
import com.mindarc.routiq.ui.components.DashboardSabhaCard
import com.mindarc.routiq.ui.components.StatCard
import com.mindarc.routiq.ui.theme.*
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToAttendance: () -> Unit,
    onNavigateToBreakfast: () -> Unit,
    onNavigateToFinance: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    val dateFormatted = uiState.currentDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault()))

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "Routiq Logo",
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column {
                            Text(
                                text = "Routiq",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = dateFormatted,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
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
                // Today's Overview Title
                Text(
                    text = "Today's Overview",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Grid of 3 Stat Cards
                val report = uiState.monthlyReport
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = "Attendance",
                        value = "%.0f%%".format(report?.fineSummary?.overallAttendancePct ?: 100.0),
                        subtitle = "This Month",
                        icon = Icons.Default.PieChart,
                        accentColor = StatusPresent,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Sabha Fine",
                        value = "₹%.0f".format(report?.fineSummary?.totalSabhaFine ?: 0.0),
                        subtitle = "Total Fine",
                        icon = Icons.Default.AccountBalanceWallet,
                        accentColor = StatusAbsent,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Breakfast",
                        value = "₹%.0f".format(report?.totalBreakfastExpense ?: 0.0),
                        subtitle = "${report?.totalBreakfastDays ?: 0} Days",
                        icon = Icons.Default.Restaurant,
                        accentColor = PrimaryTeal,
                        modifier = Modifier.weight(1f)
                    )
                }

                // MORNING SABHA CARD (Read-only status & reminder on Dashboard)
                DashboardSabhaCard(
                    session = SabhaSession.MORNING,
                    scheduledTime = uiState.settings.morningSabhaTime.format(DateTimeFormatter.ofPattern("hh:mm a")),
                    currentStatus = uiState.morningStatus,
                    note = uiState.morningNote,
                    onOpenAttendance = onNavigateToAttendance
                )

                // EVENING SABHA CARD (Read-only status & reminder on Dashboard)
                DashboardSabhaCard(
                    session = SabhaSession.EVENING,
                    scheduledTime = uiState.settings.eveningSabhaTime.format(DateTimeFormatter.ofPattern("hh:mm a")),
                    currentStatus = uiState.eveningStatus,
                    note = uiState.eveningNote,
                    onOpenAttendance = onNavigateToAttendance
                )

                // TOMORROW'S BREAKFAST CARD (Read-only information card)
                DashboardBreakfastCard(
                    breakfastStatus = uiState.tomorrowBreakfastStatus,
                    isLocked = uiState.isBreakfastLocked,
                    isOnLeave = uiState.tomorrowIsOnLeave,
                    cost = uiState.settings.breakfastCost,
                    deadlineTime = uiState.settings.breakfastDeadlineTime.format(DateTimeFormatter.ofPattern("hh:mm a")),
                    onOpenBreakfast = onNavigateToBreakfast
                )

                // MONTHLY FINANCIAL SUMMARY CARD
                if (report != null) {
                    MonthlySummaryCard(
                        report = report,
                        onViewDetails = onNavigateToFinance
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun DashboardBreakfastCard(
    breakfastStatus: String,
    isLocked: Boolean,
    isOnLeave: Boolean,
    cost: Double,
    deadlineTime: String,
    onOpenBreakfast: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
            .clickable { onOpenBreakfast() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TOMORROW'S BREAKFAST",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isLocked) "Selection Locked (Deadline $deadlineTime)" else "Deadline: $deadlineTime today",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isLocked) StatusAbsent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when {
                                isOnLeave -> StatusLeaveBg
                                breakfastStatus == "YES" -> StatusPresentBg
                                else -> StatusAbsentBg
                            }
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = when {
                            isOnLeave -> "ON LEAVE"
                            breakfastStatus == "YES" -> "HAVING (₹%.0f)".format(cost)
                            else -> "SKIPPING (₹0)"
                        },
                        color = when {
                            isOnLeave -> StatusLeave
                            breakfastStatus == "YES" -> StatusPresent
                            else -> StatusAbsent
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action / Info Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        isOnLeave -> "Covered by scheduled leave"
                        isLocked -> "Selection locked for tomorrow"
                        else -> "Notification selection active"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "View Breakdown",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "View Breakdown",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MonthlySummaryCard(
    report: MonthlyReport,
    onViewDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MONTHLY FINANCIAL SUMMARY",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(onClick = onViewDetails) {
                    Text("View Details", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Sabha Fines", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("₹%.2f".format(report.fineSummary.totalSabhaFine), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text("Breakfast", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("₹%.2f".format(report.totalBreakfastExpense), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text("Combined Total", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("₹%.2f".format(report.combinedTotalExpense), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PrimaryTeal)
                }
            }
        }
    }
}
