package com.example.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.AdManager
import com.example.ads.findActivity
import com.example.domain.model.GameEvent
import com.example.ui.components.*
import com.example.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToNextLevel: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context.findActivity()
    val gameStateState by viewModel.gameState.collectAsState()
    val state = gameStateState
    val colorPaletteState by viewModel.colorPalette.collectAsState()
    val colorPalette = colorPaletteState

    // Show brief toast alerts for game actions (e.g. "Found word!")
    LaunchedEffect(state?.message) {
        state?.message?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.handleEvent(GameEvent.DismissMessage)
        }
    }

    LaunchedEffect(state?.userMessage) {
        state?.userMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            viewModel.handleEvent(GameEvent.DismissMessage)
        }
    }

    if (state == null) {
        PremiumPuzzleBackground {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PremiumTealGlow)
            }
        }
        return
    }

    // STATE MACHINE RENDERING
    when {
        state.isLevelComplete -> {
            // Trigger interstitial ad completion loading safely
            LaunchedEffect(Unit) {
                if (activity != null) {
                    AdManager.showInterstitial(activity, state.levelConfig.levelNumber) {
                        // Preload next
                        AdManager.loadInterstitial(activity)
                    }
                }
            }

            LevelCompleteScreen(
                levelNumber = state.levelConfig.levelNumber,
                score = state.score,
                stars = state.earnedStars,
                timeLeftSeconds = state.timeLeftSeconds,
                hintsUsed = state.hintsUsed,
                coinsEarned = state.coinsEarned,
                onNextLevelClick = {
                    onNavigateToNextLevel(state.levelConfig.levelNumber + 1)
                },
                onReplayClick = {
                    viewModel.handleEvent(GameEvent.ResetLevel)
                },
                onHomeClick = onNavigateBack,
                onDoubleCoinsSuccess = {
                    viewModel.doubleCoinsOnAdSuccess()
                }
            )
        }
        state.isGameOver -> {
            GameOverScreen(
                onReplayClick = {
                    viewModel.handleEvent(GameEvent.ResetLevel)
                },
                onHomeClick = onNavigateBack,
                onExtraTimeAdSuccess = {
                    viewModel.addExtraTimeOnAdSuccess()
                }
            )
        }
        else -> {
            // NORMAL GAMEPLAY SCENE
            PremiumPuzzleBackground {
                GlitterSparkleOverlay()

                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 1. Premium Top HUD Bar
                        PuzzleTopGameBar(
                            title = "Level ${state.levelConfig.levelNumber}",
                            subtitle = state.levelConfig.category.displayName,
                            timeLeftSeconds = state.timeLeftSeconds,
                            score = state.score,
                            coins = state.coinsEarned,
                            onPauseClick = { viewModel.handleEvent(GameEvent.TogglePause) }
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // 2. Word selection puzzle grid container
                        PuzzleGrid(
                            grid = state.grid,
                            selectedCells = state.selectedCells,
                            onDragStart = { cell -> viewModel.handleEvent(GameEvent.StartDrag(cell)) },
                            onDragMove = { cell -> viewModel.handleEvent(GameEvent.HoverCell(cell)) },
                            onDragEnd = { viewModel.handleEvent(GameEvent.EndDrag) },
                            paletteId = colorPalette,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // 3. Premium Words lists bank
                        WordBank(words = state.wordBank)

                        Spacer(modifier = Modifier.height(14.dp))

                        // 4. Premium Hint button with coin cost indicator
                        PremiumHintButton(
                            cost = 50,
                            onClick = { viewModel.handleEvent(GameEvent.UseHint) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // 5. Sponsored banner ad with safe spacing and matching frame
                        SponsoredSafeContainer(
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            com.example.ads.BannerAdComposable()
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // 4. Overlaid pause dialog if active
                    if (state.isPaused) {
                        PauseDialog(
                            onResume = { viewModel.handleEvent(GameEvent.TogglePause) },
                            onRestart = {
                                viewModel.handleEvent(GameEvent.ResetLevel)
                                viewModel.handleEvent(GameEvent.TogglePause) // Unpause
                            },
                            onHome = onNavigateBack,
                            onSettings = onOpenSettings
                        )
                    }

                    // 5. Overlaid time up dialog if active
                    if (state.isTimeUp) {
                        TimeUpDialog(
                            extraTimeSeconds = state.extraTimeSecondsAvailable,
                            isAdLoading = state.isRewardAdLoading,
                            extraTimeUsed = state.extraTimeUsed,
                            onWatchAdClick = {
                                if (activity != null) {
                                    viewModel.handleEvent(GameEvent.WatchAdForExtraTimeClicked)
                                    AdManager.showRewardedForExtraTime(
                                        activity = activity,
                                        onRewardEarned = {
                                            viewModel.handleEvent(GameEvent.RewardedExtraTimeEarned)
                                        },
                                        onAdUnavailable = {
                                            viewModel.handleEvent(GameEvent.RewardedExtraTimeFailed)
                                        },
                                        onAdClosed = {
                                            // Handle VM loading reset if closed
                                            viewModel.handleEvent(GameEvent.DismissMessage)
                                        }
                                    )
                                } else {
                                    viewModel.handleEvent(GameEvent.RewardedExtraTimeEarned)
                                }
                            },
                            onRestartClick = {
                                viewModel.handleEvent(GameEvent.RestartAfterTimeUp)
                            },
                            onExitClick = {
                                viewModel.handleEvent(GameEvent.ExitAfterTimeUp)
                                onNavigateBack()
                            }
                        )
                    }
                }
            }
        }
    }
}
