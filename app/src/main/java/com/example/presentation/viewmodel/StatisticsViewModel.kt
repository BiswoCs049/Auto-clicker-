package com.example.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.entities.SessionHistory
import com.example.data.repository.AutomationRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StatisticsViewModel(
    private val repository: AutomationRepository
) : ViewModel() {

    val totalSessions: StateFlow<Int> = repository.totalSessionsCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalClicks: StateFlow<Long> = repository.totalClicksSum
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val totalDurationMs: StateFlow<Long> = repository.totalDurationSum
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val recentSessions: StateFlow<List<SessionHistory>> = repository.getRecentSessions(50)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}

class StatisticsViewModelFactory(
    private val repository: AutomationRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return StatisticsViewModel(repository) as T
    }
}
