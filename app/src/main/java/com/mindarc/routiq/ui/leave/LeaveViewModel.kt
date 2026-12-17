package com.mindarc.routiq.ui.leave

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mindarc.routiq.data.local.entity.LeaveEntity
import com.mindarc.routiq.data.repository.RoutiqRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LeaveUiState(
    val leaves: List<LeaveEntity> = emptyList(),
    val isLoading: Boolean = true
)

class LeaveViewModel(
    private val repository: RoutiqRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LeaveUiState())
    val uiState: StateFlow<LeaveUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getLeaves().collect { leavesList ->
                _uiState.value = LeaveUiState(leaves = leavesList, isLoading = false)
            }
        }
    }

    fun saveLeave(
        id: Long = 0,
        startDate: String,
        startTime: String,
        endDate: String,
        endTime: String,
        reason: String?
    ) {
        viewModelScope.launch {
            val entity = LeaveEntity(
                id = id,
                startDate = startDate,
                startTime = startTime,
                endDate = endDate,
                endTime = endTime,
                reason = reason?.ifBlank { null }
            )
            repository.addOrUpdateLeave(entity)
        }
    }

    fun deleteLeave(leaveId: Long) {
        viewModelScope.launch {
            repository.deleteLeave(leaveId)
        }
    }

    class Factory(private val repository: RoutiqRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LeaveViewModel(repository) as T
        }
    }
}
