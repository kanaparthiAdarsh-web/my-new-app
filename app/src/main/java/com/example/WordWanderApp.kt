package com.example

import android.app.Application
import android.util.Log
import com.example.ads.AdManager
import com.example.ads.AppOpenAdManager
import com.example.data.datastore.SettingsDataStore
import com.example.data.local.AppDatabase
import com.example.data.repository.ProgressRepository
import com.example.data.repository.SettingsRepository

class WordWanderApp : Application() {

    override fun getAttributionTag(): String? {
        return "gma-sdk"
    }

    private val database by lazy { AppDatabase.getDatabase(this) }
    private val settingsDataStore by lazy { SettingsDataStore(this) }

    val progressRepository by lazy { ProgressRepository(database.progressDao()) }
    val settingsRepository by lazy { SettingsRepository(settingsDataStore) }

    lateinit var appOpenAdManager: AppOpenAdManager
        private set

    override fun onCreate() {
        super.onCreate()
        Log.d("WordWanderApp", "App onCreate - Initializing core services")

        // Initialize Ads SDK
        AdManager.initialize(this) {
            Log.d("WordWanderApp", "Google AdMob SDK loaded.")
        }

        // Setup App Open Ad Manager
        appOpenAdManager = AppOpenAdManager(this)
        appOpenAdManager.loadAd()
    }
}
