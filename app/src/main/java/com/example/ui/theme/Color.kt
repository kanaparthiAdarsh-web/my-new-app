package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Brand Core Colors - Strictly extracted from App Logo Palette
val LogoIndigo = Color(0xFF2563EB)        // Logo primary indigo/blue
val LogoTeal = Color(0xFF06B6D4)          // Logo vibrant cyan/teal
val LogoGold = Color(0xFFFBBF24)          // Golden accent yellow
val LogoDeepIndigo = Color(0xFF1E1B4B)    // Deep indigo/violet night background
val LogoMidnightBlue = Color(0xFF0F0B2C)  // Darkest premium midnight indigo
val LogoViolet = Color(0xFF6D28D9)        // Logo deep violet/purple accent

// Base backgrounds & surfaces
val WarmSandLight = Color(0xFFF1F5F9)     // Soft light slate/gray
val ForestSlateDark = Color(0xFF0F0B2C)    // Darkest premium midnight
val CharcoalDark = Color(0xFF1E1B4B)       // Dark card background (Deep Indigo)
val BarkBrown = Color(0xFF0F172A)         // Slate-900 for dark text
val CloudGrayLight = Color(0xFFCBD5E1)     // Slate-300 for borders

// Playful Word-Search permanent highlight colors (Pastels for readability)
val HighlightTeal = Color(0xFFCCFBF1)      // Pastel Teal
val HighlightGold = Color(0xFFFEF08A)      // Pastel Gold
val HighlightSky = Color(0xFFE0F2FE)       // Pastel Sky blue
val HighlightIndigo = Color(0xFFE0E7FF)    // Pastel Indigo
val HighlightLavender = Color(0xFFF3E8FF)  // Pastel Lavender

// Keep original variables pointing to logo versions to prevent compile failures elsewhere
val EmeraldPrimary = LogoTeal
val TrailGreenDark = LogoIndigo
val GoldenSecondary = LogoGold
val GoldenDark = Color(0xFFD97706)

// Get a highlight color by ID aligned with logo palette
fun getWordHighlightColor(colorId: Int, isDark: Boolean): Color {
    return if (isDark) {
        when (colorId) {
            1 -> Color(0xFF0F766E) // Dark Teal
            2 -> Color(0xFF78350F) // Dark Gold
            3 -> Color(0xFF1E40AF) // Dark Blue/Indigo
            4 -> Color(0xFF6D28D9) // Dark Violet
            5 -> Color(0xFF0369A1) // Dark Sky Cyan
            else -> Color(0xFF1E1B4B)
        }
    } else {
        when (colorId) {
            1 -> HighlightTeal
            2 -> HighlightGold
            3 -> HighlightIndigo
            4 -> HighlightLavender
            5 -> HighlightSky
            else -> Color(0xFFE2E8F0)
        }
    }
}

// Calculate luminance to decide high-contrast text color (M3/WCAG compliant)
fun getContrastColor(backgroundColor: Color): Color {
    val r = backgroundColor.red
    val g = backgroundColor.green
    val b = backgroundColor.blue
    // Relative luminance formula
    val luminance = 0.2126f * r + 0.7152f * g + 0.0722f * b
    return if (luminance > 0.45f) Color(0xFF0F0B2C) else Color.White
}

enum class GridColorPalette(
    val id: String,
    val displayName: String,
    val gridBg: Color,
    val tileUnselectedBg: Color,
    val tileUnselectedText: Color,
    val selectionBg: Color,
    val selectionText: Color,
    val highlights: List<Color>
) {
    COSMIC(
        id = "cosmic",
        displayName = "Cosmic Aurora",
        gridBg = Color(0xFF131131),
        tileUnselectedBg = Color(0xFFFFFDF2),
        tileUnselectedText = Color(0xFF0F0B2C),
        selectionBg = Color(0xFF06B6D4),
        selectionText = Color(0xFF0F0B2C),
        highlights = listOf(
            Color(0xFF10B981), // Emerald
            Color(0xFFFBBF24), // Gold/Amber
            Color(0xFF38BDF8), // Cyan/Sky
            Color(0xFF8B5CF6), // Violet/Lavender
            Color(0xFFEC4899)  // Pink/Peach
        )
    ),
    FOREST(
        id = "forest",
        displayName = "Emerald Forest",
        gridBg = Color(0xFF0E2E16),
        tileUnselectedBg = Color(0xFFF0FDF4),
        tileUnselectedText = Color(0xFF14532D),
        selectionBg = Color(0xFF4ADE80),
        selectionText = Color(0xFF14532D),
        highlights = listOf(
            Color(0xFF15803D), // Forest Green
            Color(0xFF84CC16), // Lime Accent
            Color(0xFF047857), // Emerald Dark
            Color(0xFF0D9488), // Teal Dark
            Color(0xFFCA8A04)  // Ochre Yellow
        )
    ),
    SUNSET(
        id = "sunset",
        displayName = "Sunset Glow",
        gridBg = Color(0xFF3B0B1D),
        tileUnselectedBg = Color(0xFFFFF5F5),
        tileUnselectedText = Color(0xFF5C0E1B),
        selectionBg = Color(0xFFFB923C),
        selectionText = Color(0xFF5C0E1B),
        highlights = listOf(
            Color(0xFFDC2626), // Deep Red
            Color(0xFFEA580C), // Orange Sunset
            Color(0xFFD946EF), // Pink Orchid
            Color(0xFFE11D48), // Rose Red
            Color(0xFF9333EA)  // Purple Dusk
        )
    ),
    OCEAN(
        id = "ocean",
        displayName = "Ocean Breeze",
        gridBg = Color(0xFF0F1E36),
        tileUnselectedBg = Color(0xFFF0F9FF),
        tileUnselectedText = Color(0xFF0F172A),
        selectionBg = Color(0xFF38BDF8),
        selectionText = Color(0xFF0C4A6E),
        highlights = listOf(
            Color(0xFF0284C7), // Deep Ocean Blue
            Color(0xFF06B6D4), // Teal Splash
            Color(0xFF2563EB), // Electric Royal Blue
            Color(0xFF0D9488), // Sea Green
            Color(0xFF4F46E5)  // Royal Indigo
        )
    );

    companion object {
        fun fromId(id: String): GridColorPalette {
            return values().find { it.id == id } ?: COSMIC
        }
    }
}
