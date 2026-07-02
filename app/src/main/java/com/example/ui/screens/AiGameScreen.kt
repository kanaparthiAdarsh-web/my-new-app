package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.model.GameEvent
import com.example.ui.components.*
import com.example.viewmodel.AiGameViewModel
import com.example.ads.BannerAdComposable

@Composable
fun AiGameScreen(
    viewModel: AiGameViewModel,
    onNavigateBackToGenerator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val gameState by viewModel.gameState.collectAsState()
    val colorPalette by viewModel.colorPalette.collectAsState()

    // Observe user message announcements / hints / success toast notifications
    LaunchedEffect(gameState?.message) {
        gameState?.message?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.handleEvent(GameEvent.DismissMessage)
        }
    }

    PremiumPuzzleBackground {
        GlitterSparkleOverlay()

        Box(
            modifier = modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val state = gameState
            if (state == null) {
                // Initial spinner
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PremiumTealGlow)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 1. Custom Top Bar for Sandbox Level
                    AiTopBar(
                        themeTitle = viewModel.themeTitle,
                        timeLeftSeconds = state.timeLeftSeconds,
                        score = state.score,
                        onPauseClick = { viewModel.handleEvent(GameEvent.TogglePause) }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2. AI Clue banner
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF1E1B4B).copy(alpha = 0.85f)
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.dp,
                            brush = Brush.horizontalGradient(
                                colors = listOf(PremiumTealGlow.copy(alpha = 0.5f), PremiumPinkSparkle.copy(alpha = 0.25f))
                            )
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(PremiumTealGlow.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = null,
                                    tint = PremiumTealGlow,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI THEME DESCRIPTION",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = PremiumTealGlow,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = viewModel.themeDescription,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 3. Main Grid Board
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        PuzzleGrid(
                            grid = state.grid,
                            selectedCells = state.selectedCells,
                            onDragStart = { viewModel.handleEvent(GameEvent.StartDrag(it)) },
                            onDragMove = { viewModel.handleEvent(GameEvent.HoverCell(it)) },
                            onDragEnd = { viewModel.handleEvent(GameEvent.EndDrag) },
                            paletteId = colorPalette
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4. Target words remaining bank (now premium via WordBank!)
                    WordBank(words = state.wordBank)

                    Spacer(modifier = Modifier.height(14.dp))

                    // 5. Controls Bottom Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Exit Button
                        Button(
                            onClick = onNavigateBackToGenerator,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(25.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.08f),
                                contentColor = Color.White
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("EXIT", fontSize = 13.sp, fontWeight = FontWeight.Black)
                        }

                        // Hint Button
                        PremiumHintButton(
                            cost = 50,
                            onClick = { viewModel.handleEvent(GameEvent.UseHint) },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(50.dp),
                            testTag = "ai_game_hint_button"
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 6. Sponsored banner ad with safe spacing and matching frame
                    SponsoredSafeContainer(
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        BannerAdComposable()
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // Paused Overlay
                if (state.isPaused) {
                    AiPausedDialog(
                        onResume = { viewModel.handleEvent(GameEvent.TogglePause) },
                        onExit = onNavigateBackToGenerator
                    )
                }

                // Game Over / Time Up Dialog
                if (state.isGameOver) {
                    AiGameOverDialog(
                        themeTitle = viewModel.themeTitle,
                        onRetry = { viewModel.handleEvent(GameEvent.ResetLevel) },
                        onExit = onNavigateBackToGenerator
                    )
                }

                // Level Completed dialog
                if (state.isLevelComplete) {
                    AiLevelCompletedDialog(
                        themeTitle = viewModel.themeTitle,
                        score = state.score,
                        coins = state.coinsEarned,
                        onBackToLab = onNavigateBackToGenerator,
                        onPlayAgain = { viewModel.handleEvent(GameEvent.ResetLevel) }
                    )
                }
            }
        }
    }
}

@Composable
fun AiTopBar(
    themeTitle: String,
    timeLeftSeconds: Int,
    score: Int,
    onPauseClick: () -> Unit
) {
    val minutes = timeLeftSeconds / 60
    val seconds = timeLeftSeconds % 60
    val timerString = String.format("%02d:%02d", minutes, seconds)

    val timerColor = when {
        timeLeftSeconds <= 30 -> Color(0xFFEF4444)
        timeLeftSeconds <= 60 -> Color(0xFFF59E0B)
        else -> PremiumTealGlow
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)),
        color = Color(0xFF0F0B2C).copy(alpha = 0.95f),
        tonalElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPauseClick,
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        Color.White.copy(alpha = 0.08f),
                        RoundedCornerShape(12.dp)
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Pause,
                    contentDescription = "Pause puzzle",
                    tint = Color.White
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = PremiumTealGlow,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = themeTitle.uppercase(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        maxLines = 1
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = timerColor.copy(alpha = 0.08f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, timerColor.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = timerString,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = timerColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "SCORE",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White.copy(alpha = 0.5f)
                )
                Text(
                    text = score.toString(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun AiPausedDialog(onResume: () -> Unit, onExit: () -> Unit) {
    Dialog(
        onDismissRequest = onResume,
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0B2C)),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, PremiumTealGlow.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier
                    .padding(28.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(PremiumTealGlow.copy(alpha = 0.1f), RoundedCornerShape(50)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PauseCircle,
                        contentDescription = null,
                        tint = PremiumTealGlow,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Puzzle Paused",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Your custom sandbox puzzle timer is currently stopped.",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onResume,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PremiumTealGlow,
                        contentColor = PremiumIndigoBg
                    )
                ) {
                    Text("RESUME", fontWeight = FontWeight.Black)
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onExit,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("EXIT TO LAB", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AiGameOverDialog(themeTitle: String, onRetry: () -> Unit, onExit: () -> Unit) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0B2C)),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFEF4444).copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier
                    .padding(28.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Color(0xFFEF4444).copy(alpha = 0.1f), RoundedCornerShape(50)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.TimerOff,
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Time is Up!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFEF4444)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "You couldn't find all words for \"$themeTitle\" in time.",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PremiumTealGlow,
                        contentColor = PremiumIndigoBg
                    )
                ) {
                    Text("RETRY THEME", fontWeight = FontWeight.Black)
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onExit,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("EXIT TO LAB", color = Color.White.copy(alpha = 0.6f), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AiLevelCompletedDialog(
    themeTitle: String,
    score: Int,
    coins: Int,
    onBackToLab: () -> Unit,
    onPlayAgain: () -> Unit
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0B2C)),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, PremiumTealGlow.copy(alpha = 0.4f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(28.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Celebration sparkle header
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(36.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PremiumTealGlow, PremiumCyanGlow)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = PremiumIndigoBg,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "AI TRAIL COMPLETED!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = PremiumTealGlow,
                    letterSpacing = 0.5.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Theme: ${themeTitle.uppercase()}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Stats Panel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "SCORE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                        Text(
                            text = score.toString(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = PremiumTealGlow
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(30.dp)
                            .background(Color.White.copy(alpha = 0.08f))
                            .align(Alignment.CenterVertically)
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "EARNED",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = null,
                                tint = PremiumGoldHighlight,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "+$coins",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                              )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onBackToLab,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PremiumTealGlow,
                        contentColor = PremiumIndigoBg
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("NEW AI TOPIC", fontSize = 14.sp, fontWeight = FontWeight.Black)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onPlayAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("REPLAY SAME PUZZLE", fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.6f))
                    }
                }
            }
        }
    }
}
