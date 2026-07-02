package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.GridCell
import com.example.domain.model.GridPosition
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.getWordHighlightColor
import com.example.ui.theme.GridColorPalette
import com.example.ui.theme.getContrastColor

@Composable
fun PuzzleGrid(
    grid: List<List<GridCell>>,
    selectedCells: List<GridCell>,
    onDragStart: (GridCell) -> Unit,
    onDragMove: (GridCell) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier,
    paletteId: String = "cosmic",
    isDarkTheme: Boolean = androidx.compose.foundation.isSystemInDarkTheme()
) {
    val palette = remember(paletteId) { GridColorPalette.fromId(paletteId) }
    val gridSize = grid.size
    if (gridSize == 0) return

    // Track the pixel size of the grid layout container dynamically
    var gridWidthPx by remember { mutableStateOf(0f) }
    var gridHeightPx by remember { mutableStateOf(0f) }

    val cellWidthPx = remember(gridWidthPx, gridSize) { gridWidthPx / gridSize }
    val cellHeightPx = remember(gridHeightPx, gridSize) { gridHeightPx / gridSize }

    // Maps a raw pointer offset (relative to grid origin) to a GridCell
    fun getCellAtOffset(x: Float, y: Float): GridCell? {
        if (cellWidthPx <= 0 || cellHeightPx <= 0) return null
        val col = (x / cellWidthPx).toInt().coerceIn(0, gridSize - 1)
        val row = (y / cellHeightPx).toInt().coerceIn(0, gridSize - 1)
        return grid.getOrNull(row)?.getOrNull(col)
    }

    Box(
        modifier = modifier
            .testTag("puzzle_grid")
            .fillMaxWidth()
            .aspectRatio(1f) // Keep the grid perfectly square
            .clip(RoundedCornerShape(24.dp))
            .background(palette.gridBg.copy(alpha = 0.95f))
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.selectionBg.copy(alpha = 0.35f),
                        (palette.highlights.firstOrNull() ?: palette.selectionBg).copy(alpha = 0.15f)
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(10.dp)
            .onGloballyPositioned { coordinates ->
                gridWidthPx = coordinates.size.width.toFloat()
                gridHeightPx = coordinates.size.height.toFloat()
            }
            .pointerInput(gridSize, cellWidthPx, cellHeightPx) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val cell = getCellAtOffset(offset.x, offset.y)
                        if (cell != null) {
                            onDragStart(cell)
                        }
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val cell = getCellAtOffset(change.position.x, change.position.y)
                        if (cell != null) {
                            onDragMove(cell)
                        }
                    },
                    onDragEnd = {
                        onDragEnd()
                    },
                    onDragCancel = {
                        onDragEnd()
                    }
                )
            }
    ) {
        // Render cells in row/col layout
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            for (row in 0 until gridSize) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    for (col in 0 until gridSize) {
                        val cell = grid[row][col]

                        // Determine cell visual highlight style
                        val isCurrentlySelected = selectedCells.any { 
                            it.position.row == row && it.position.col == col 
                        }

                        val targetBgColor = when {
                            isCurrentlySelected -> palette.selectionBg
                            cell.isSelected -> palette.highlights.getOrNull(1) ?: palette.selectionBg
                            cell.isFound -> {
                                val highlightIdx = (cell.highlightColor - 1).coerceIn(0, palette.highlights.size - 1)
                                palette.highlights.getOrNull(highlightIdx) ?: palette.selectionBg
                            }
                            else -> palette.tileUnselectedBg
                        }

                        val targetBorderColor = when {
                            isCurrentlySelected -> Color.White
                            cell.isSelected -> Color.White.copy(alpha = 0.8f)
                            cell.isFound -> Color.White.copy(alpha = 0.4f)
                            else -> palette.gridBg.copy(alpha = 0.3f)
                        }

                        val targetTextColor = when {
                            isCurrentlySelected -> palette.selectionText
                            cell.isSelected -> getContrastColor(palette.highlights.getOrNull(1) ?: palette.selectionBg)
                            cell.isFound -> getContrastColor(targetBgColor)
                            else -> palette.tileUnselectedText
                        }

                        val animatedBgColor by animateColorAsState(
                            targetValue = targetBgColor,
                            animationSpec = tween(durationMillis = 350, easing = LinearOutSlowInEasing),
                            label = "cell_bg_color"
                        )

                        val animatedBorderColor by animateColorAsState(
                            targetValue = targetBorderColor,
                            animationSpec = tween(durationMillis = 350),
                            label = "cell_border_color"
                        )

                        val animatedTextColor by animateColorAsState(
                            targetValue = targetTextColor,
                            animationSpec = tween(durationMillis = 350),
                            label = "cell_text_color"
                        )

                        val scaleFactor by animateFloatAsState(
                            targetValue = when {
                                cell.isFound -> 1.05f
                                isCurrentlySelected -> 1.03f
                                cell.isSelected -> 1.03f
                                else -> 1.0f
                            },
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "cell_scale"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(3.dp)
                                .scale(scaleFactor)
                                .clip(RoundedCornerShape(8.dp))
                                .background(animatedBgColor)
                                .border(
                                    width = if (isCurrentlySelected || cell.isSelected) 2.dp else 1.dp,
                                    color = animatedBorderColor,
                                    shape = RoundedCornerShape(8.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cell.char.uppercaseChar().toString(),
                                fontSize = when (gridSize) {
                                    8 -> 22.sp
                                    9 -> 20.sp
                                    10 -> 18.sp
                                    11 -> 16.sp
                                    else -> 14.sp
                                },
                                fontWeight = FontWeight.Black,
                                color = animatedTextColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
