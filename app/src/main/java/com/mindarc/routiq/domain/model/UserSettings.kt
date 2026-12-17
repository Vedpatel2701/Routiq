package com.mindarc.routiq.domain.model

import java.time.LocalTime

enum class AppTheme {
    SYSTEM, LIGHT, DARK
}

data class UserSettings(
    val morningSabhaTime: LocalTime = LocalTime.of(7, 30),
    val eveningSabhaTime: LocalTime = LocalTime.of(19, 0),
    val breakfastServiceTime: LocalTime = LocalTime.of(8, 30),
    val breakfastDeadlineTime: LocalTime = LocalTime.of(14, 0),

    // Morning Fine Rates
    val morningTier1ThresholdPct: Double = 50.0, // below 50%
    val morningTier1Fine: Double = 3.0,
    val morningTier2ThresholdPct: Double = 75.0, // 50% to < 75%
    val morningTier2Fine: Double = 10.0,
    val morningTier3Fine: Double = 20.0,         // >= 75%

    // Evening Fine Rates
    val eveningTier1ThresholdPct: Double = 25.0, // below 25%
    val eveningTier1Fine: Double = 5.0,
    val eveningTier2ThresholdPct: Double = 50.0, // 25% to < 50%
    val eveningTier2Fine: Double = 10.0,
    val eveningTier3Fine: Double = 20.0,         // >= 50%

    // Breakfast
    val breakfastCost: Double = 25.0,

    // General
    val currencySymbol: String = "₹",
    val theme: AppTheme = AppTheme.SYSTEM,
    val notificationsEnabled: Boolean = true,
    val morningReminderTime: LocalTime = LocalTime.of(7, 30),
    val eveningReminderTime: LocalTime = LocalTime.of(19, 0),
    val breakfastReminderTime: LocalTime = LocalTime.of(13, 0)
)
