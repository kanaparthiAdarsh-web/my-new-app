package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ads.AdManager
import com.example.navigation.AppNavGraph
import com.example.ui.theme.WordWanderTheme

class MainActivity : ComponentActivity() {
    override fun getAttributionTag(): String? {
        return "gma-sdk"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. Initialize AdMob Google Mobile Ads SDK with safe Test Ads config
        AdManager.initialize(this)
        
        // 2. Enable modern Edge-to-Edge layouts
        enableEdgeToEdge()

        setContent {
            // Read theme preferences dynamically from DataStore
            val settingsRepo = (applicationContext as WordWanderApp).settingsRepository
            val themeMode by settingsRepo.themeMode.collectAsState(initial = "system")

            val useDarkTheme = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme() // "system" fallback
            }

            WordWanderTheme(darkTheme = useDarkTheme) {
                // Main visual entry layout rendering our full navigation graph
                AppNavGraph(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
