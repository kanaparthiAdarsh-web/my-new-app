package com.example.navigation

import android.app.Activity
import android.os.Build
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.WordWanderApp
import com.example.data.local.LocalStorage
import com.example.domain.model.WordCategory
import com.example.haptic.HapticManager
import com.example.audio.AudioManager
import com.example.ui.screens.*
import com.example.viewmodel.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val app = context.applicationContext as WordWanderApp
    val settingsRepo = app.settingsRepository
    val progressRepo = app.progressRepository
    val audioManager = remember { AudioManager(context) }
    val soundEnabledState = settingsRepo.soundEnabled.collectAsState(initial = true)
    val soundEnabled = soundEnabledState.value

    val playClick = {
        audioManager.playSound(AudioManager.SoundType.NAV_CLICK, soundEnabled)
    }

    // Gather active category dynamically as String
    val activeCategoryStringState = settingsRepo.selectedCategory.collectAsState(initial = "animals")

    // Resolve WordCategory enum safely using remember
    val activeCategory = remember(activeCategoryStringState.value) {
        WordCategory.entries.find { it.id == activeCategoryStringState.value } ?: WordCategory.ANIMALS
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = modifier
    ) {
        // 1. Splash Screen
        composable(Routes.SPLASH) {
            SplashScreen(
                onNavigateToMainMenu = {
                    navController.navigate(Routes.MAIN_MENU) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        // 2. Main Menu
        composable(Routes.MAIN_MENU) {
            val menuViewModel: MainMenuViewModel = viewModel(
                factory = MainMenuViewModel.Factory(settingsRepo, progressRepo)
            )
            val currentLevel by menuViewModel.currentLevel.collectAsState()

            MainMenuScreen(
                viewModel = menuViewModel,
                onPlayClick = {
                    playClick()
                    navController.navigate(Routes.buildGameRoute(currentLevel))
                },
                onLevelMapClick = {
                    playClick()
                    navController.navigate(Routes.LEVEL_MAP)
                },
                onCategoriesClick = {
                    playClick()
                    navController.navigate(Routes.CATEGORIES)
                },
                onSettingsClick = {
                    playClick()
                    navController.navigate(Routes.SETTINGS)
                },
                onAiGeneratorClick = {
                    playClick()
                    navController.navigate(Routes.AI_GENERATOR)
                },
                onStatsClick = {
                    playClick()
                    navController.navigate(Routes.STATS)
                }
            )
        }

        // 3. Level Map
        composable(Routes.LEVEL_MAP) {
            val mapViewModel: LevelMapViewModel = viewModel(
                factory = LevelMapViewModel.Factory(settingsRepo, progressRepo)
            )
            val mapState by mapViewModel.uiState.collectAsState()

            LevelMapScreen(
                state = mapState,
                onLevelSelected = { lvl ->
                    playClick()
                    navController.navigate(Routes.buildGameRoute(lvl))
                },
                onBackClick = {
                    playClick()
                    navController.popBackStack()
                }
            )
        }

        // 4. Category Choose Screen
        composable(Routes.CATEGORIES) {
            val scope = rememberCoroutineScope()
            CategoryScreen(
                currentSelectedCategory = activeCategory,
                onCategorySelected = { selected ->
                    playClick()
                    // Persist selected category
                    scope.launch {
                        app.settingsRepository.setSelectedCategory(selected.id)
                    }
                    navController.popBackStack()
                },
                onBackClick = {
                    playClick()
                    navController.popBackStack()
                }
            )
        }

        // 5. Settings Screen
        composable(Routes.SETTINGS) {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.Factory(settingsRepo, progressRepo)
            )
            SettingsScreen(
                viewModel = settingsViewModel,
                onBackClick = {
                    playClick()
                    navController.popBackStack()
                }
            )
        }

        // 6. Game Board
        composable(
            route = Routes.GAME,
            arguments = listOf(
                navArgument("levelNumber") { type = NavType.IntType; defaultValue = 1 }
            )
        ) { backStackEntry ->
            val levelNumber = backStackEntry.arguments?.getInt("levelNumber") ?: 1
            val hapticManager = remember { HapticManager(context) }
            val localStorage = remember { LocalStorage(context) }

            val currentCampaignLevelState = settingsRepo.currentLevel.collectAsState(initial = 1)
            val currentCampaignLevel = currentCampaignLevelState.value

            val levelCategory = remember(levelNumber, activeCategory, currentCampaignLevel) {
                if (levelNumber == currentCampaignLevel) {
                    activeCategory
                } else {
                    WordCategory.entries[(levelNumber - 1) % WordCategory.entries.size]
                }
            }

            // Use remember to prevent re-instantiating game engine during simple recompositions
            val gameViewModel: GameViewModel = viewModel(
                key = "game_vm_lvl_$levelNumber",
                factory = GameViewModel.Factory(
                    settingsRepository = settingsRepo,
                    progressRepository = progressRepo,
                    levelNumber = levelNumber,
                    category = levelCategory,
                    hapticManager = hapticManager,
                    localStorage = localStorage,
                    audioManager = audioManager
                )
            )

            GameScreen(
                viewModel = gameViewModel,
                onNavigateBack = {
                    playClick()
                    navController.popBackStack(Routes.MAIN_MENU, inclusive = false)
                },
                onNavigateToNextLevel = { nextLvl ->
                    playClick()
                    // Navigate to next level and pop the previous game screen so the back button behaves correctly
                    navController.navigate(Routes.buildGameRoute(nextLvl)) {
                        popUpTo(Routes.buildGameRoute(levelNumber)) { inclusive = true }
                    }
                },
                onOpenSettings = {
                    playClick()
                    navController.navigate(Routes.SETTINGS)
                }
            )
        }

        // 7. AI Generator Screen
        composable(Routes.AI_GENERATOR) {
            val aiGeneratorViewModel: AiGeneratorViewModel = viewModel(
                factory = AiGeneratorViewModel.Factory()
            )
            
            AiGeneratorScreen(
                viewModel = aiGeneratorViewModel,
                onNavigateBack = {
                    playClick()
                    navController.popBackStack()
                },
                onPuzzleReady = {
                    playClick()
                    navController.navigate(Routes.AI_GAME)
                }
            )
        }

        // 8. AI Game Screen
        composable(Routes.AI_GAME) {
            val hapticManager = remember { HapticManager(context) }
            val payload = GeneratedPuzzleStorage.currentPayload
            
            if (payload == null) {
                // Fallback if payload isn't found
                LaunchedEffect(Unit) {
                    navController.navigate(Routes.AI_GENERATOR) {
                        popUpTo(Routes.AI_GENERATOR) { inclusive = true }
                    }
                }
            } else {
                val aiGameViewModel: AiGameViewModel = viewModel(
                    key = "ai_game_vm_${payload.theme}",
                    factory = AiGameViewModel.Factory(
                        settingsRepository = settingsRepo,
                        payload = payload,
                        hapticManager = hapticManager,
                        audioManager = audioManager
                    )
                )
                
                AiGameScreen(
                    viewModel = aiGameViewModel,
                    onNavigateBackToGenerator = {
                        playClick()
                        navController.navigate(Routes.AI_GENERATOR) {
                            popUpTo(Routes.AI_GENERATOR) { inclusive = true }
                        }
                    }
                )
            }
        }

        // 9. Stats Screen
        composable(Routes.STATS) {
            val statsViewModel: StatsViewModel = viewModel(
                factory = StatsViewModel.Factory(settingsRepo, progressRepo)
            )
            val colorPaletteState = settingsRepo.colorPalette.collectAsState(initial = "cosmic")
            
            StatsScreen(
                viewModel = statsViewModel,
                audioManager = audioManager,
                soundEnabled = soundEnabled,
                colorPaletteId = colorPaletteState.value,
                onBackClick = {
                    playClick()
                    navController.popBackStack()
                }
            )
        }
    }
}
