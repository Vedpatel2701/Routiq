package com.mindarc.routiq.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mindarc.routiq.data.repository.RoutiqRepository
import com.mindarc.routiq.domain.model.AppTheme
import com.mindarc.routiq.domain.model.UserSettings
import com.mindarc.routiq.notifications.AlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalTime

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val isLoading: Boolean = true,
    val message: String? = null
)

class SettingsViewModel(
    private val repository: RoutiqRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.userSettingsFlow.collect { settings ->
                _uiState.value = SettingsUiState(settings = settings, isLoading = false)
            }
        }
    }

    fun updateSettings(context: Context, newSettings: UserSettings) {
        viewModelScope.launch {
            repository.updateUserSettings(newSettings)
            AlarmScheduler.scheduleAllReminders(context, newSettings)
            _uiState.value = _uiState.value.copy(
                settings = newSettings,
                message = "Settings updated successfully"
            )
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    class Factory(private val repository: RoutiqRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(repository) as T
        }
    }
}
