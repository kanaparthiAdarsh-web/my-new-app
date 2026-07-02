package com.example.data.local

import android.content.Context
import android.util.Log
import com.example.domain.model.GridCell
import com.example.domain.model.WordItem
import com.example.domain.model.WordPlacement
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class SavedGameState(
    val levelNumber: Int,
    val categoryId: String,
    val grid: List<List<GridCell>>,
    val wordBank: List<WordItem>,
    val placements: List<WordPlacement>,
    val timeLeftSeconds: Int,
    val score: Int,
    val hintsUsed: Int,
    val extraTimeUsed: Boolean
)

/**
 * Android localStorage implementation utilizing SharedPreferences and Moshi.
 * Encapsulates saving and loading current puzzle state & progress to enable seamless resumes.
 */
class LocalStorage(context: Context) {

    private val sharedPreferences = context.getSharedPreferences("wordwander_local_storage", Context.MODE_PRIVATE)

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val savedGameStateAdapter = moshi.adapter(SavedGameState::class.java)

    /**
     * Saves the current game state and puzzle placements to local storage.
     */
    fun saveGameState(
        levelNumber: Int,
        categoryId: String,
        state: com.example.domain.model.GameState,
        placements: List<WordPlacement>
    ) {
        try {
            val savedState = SavedGameState(
                levelNumber = levelNumber,
                categoryId = categoryId,
                grid = state.grid,
                wordBank = state.wordBank,
                placements = placements,
                timeLeftSeconds = state.timeLeftSeconds,
                score = state.score,
                hintsUsed = state.hintsUsed,
                extraTimeUsed = state.extraTimeUsed
            )
            val jsonString = savedGameStateAdapter.toJson(savedState)
            val key = getGameKey(levelNumber, categoryId)
            sharedPreferences.edit().putString(key, jsonString).apply()
            Log.d("LocalStorage", "Successfully saved game state for level $levelNumber, category $categoryId")
        } catch (e: Exception) {
            Log.e("LocalStorage", "Failed to save game state to local storage", e)
        }
    }

    /**
     * Retrieves the saved game state from local storage.
     */
    fun getSavedGameState(levelNumber: Int, categoryId: String): SavedGameState? {
        val key = getGameKey(levelNumber, categoryId)
        val jsonString = sharedPreferences.getString(key, null) ?: return null
        return try {
            savedGameStateAdapter.fromJson(jsonString)
        } catch (e: Exception) {
            Log.e("LocalStorage", "Failed to load saved game state from local storage", e)
            null
        }
    }

    /**
     * Clears the saved game state from local storage (e.g., when the level is completed).
     */
    fun clearSavedGameState(levelNumber: Int, categoryId: String) {
        val key = getGameKey(levelNumber, categoryId)
        sharedPreferences.edit().remove(key).apply()
        Log.d("LocalStorage", "Cleared saved game state for level $levelNumber, category $categoryId")
    }

    private fun getGameKey(levelNumber: Int, categoryId: String): String {
        return "game_state_${categoryId}_level_${levelNumber}"
    }
}
