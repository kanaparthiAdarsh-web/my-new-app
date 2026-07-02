package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.api.PuzzlePayload
import com.example.data.repository.SettingsRepository
import com.example.viewmodel.AiGameViewModel
import com.example.viewmodel.AiGeneratorViewModel
import com.example.viewmodel.InspirationTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AiFeaturesTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testAiGeneratorViewModelInitialState() = runTest {
        val viewModel = AiGeneratorViewModel()

        assertEquals("", viewModel.promptInput.value)
        assertFalse(viewModel.isGenerating.value)
        assertNull(viewModel.error.value)
        assertFalse(viewModel.generationSuccess.value)
    }

    @Test
    fun testAiGeneratorViewModelPromptChangeAndInspiration() = runTest {
        val viewModel = AiGeneratorViewModel()

        viewModel.onPromptChange("Greek Mythology")
        assertEquals("Greek Mythology", viewModel.promptInput.value)

        // Select an inspiration chip
        val theme = InspirationTheme("🦖 Dinosaurs", "Prehistoric beasts like T-Rex, Triceratops, Raptor")
        viewModel.selectInspiration(theme)
        assertEquals("Dinosaurs", viewModel.promptInput.value)
    }

    @Test
    fun testAiGameViewModelInitializationAndPause() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val app = context.applicationContext as WordWanderApp
        val settingsRepo = app.settingsRepository

        val testPayload = PuzzlePayload(
            theme = "COFFEE STYLE",
            description = "Find coffee flavors",
            words = listOf("ESPRESSO", "LATTE", "MOCHA", "BREW")
        )

        val gameViewModel = AiGameViewModel(
            settingsRepository = settingsRepo,
            payload = testPayload,
            hapticManager = null
        )

        // Run pending initialization task without advancing virtual clock time
        testDispatcher.scheduler.runCurrent()

        val state = gameViewModel.gameState.value
        assertNotNull(state)
        assertEquals(180, state?.timeLeftSeconds)
        assertFalse(state?.isPaused == true)
        assertFalse(state?.isLevelComplete == true)
        assertFalse(state?.isGameOver == true)
        assertTrue(state?.wordBank?.isNotEmpty() == true) // Verify successfully placed words

        // Test toggle pause state
        gameViewModel.handleEvent(com.example.domain.model.GameEvent.TogglePause)
        assertTrue(gameViewModel.gameState.value?.isPaused == true)

        gameViewModel.handleEvent(com.example.domain.model.GameEvent.TogglePause)
        assertFalse(gameViewModel.gameState.value?.isPaused == true)
    }
}
