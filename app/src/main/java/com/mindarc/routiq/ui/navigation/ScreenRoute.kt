package com.mindarc.routiq.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class ScreenRoute(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Dashboard : ScreenRoute("dashboard", "Dashboard", Icons.Default.Dashboard)
    object History : ScreenRoute("history", "Attendance", Icons.Default.CalendarMonth)
    object Leave : ScreenRoute("leave", "Leave", Icons.Default.EventNote)
    object Breakfast : ScreenRoute("breakfast", "Breakfast", Icons.Default.Restaurant)
    object Finance : ScreenRoute("finance", "Finance", Icons.Default.AccountBalanceWallet)
    object Settings : ScreenRoute("settings", "Settings", Icons.Default.Settings)
}

val bottomNavItems = listOf(
    ScreenRoute.Dashboard,
    ScreenRoute.History,
    ScreenRoute.Leave,
    ScreenRoute.Breakfast,
    ScreenRoute.Finance,
    ScreenRoute.Settings
)
