package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.ProgressRepository
import com.example.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainMenuViewModel(
    private val settingsRepository: SettingsRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    init {
        viewModelScope.launch {
            try {
                progressRepository.recordLogin()
            } catch (e: Exception) {
                Log.e("MainMenuViewModel", "Failed to record login timestamp on app startup", e)
            }
        }
    }

    val currentLevel: StateFlow<Int> = settingsRepository.currentLevel
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    val totalCoins: StateFlow<Int> = settingsRepository.totalCoins
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 200)

    val totalStars: StateFlow<Int> = settingsRepository.totalStars
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Aggregate statistics from the Room database
    val totalSolvedLevels: StateFlow<Int> = progressRepository.allProgress
        .map { list -> list.filter { it.completed }.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalHighScore: StateFlow<Int> = progressRepository.allProgress
        .map { list -> list.sumOf { it.bestScore } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val loginStreak: StateFlow<Int> = progressRepository.loginStreak
        .map { it?.streakCount ?: 1 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    class Factory(
        private val settingsRepository: SettingsRepository,
        private val progressRepository: ProgressRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainMenuViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return MainMenuViewModel(settingsRepository, progressRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
