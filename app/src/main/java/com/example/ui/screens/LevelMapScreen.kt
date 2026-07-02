package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AnimatedGradientBackground
import com.example.ui.components.LevelNode
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldenSecondary
import com.example.viewmodel.LevelMapState
import com.example.domain.model.WordCategory
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelMapScreen(
    state: LevelMapState,
    onLevelSelected: (Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val density = LocalDensity.current

    // Generate infinite map nodes dynamically. We show up to currentMaxLevel + 12 levels!
    // This allows endless map scrolling as the player completes more levels.
    val maxRenderedLevel = state.currentLevel + 12
    val levelsList = remember(state.currentLevel) {
        (1..maxRenderedLevel).toList()
    }

    // Automatically scroll to the current playable node on cold launch
    LaunchedEffect(state.currentLevel) {
        val targetIndex = (state.currentLevel - 3).coerceAtLeast(0)
        listState.scrollToItem(targetIndex)
    }

    AnimatedGradientBackground {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                    tonalElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .statusBarsPadding()
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onBackClick,
                                modifier = Modifier.testTag("map_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Go back"
                                )
                            }
                            Text(
                                text = "Wander Trail",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Top Stats indicators (Stars and Coins)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GoldenSecondary.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Stars",
                                    tint = GoldenSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = state.totalStars.toString(),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmeraldPrimary.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MonetizationOn,
                                    contentDescription = "Coins",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = state.totalCoins.toString(),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp),
                    reverseLayout = true // Winding path scrolls bottom-up (ascending trails!)
                ) {
                    items(levelsList.size) { index ->
                        val level = levelsList[index]
                        val isCompleted = state.completedLevels.containsKey(level)
                        val isActive = level == state.currentLevel
                        val isLocked = level > state.currentLevel
                        val stars = state.completedLevels[level]?.stars ?: 0

                        // Mathematical Sine-Wave offset mapping to draw a beautiful winding trail
                        val xOffsetDp = remember(level) { (sin(level * 1.3) * 90).toFloat() }

                        // Read density to map dp coordinates to canvas pixels
                        val xOffsetPx = with(density) { xOffsetDp.dp.toPx() }
                        val rowHeightPx = with(density) { 150.dp.toPx() }

                        // Read previous and next level node horizontal positions to render continuous connectives
                        val prevXOffsetPx = with(density) { (sin((level - 1) * 1.3) * 90).toFloat().dp.toPx() }
                        val nextXOffsetPx = with(density) { (sin((level + 1) * 1.3) * 90).toFloat().dp.toPx() }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Canvas to render the continuous connecting trail line segments
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val width = size.width
                                val centerX = width / 2f

                                val currentCenter = Offset(centerX + xOffsetPx, rowHeightPx / 2f)
                                val topAnchor = Offset(centerX + prevXOffsetPx, 0f)
                                val bottomAnchor = Offset(centerX + nextXOffsetPx, rowHeightPx)

                                // Select path color/style depending on completion states
                                val pathColor = if (level < state.currentLevel) EmeraldPrimary else Color.Gray.copy(alpha = 0.5f)
                                val pathStroke = if (isLocked) 5f else 10f
                                val isDotted = isLocked

                                val effect = if (isDotted) {
                                    PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                                } else null

                                // Draw line segment connecting previous node (top entry point) to current node
                                if (level > 1) {
                                    drawLine(
                                        color = pathColor,
                                        start = topAnchor,
                                        end = currentCenter,
                                        strokeWidth = pathStroke,
                                        pathEffect = effect
                                    )
                                }

                                // Draw line segment connecting current node to next node (bottom exit point)
                                drawLine(
                                    color = if (level < state.currentLevel) EmeraldPrimary else Color.Gray.copy(alpha = 0.5f),
                                    start = currentCenter,
                                    end = bottomAnchor,
                                    strokeWidth = if (level + 1 > state.currentLevel) 5f else 10f,
                                    pathEffect = if (level + 1 > state.currentLevel) {
                                        PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                                    } else null
                                )
                            }

                            // Circular node Composable with dynamic category icon
                            val nodeCategory = remember(level) {
                                WordCategory.entries[(level - 1) % WordCategory.entries.size]
                            }
                            LevelNode(
                                levelNumber = level,
                                isCompleted = isCompleted,
                                isActive = isActive,
                                isLocked = isLocked,
                                stars = stars,
                                onClick = { onLevelSelected(level) },
                                modifier = Modifier.offset(x = xOffsetDp.dp),
                                categoryIcon = nodeCategory.icon
                            )
                        }
                    }
                }
            }
        }
    }
}
