package com.example.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "wordwander_quest_settings")

class SettingsDataStore(private val context: Context) {

    private val dataStore = context.settingsDataStore

    companion object {
        val KEY_SOUND = booleanPreferencesKey("sound_enabled")
        val KEY_MUSIC = booleanPreferencesKey("music_enabled")
        val KEY_VIBRATION = booleanPreferencesKey("vibration_enabled")
        val KEY_THEME = stringPreferencesKey("theme_mode")
        val KEY_COLOR_PALETTE = stringPreferencesKey("grid_color_palette")
        val KEY_CURRENT_LEVEL = intPreferencesKey("current_level")
        val KEY_SELECTED_CATEGORY = stringPreferencesKey("selected_category")
        val KEY_TOTAL_COINS = intPreferencesKey("total_coins")
        val KEY_TOTAL_STARS = intPreferencesKey("total_stars")
    }

    val soundEnabledFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_SOUND] ?: true
    }

    val musicEnabledFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_MUSIC] ?: true
    }

    val vibrationEnabledFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_VIBRATION] ?: true
    }

    val themeModeFlow: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_THEME] ?: "system"
    }

    val colorPaletteFlow: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_COLOR_PALETTE] ?: "cosmic"
    }

    val currentLevelFlow: Flow<Int> = dataStore.data.map { prefs ->
        prefs[KEY_CURRENT_LEVEL] ?: 1
    }

    val selectedCategoryFlow: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_SELECTED_CATEGORY] ?: "animals"
    }

    val totalCoinsFlow: Flow<Int> = dataStore.data.map { prefs ->
        prefs[KEY_TOTAL_COINS] ?: 200 // Start with 200 coins for hints!
    }

    val totalStarsFlow: Flow<Int> = dataStore.data.map { prefs ->
        prefs[KEY_TOTAL_STARS] ?: 0
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_SOUND] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_MUSIC] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_VIBRATION] = enabled }
    }

    suspend fun setThemeMode(mode: String) {
        dataStore.edit { prefs -> prefs[KEY_THEME] = mode }
    }

    suspend fun setColorPalette(paletteId: String) {
        dataStore.edit { prefs -> prefs[KEY_COLOR_PALETTE] = paletteId }
    }

    suspend fun setCurrentLevel(level: Int) {
        dataStore.edit { prefs -> prefs[KEY_CURRENT_LEVEL] = level }
    }

    suspend fun setSelectedCategory(category: String) {
        dataStore.edit { prefs -> prefs[KEY_SELECTED_CATEGORY] = category }
    }

    suspend fun setTotalCoins(coins: Int) {
        dataStore.edit { prefs -> prefs[KEY_TOTAL_COINS] = coins }
    }

    suspend fun setTotalStars(stars: Int) {
        dataStore.edit { prefs -> prefs[KEY_TOTAL_STARS] = stars }
    }

    suspend fun addCoins(amount: Int) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_TOTAL_COINS] ?: 200
            prefs[KEY_TOTAL_COINS] = current + amount
        }
    }

    suspend fun deductCoins(amount: Int): Boolean {
        var success = false
        dataStore.edit { prefs ->
            val current = prefs[KEY_TOTAL_COINS] ?: 200
            if (current >= amount) {
                prefs[KEY_TOTAL_COINS] = current - amount
                success = true
            }
        }
        return success
    }

    suspend fun clearSettings() {
        dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
