package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun AnimatedGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val isDark = isSystemInDarkTheme()

    // Setup shifting colors depending on light vs dark state
    val color1 = if (isDark) Color(0xFF0F172A) else Color(0xFFF3F6F1) // Slate Dark vs Sleek light grayish-green
    val color2 = if (isDark) Color(0xFF1E1B4B) else Color(0xFFE2EFE0) // Very deep Indigo vs Soft green-gray
    val color3 = if (isDark) Color(0xFF022C22) else Color(0xFFECF3EE) // Very deep Forest vs Clean soft light-green-gray

    // Animate state values slightly to create a slow-moving, alive background effect
    val infiniteTransition = rememberInfiniteTransition(label = "gradient")
    val animFactor by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )

    // Calculate shifting focal coordinates dynamically using sine wave offsets
    val dx = (Math.sin(animFactor.toDouble()).toFloat() + 1f) / 2f
    val dy = (Math.cos(animFactor.toDouble()).toFloat() + 1f) / 2f

    val brush = remember(dx, dy, isDark) {
        Brush.linearGradient(
            colors = listOf(color1, color2, color3),
            start = androidx.compose.ui.geometry.Offset(0f, 0f),
            end = androidx.compose.ui.geometry.Offset(1000f * (0.5f + dx * 0.5f), 1500f * (0.5f + dy * 0.5f))
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush)
    ) {
        content()
    }
}
