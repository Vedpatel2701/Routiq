package com.mindarc.routiq.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.mindarc.routiq.domain.model.AppTheme
import com.mindarc.routiq.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalTime

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val MORNING_SABHA_TIME = stringPreferencesKey("morning_sabha_time")
        val EVENING_SABHA_TIME = stringPreferencesKey("evening_sabha_time")
        val BREAKFAST_SERVICE_TIME = stringPreferencesKey("breakfast_service_time")
        val BREAKFAST_DEADLINE_TIME = stringPreferencesKey("breakfast_deadline_time")

        val MORNING_TIER1_THRESHOLD = doublePreferencesKey("morning_tier1_threshold")
        val MORNING_TIER1_FINE = doublePreferencesKey("morning_tier1_fine")
        val MORNING_TIER2_THRESHOLD = doublePreferencesKey("morning_tier2_threshold")
        val MORNING_TIER2_FINE = doublePreferencesKey("morning_tier2_fine")
        val MORNING_TIER3_FINE = doublePreferencesKey("morning_tier3_fine")

        val EVENING_TIER1_THRESHOLD = doublePreferencesKey("evening_tier1_threshold")
        val EVENING_TIER1_FINE = doublePreferencesKey("evening_tier1_fine")
        val EVENING_TIER2_THRESHOLD = doublePreferencesKey("evening_tier2_threshold")
        val EVENING_TIER2_FINE = doublePreferencesKey("evening_tier2_fine")
        val EVENING_TIER3_FINE = doublePreferencesKey("evening_tier3_fine")

        val BREAKFAST_COST = doublePreferencesKey("breakfast_cost")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val APP_THEME = stringPreferencesKey("app_theme")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")

        val MORNING_REMINDER_TIME = stringPreferencesKey("morning_reminder_time")
        val EVENING_REMINDER_TIME = stringPreferencesKey("evening_reminder_time")
        val BREAKFAST_REMINDER_TIME = stringPreferencesKey("breakfast_reminder_time")
    }

    val userSettingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val defaultSettings = UserSettings()
        UserSettings(
            morningSabhaTime = prefs[Keys.MORNING_SABHA_TIME]?.let { parseLocalTime(it) } ?: defaultSettings.morningSabhaTime,
            eveningSabhaTime = prefs[Keys.EVENING_SABHA_TIME]?.let { parseLocalTime(it) } ?: defaultSettings.eveningSabhaTime,
            breakfastServiceTime = prefs[Keys.BREAKFAST_SERVICE_TIME]?.let { parseLocalTime(it) } ?: defaultSettings.breakfastServiceTime,
            breakfastDeadlineTime = prefs[Keys.BREAKFAST_DEADLINE_TIME]?.let { parseLocalTime(it) } ?: defaultSettings.breakfastDeadlineTime,

            morningTier1ThresholdPct = prefs[Keys.MORNING_TIER1_THRESHOLD] ?: defaultSettings.morningTier1ThresholdPct,
            morningTier1Fine = prefs[Keys.MORNING_TIER1_FINE] ?: defaultSettings.morningTier1Fine,
            morningTier2ThresholdPct = prefs[Keys.MORNING_TIER2_THRESHOLD] ?: defaultSettings.morningTier2ThresholdPct,
            morningTier2Fine = prefs[Keys.MORNING_TIER2_FINE] ?: defaultSettings.morningTier2Fine,
            morningTier3Fine = prefs[Keys.MORNING_TIER3_FINE] ?: defaultSettings.morningTier3Fine,

            eveningTier1ThresholdPct = prefs[Keys.EVENING_TIER1_THRESHOLD] ?: defaultSettings.eveningTier1ThresholdPct,
            eveningTier1Fine = prefs[Keys.EVENING_TIER1_FINE] ?: defaultSettings.eveningTier1Fine,
            eveningTier2ThresholdPct = prefs[Keys.EVENING_TIER2_THRESHOLD] ?: defaultSettings.eveningTier2ThresholdPct,
            eveningTier2Fine = prefs[Keys.EVENING_TIER2_FINE] ?: defaultSettings.eveningTier2Fine,
            eveningTier3Fine = prefs[Keys.EVENING_TIER3_FINE] ?: defaultSettings.eveningTier3Fine,

            breakfastCost = prefs[Keys.BREAKFAST_COST] ?: defaultSettings.breakfastCost,
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: defaultSettings.currencySymbol,
            theme = prefs[Keys.APP_THEME]?.let { runCatching { AppTheme.valueOf(it) }.getOrNull() } ?: defaultSettings.theme,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: defaultSettings.notificationsEnabled,

            morningReminderTime = prefs[Keys.MORNING_REMINDER_TIME]?.let { parseLocalTime(it) } ?: defaultSettings.morningReminderTime,
            eveningReminderTime = prefs[Keys.EVENING_REMINDER_TIME]?.let { parseLocalTime(it) } ?: defaultSettings.eveningReminderTime,
            breakfastReminderTime = prefs[Keys.BREAKFAST_REMINDER_TIME]?.let { parseLocalTime(it) } ?: defaultSettings.breakfastReminderTime
        )
    }

    suspend fun updateSettings(settings: UserSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.MORNING_SABHA_TIME] = settings.morningSabhaTime.toString()
            prefs[Keys.EVENING_SABHA_TIME] = settings.eveningSabhaTime.toString()
            prefs[Keys.BREAKFAST_SERVICE_TIME] = settings.breakfastServiceTime.toString()
            prefs[Keys.BREAKFAST_DEADLINE_TIME] = settings.breakfastDeadlineTime.toString()

            prefs[Keys.MORNING_TIER1_THRESHOLD] = settings.morningTier1ThresholdPct
            prefs[Keys.MORNING_TIER1_FINE] = settings.morningTier1Fine
            prefs[Keys.MORNING_TIER2_THRESHOLD] = settings.morningTier2ThresholdPct
            prefs[Keys.MORNING_TIER2_FINE] = settings.morningTier2Fine
            prefs[Keys.MORNING_TIER3_FINE] = settings.morningTier3Fine

            prefs[Keys.EVENING_TIER1_THRESHOLD] = settings.eveningTier1ThresholdPct
            prefs[Keys.EVENING_TIER1_FINE] = settings.eveningTier1Fine
            prefs[Keys.EVENING_TIER2_THRESHOLD] = settings.eveningTier2ThresholdPct
            prefs[Keys.EVENING_TIER2_FINE] = settings.eveningTier2Fine
            prefs[Keys.EVENING_TIER3_FINE] = settings.eveningTier3Fine

            prefs[Keys.BREAKFAST_COST] = settings.breakfastCost
            prefs[Keys.CURRENCY_SYMBOL] = settings.currencySymbol
            prefs[Keys.APP_THEME] = settings.theme.name
            prefs[Keys.NOTIFICATIONS_ENABLED] = settings.notificationsEnabled

            prefs[Keys.MORNING_REMINDER_TIME] = settings.morningReminderTime.toString()
            prefs[Keys.EVENING_REMINDER_TIME] = settings.eveningReminderTime.toString()
            prefs[Keys.BREAKFAST_REMINDER_TIME] = settings.breakfastReminderTime.toString()
        }
    }

    private fun parseLocalTime(timeStr: String): LocalTime {
        return try {
            LocalTime.parse(timeStr)
        } catch (e: Exception) {
            LocalTime.of(8, 0)
        }
    }
}
