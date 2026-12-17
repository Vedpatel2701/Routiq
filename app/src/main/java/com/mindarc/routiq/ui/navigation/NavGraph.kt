package com.mindarc.routiq.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.mindarc.routiq.RoutiqApplication
import com.mindarc.routiq.ui.breakfast.BreakfastScreen
import com.mindarc.routiq.ui.breakfast.BreakfastViewModel
import com.mindarc.routiq.ui.dashboard.DashboardScreen
import com.mindarc.routiq.ui.dashboard.DashboardViewModel
import com.mindarc.routiq.ui.finance.FinanceScreen
import com.mindarc.routiq.ui.finance.FinanceViewModel
import com.mindarc.routiq.ui.history.HistoryScreen
import com.mindarc.routiq.ui.history.HistoryViewModel
import com.mindarc.routiq.ui.leave.LeaveScreen
import com.mindarc.routiq.ui.leave.LeaveViewModel
import com.mindarc.routiq.ui.settings.SettingsScreen
import com.mindarc.routiq.ui.settings.SettingsViewModel

@Composable
fun MainNavScreen(
    navController: NavHostController,
    app: RoutiqApplication
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                bottomNavItems.forEach { item ->
                    val selected = currentRoute == item.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (currentRoute != item.route) {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = {
                            Text(
                                text = item.title,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 10.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ScreenRoute.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(ScreenRoute.Dashboard.route) {
                val dashboardViewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory(app.repository))
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    onNavigateToAttendance = { navController.navigate(ScreenRoute.History.route) },
                    onNavigateToBreakfast = { navController.navigate(ScreenRoute.Breakfast.route) },
                    onNavigateToFinance = { navController.navigate(ScreenRoute.Finance.route) }
                )
            }

            composable(ScreenRoute.History.route) {
                val historyViewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory(app.repository))
                HistoryScreen(viewModel = historyViewModel)
            }

            composable(ScreenRoute.Leave.route) {
                val leaveViewModel: LeaveViewModel = viewModel(factory = LeaveViewModel.Factory(app.repository))
                LeaveScreen(viewModel = leaveViewModel)
            }

            composable(ScreenRoute.Breakfast.route) {
                val breakfastViewModel: BreakfastViewModel = viewModel(factory = BreakfastViewModel.Factory(app.repository))
                BreakfastScreen(viewModel = breakfastViewModel)
            }

            composable(ScreenRoute.Finance.route) {
                val financeViewModel: FinanceViewModel = viewModel(factory = FinanceViewModel.Factory(app.repository))
                FinanceScreen(viewModel = financeViewModel)
            }

            composable(ScreenRoute.Settings.route) {
                val settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(app.repository))
                SettingsScreen(viewModel = settingsViewModel)
            }
        }
    }
}
