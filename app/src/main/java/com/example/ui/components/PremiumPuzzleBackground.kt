package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * PremiumPuzzleBackground - A high-fidelity, logo-aligned custom background.
 * Uses an elegant indigo-to-teal gradient, winding gold dotted puzzle path,
 * glowing radial light effects, animated starry sparkles, and 3D-style
 * floating letter tiles that slowly drift and rotate.
 */
@Composable
fun PremiumPuzzleBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "premium_background")

    // Slow drifting wave factor (0 to 2PI)
    val waveAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_drift"
    )

    // Sparkle pulse animations
    val sparklePulse1 by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkle_pulse_1"
    )

    val sparklePulse2 by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sparkle_pulse_2"
    )

    // Letter tile floating drift animations
    val tileDriftX by infiniteTransition.animateFloat(
        initialValue = -15f,
        targetValue = 15f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = EaseInOutQuad),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tile_drift_x"
    )

    val tileDriftY by infiniteTransition.animateFloat(
        initialValue = -25f,
        targetValue = 25f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tile_drift_y"
    )

    val tileRotation by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tile_rotation"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        LogoMidnightBlue,
                        LogoDeepIndigo,
                        Color(0xFF070417) // Dark obsidian bottom
                    )
                )
            )
    ) {
        val width = maxWidth
        val height = maxHeight

        // 1. Glowing Teal Aurora effect at top left and Indigo/Violet glow at bottom right
        val tealDriftX = 150f * sin(waveAnim)
        val tealDriftY = 200f * cos(waveAnim)
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Teal aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LogoTeal.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(0f, 150f) + Offset(tealDriftX, tealDriftY),
                    radius = size.width * 0.95f
                ),
                radius = size.width * 0.95f,
                center = Offset(0f, 150f) + Offset(tealDriftX, tealDriftY)
            )

            // Indigo aurora
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LogoIndigo.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(size.width, size.height * 0.7f) - Offset(tealDriftX, tealDriftY),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width, size.height * 0.7f) - Offset(tealDriftX, tealDriftY)
            )
        }

        // 2. Winding dotted golden-teal puzzle trail path in the background
        Canvas(modifier = Modifier.fillMaxSize().alpha(0.28f)) {
            val path = Path().apply {
                moveTo(-100f, size.height * 0.25f)
                cubicTo(
                    size.width * 0.45f, size.height * 0.12f,
                    size.width * 0.15f, size.height * 0.55f,
                    size.width * 0.75f, size.height * 0.48f
                )
                cubicTo(
                    size.width * 1.15f, size.height * 0.42f,
                    size.width * 0.55f, size.height * 0.92f,
                    size.width * 0.05f, size.height * 0.82f
                )
            }
            drawPath(
                path = path,
                color = LogoGold.copy(alpha = 0.65f),
                style = Stroke(
                    width = 4.5f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 16f), 0f)
                )
            )

            // Radiant game checkpoints along the trail
            drawCircle(color = LogoTeal, radius = 7f, center = Offset(size.width * 0.32f, size.height * 0.34f))
            drawCircle(color = LogoGold, radius = 9f, center = Offset(size.width * 0.74f, size.height * 0.49f))
            drawCircle(color = LogoViolet, radius = 7f, center = Offset(size.width * 0.42f, size.height * 0.85f))
        }

        // 3. Premium Floating Letter Tiles (Scholarly, elegant 3D aesthetic)
        // We render actual high-fidelity, semi-transparent premium tile motifs
        val letters = listOf(
            FloatingTileData("W", 0.12f, 0.10f, 48.dp, 12f, 0.9f),
            FloatingTileData("O", 0.82f, 0.22f, 40.dp, -15f, 0.7f),
            FloatingTileData("R", 0.25f, 0.48f, 52.dp, 8f, 1.1f),
            HorizontalDividerTile(0.72f, 0.58f, 32.dp, -8f, 0.6f), // Decorative tile
            FloatingTileData("D", 0.10f, 0.72f, 44.dp, -10f, 0.8f),
            FloatingTileData("S", 0.78f, 0.82f, 56.dp, 14f, 1.2f)
        )

        letters.forEach { tile ->
            val tileX = width * tile.xPercent + (tileDriftX.dp * tile.speed)
            val tileY = height * tile.yPercent + (tileDriftY.dp * tile.speed)
            val rotation = tile.baseRotation + (tileRotation * tile.speed)

            Box(
                modifier = Modifier
                    .offset(x = tileX, y = tileY)
                    .rotate(rotation)
                    .alpha(0.12f) // Exquisitely subtle
                    .shadow(elevation = 6.dp, shape = RoundedCornerShape(12.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.02f))
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .size(tile.size),
                contentAlignment = Alignment.Center
            ) {
                if (tile is FloatingTileData) {
                    Text(
                        text = tile.letter,
                        fontSize = (tile.size.value * 0.55f).sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = LogoGold,
                        style = MaterialTheme.typography.titleLarge
                    )
                } else {
                    // Accent tile - decorative center circle
                    Canvas(modifier = Modifier.size(tile.size * 0.4f)) {
                        drawCircle(color = LogoTeal, radius = size.minDimension / 2)
                    }
                }
            }
        }

        // 4. Sparkling Magical Particles (Dynamic twinkling stars)
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Sparkle Star 1 (Top-Right Golden)
            drawSparkleStar(
                center = Offset(size.width * 0.82f, size.height * 0.14f),
                size = 22f * sparklePulse1,
                color = LogoGold
            )
            // Sparkle Star 2 (Left-Mid Teal Glow)
            drawSparkleStar(
                center = Offset(size.width * 0.15f, size.height * 0.45f),
                size = 18f * sparklePulse2,
                color = LogoTeal
            )
            // Sparkle Star 3 (Bottom-Right Blue Glow)
            drawSparkleStar(
                center = Offset(size.width * 0.70f, size.height * 0.78f),
                size = 20f * sparklePulse1,
                color = LogoIndigo
            )
            // Sparkle Star 4 (Top-Left White Star)
            drawSparkleStar(
                center = Offset(size.width * 0.22f, size.height * 0.18f),
                size = 16f * sparklePulse2,
                color = Color.White
            )
        }

        // 5. Foreground Content Slot
        Box(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}

// Sparkle painter drawing extension
private fun DrawScope.drawSparkleStar(center: Offset, size: Float, color: Color) {
    if (size <= 0f) return
    val path = Path().apply {
        moveTo(center.x, center.y - size)
        quadraticTo(center.x, center.y, center.x + size, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + size)
        quadraticTo(center.x, center.y, center.x - size, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - size)
        close()
    }
    drawPath(path = path, color = color)
}

// Open / sealed types for beautiful background motif data structures
private open class BackgroundTile(
    val xPercent: Float,
    val yPercent: Float,
    val size: Dp,
    val baseRotation: Float,
    val speed: Float
)

private class FloatingTileData(
    val letter: String,
    xPercent: Float,
    yPercent: Float,
    size: Dp,
    baseRotation: Float,
    speed: Float
) : BackgroundTile(xPercent, yPercent, size, baseRotation, speed)

private class HorizontalDividerTile(
    xPercent: Float,
    yPercent: Float,
    size: Dp,
    baseRotation: Float,
    speed: Float
) : BackgroundTile(xPercent, yPercent, size, baseRotation, speed)
