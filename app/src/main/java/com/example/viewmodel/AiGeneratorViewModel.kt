package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.api.Content
import com.example.data.api.GenerateContentRequest
import com.example.data.api.GenerationConfig
import com.example.data.api.Part
import com.example.data.api.PuzzlePayload
import com.example.data.api.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Thread-safe memory storage to share the dynamically generated Gemini puzzle
 * with the game screen, preventing route argument overflow issues in Jetpack Navigation.
 */
object GeneratedPuzzleStorage {
    var currentPayload: PuzzlePayload? = null
}

class AiGeneratorViewModel : ViewModel() {

    private val TAG = "AiGeneratorViewModel"

    private val _promptInput = MutableStateFlow("")
    val promptInput: StateFlow<String> = _promptInput.asStateFlow()

    private val _selectedDifficulty = MutableStateFlow("Medium")
    val selectedDifficulty: StateFlow<String> = _selectedDifficulty.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _generationSuccess = MutableStateFlow(false)
    val generationSuccess: StateFlow<Boolean> = _generationSuccess.asStateFlow()

    // Fun inspirational suggestions for word search themes
    val inspirationCategories = listOf(
        InspirationTheme("🦖 Dinosaurs", "Prehistoric beasts like T-Rex, Triceratops, Raptor"),
        InspirationTheme("🌌 Deep Space", "Astro phenomena: Nebulas, Black Holes, Supernovas"),
        InspirationTheme("☕ Cafe Brews", "Coffee varieties: Espresso, Macchiato, Latte, Mocha"),
        InspirationTheme("🧜‍♀️ Mythology", "Mythological gods and legendary beasts"),
        InspirationTheme("🍨 Ice Cream", "Sweet gelato and sundae flavors"),
        InspirationTheme("🛡️ Fantasy RPG", "Roleplaying tropes: Quest, Dragon, Armor, Spell"),
        InspirationTheme("🕵️ Detective", "Mystery sleuth: Clue, Magnify, Suspect, Proof"),
        InspirationTheme("🌊 Coral Reef", "Marine animals: Clownfish, Anemone, Shark, Eel")
    )

    fun onPromptChange(value: String) {
        _promptInput.value = value
    }

    fun onDifficultyChange(value: String) {
        _selectedDifficulty.value = value
    }

    fun selectInspiration(theme: InspirationTheme) {
        _promptInput.value = theme.title.substringAfter(" ").trim()
    }

    fun generatePuzzle(onSuccess: () -> Unit) {
        val themeText = _promptInput.value.trim()
        if (themeText.isEmpty()) {
            _error.value = "Please enter or select a topic theme!"
            return
        }

        val diff = _selectedDifficulty.value

        _isGenerating.value = true
        _error.value = null
        _generationSuccess.value = false

        viewModelScope.launch {
            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    throw IllegalStateException("Gemini API Key is not configured. Please add it to the Secrets panel in AI Studio.")
                }

                val prompt = """
                    Generate a set of themed words for a word-search puzzle about: $themeText.
                    The chosen difficulty level is: $diff.
                    
                    Adjust the word complexity, vocabulary rarity, and word count according to the difficulty level:
                    - If difficulty is "Easy": Generate exactly 5 very short, simple, common words appropriate for beginners/children (each 3 to 5 characters long).
                    - If difficulty is "Medium": Generate exactly 7 moderate words of standard complexity (each 4 to 8 characters long).
                    - If difficulty is "Hard": Generate exactly 9 challenging, advanced, long, or obscure theme words (each 5 to 11 characters long).
                    
                    Each word MUST contain only letters A-Z (no spaces, hyphens, or special characters).
                    Provide the response as a JSON object with this exact structure:
                    {
                      "theme": "A short capitalized name for the theme (max 18 chars)",
                      "description": "A clever descriptive clue about what words to find (max 50 chars)",
                      "words": ["WORD1", "WORD2", "WORD3"],
                      "difficulty": "$diff"
                    }
                    The JSON object must be fully valid. Return only the JSON format and nothing else.
                """.trimIndent()

                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                    generationConfig = GenerationConfig(
                        responseMimeType = "application/json",
                        temperature = 1.0f
                    ),
                    systemInstruction = Content(parts = listOf(Part(text = "You are a playful word puzzle assistant that outputs only valid JSON schemas.")))
                )

                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.service.generateContent(
                        model = "gemini-3.5-flash",
                        apiKey = apiKey,
                        request = request
                    )
                }

                val textResponse = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (textResponse == null) {
                    throw IllegalStateException("Did not receive a response text from Gemini.")
                }

                Log.d(TAG, "Gemini Raw Response: $textResponse")

                val payload = withContext(Dispatchers.Default) {
                    val adapter = RetrofitClient.moshiInstance.adapter(PuzzlePayload::class.java)
                    adapter.fromJson(textResponse)
                }

                if (payload == null || payload.words.isEmpty()) {
                    throw IllegalStateException("Failed to parse word list from Gemini output.")
                }

                // Sanitize word list to uppercase and remove empty/invalid ones
                val sanitizedWords = payload.words
                    .map { it.uppercase().trim().replace(Regex("[^A-Z]"), "") }
                    .filter { it.length in 3..12 }

                if (sanitizedWords.size < 3) {
                    throw IllegalStateException("Generated words are too short or too few to construct a puzzle grid.")
                }

                val sanitizedPayload = payload.copy(words = sanitizedWords, difficulty = diff)

                GeneratedPuzzleStorage.currentPayload = sanitizedPayload
                _generationSuccess.value = true
                _isGenerating.value = false
                
                withContext(Dispatchers.Main) {
                    onSuccess()
                }

            } catch (e: Exception) {
                Log.e(TAG, "Generation Error", e)
                _error.value = when {
                    e.message?.contains("API Key") == true -> "Gemini API key is missing or invalid. Please set up GEMINI_API_KEY in the Secrets panel."
                    else -> "Failed to generate puzzle: ${e.localizedMessage ?: "Unknown network error"}"
                }
                _isGenerating.value = false
            }
        }
    }

    class Factory : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AiGeneratorViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return AiGeneratorViewModel() as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

data class InspirationTheme(
    val iconAndTitle: String,
    val subtitle: String
) {
    val title: String get() = iconAndTitle
}
