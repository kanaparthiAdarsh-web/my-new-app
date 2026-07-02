package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush

@Immutable
data class WordWanderGradients(
    val primaryGradient: Brush,
    val backgroundGradient: Brush,
    val surfaceGradient: Brush,
    val goldGradient: Brush,
    val activeSelectionGradient: Brush
)

val LocalWordWanderGradients = staticCompositionLocalOf {
    WordWanderGradients(
        primaryGradient = Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent)),
        backgroundGradient = Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent)),
        surfaceGradient = Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent)),
        goldGradient = Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent)),
        activeSelectionGradient = Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = LogoIndigo,
    secondary = LogoTeal,
    tertiary = LogoGold,
    background = LogoMidnightBlue,
    surface = LogoDeepIndigo,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
    surfaceVariant = LogoDeepIndigo.copy(alpha = 0.8f)
)

private val LightColorScheme = lightColorScheme(
    primary = LogoIndigo,
    secondary = LogoTeal,
    tertiary = LogoGold,
    background = WarmSandLight,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = BarkBrown,
    onSurface = BarkBrown,
    surfaceVariant = CloudGrayLight
)

@Composable
fun WordWanderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Allow turning off dynamic system colors so our gorgeous custom adventure colors dominate!
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val gradients = if (darkTheme) {
        WordWanderGradients(
            primaryGradient = Brush.verticalGradient(listOf(LogoIndigo, LogoTeal)),
            backgroundGradient = Brush.verticalGradient(listOf(LogoMidnightBlue, LogoDeepIndigo)),
            surfaceGradient = Brush.verticalGradient(listOf(LogoDeepIndigo, Color(0xFF13113C))),
            goldGradient = Brush.horizontalGradient(listOf(LogoGold, Color(0xFFD97706))),
            activeSelectionGradient = Brush.horizontalGradient(listOf(LogoTeal, Color(0xFF00F2FE)))
        )
    } else {
        WordWanderGradients(
            primaryGradient = Brush.verticalGradient(listOf(LogoIndigo, LogoTeal)),
            backgroundGradient = Brush.verticalGradient(listOf(WarmSandLight, Color(0xFFE2E8F0))),
            surfaceGradient = Brush.verticalGradient(listOf(Color.White, WarmSandLight)),
            goldGradient = Brush.horizontalGradient(listOf(LogoGold, Color(0xFFFBBF24))),
            activeSelectionGradient = Brush.horizontalGradient(listOf(LogoTeal, Color(0xFFE0F2FE)))
        )
    }

    CompositionLocalProvider(
        LocalWordWanderGradients provides gradients
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

// Global accessor for WordWander custom design tokens
object WordWanderTheme {
    val gradients: WordWanderGradients
        @Composable
        get() = LocalWordWanderGradients.current
}

// Redirect alias for existing template references
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    WordWanderTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}
