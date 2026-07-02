package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.LevelProgressEntity
import com.example.data.repository.ProgressRepository
import com.example.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class LevelMapState(
    val currentLevel: Int = 1,
    val completedLevels: Map<Int, LevelProgressEntity> = emptyMap(),
    val totalCoins: Int = 200,
    val totalStars: Int = 0
)

class LevelMapViewModel(
    private val settingsRepository: SettingsRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    val uiState: StateFlow<LevelMapState> = combine(
        settingsRepository.currentLevel,
        progressRepository.allProgress,
        settingsRepository.totalCoins,
        settingsRepository.totalStars
    ) { currentLevel, progressList, coins, stars ->
        LevelMapState(
            currentLevel = currentLevel,
            completedLevels = progressList.associateBy { it.levelNumber },
            totalCoins = coins,
            totalStars = stars
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LevelMapState()
    )

    class Factory(
        private val settingsRepository: SettingsRepository,
        private val progressRepository: ProgressRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(LevelMapViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return LevelMapViewModel(settingsRepository, progressRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
