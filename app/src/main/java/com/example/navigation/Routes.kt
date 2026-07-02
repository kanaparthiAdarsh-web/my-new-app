package com.example.navigation

object Routes {
    const val SPLASH = "splash"
    const val MAIN_MENU = "main_menu"
    const val LEVEL_MAP = "level_map"
    const val CATEGORIES = "categories"
    const val SETTINGS = "settings"
    
    // AI Generator & Custom AI Puzzle sandbox routes
    const val AI_GENERATOR = "ai_generator"
    const val AI_GAME = "ai_game"
    const val STATS = "stats"
    
    // Game screen takes levelNumber as dynamic argument
    const val GAME = "game/{levelNumber}"
    fun buildGameRoute(levelNumber: Int): String = "game/$levelNumber"
}
