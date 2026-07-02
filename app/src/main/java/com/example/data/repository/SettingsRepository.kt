package com.example.data.repository

import com.example.data.datastore.SettingsDataStore
import kotlinx.coroutines.flow.Flow

class SettingsRepository(private val settingsDataStore: SettingsDataStore) {

    val soundEnabled: Flow<Boolean> = settingsDataStore.soundEnabledFlow
    val musicEnabled: Flow<Boolean> = settingsDataStore.musicEnabledFlow
    val vibrationEnabled: Flow<Boolean> = settingsDataStore.vibrationEnabledFlow
    val themeMode: Flow<String> = settingsDataStore.themeModeFlow
    val colorPalette: Flow<String> = settingsDataStore.colorPaletteFlow
    val currentLevel: Flow<Int> = settingsDataStore.currentLevelFlow
    val selectedCategory: Flow<String> = settingsDataStore.selectedCategoryFlow
    val totalCoins: Flow<Int> = settingsDataStore.totalCoinsFlow
    val totalStars: Flow<Int> = settingsDataStore.totalStarsFlow

    suspend fun setSoundEnabled(enabled: Boolean) {
        settingsDataStore.setSoundEnabled(enabled)
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        settingsDataStore.setMusicEnabled(enabled)
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        settingsDataStore.setVibrationEnabled(enabled)
    }

    suspend fun setThemeMode(mode: String) {
        settingsDataStore.setThemeMode(mode)
    }

    suspend fun setColorPalette(paletteId: String) {
        settingsDataStore.setColorPalette(paletteId)
    }

    suspend fun setCurrentLevel(level: Int) {
        settingsDataStore.setCurrentLevel(level)
    }

    suspend fun setSelectedCategory(category: String) {
        settingsDataStore.setSelectedCategory(category)
    }

    suspend fun setTotalCoins(coins: Int) {
        settingsDataStore.setTotalCoins(coins)
    }

    suspend fun setTotalStars(stars: Int) {
        settingsDataStore.setTotalStars(stars)
    }

    suspend fun addCoins(amount: Int) {
        settingsDataStore.addCoins(amount)
    }

    suspend fun deductCoins(amount: Int): Boolean {
        return settingsDataStore.deductCoins(amount)
    }

    suspend fun resetAll() {
        settingsDataStore.clearSettings()
    }
}
