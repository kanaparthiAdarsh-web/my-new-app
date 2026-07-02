package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import java.util.Date

class AppOpenAdManager(private val context: Context) {
    companion object {
        private const val TAG = "AppOpenAdManager"
        private const val AD_UNIT_ID = "ca-app-pub-3940256099942544/9257395921"
        private const val COOLDOWN_HOURS = 4
        private const val COOLDOWN_MS = COOLDOWN_HOURS * 60 * 60 * 1000L
    }

    private var appOpenAd: AppOpenAd? = null
    private var isLoadingAd = false
    private var loadTime: Long = 0
    private var lastShowTime: Long = 0

    // Set this flag to true when the user is actively playing to prevent disruptive overlays
    var isUserInActiveGameplay: Boolean = false

    fun loadAd() {
        if (isLoadingAd || isAdAvailable()) return
        isLoadingAd = true

        val request = AdRequest.Builder().build()
        AppOpenAd.load(
            context,
            AD_UNIT_ID,
            request,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    Log.d(TAG, "App Open Ad loaded successfully.")
                    appOpenAd = ad
                    isLoadingAd = false
                    loadTime = Date().time
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.e(TAG, "App Open Ad failed to load: ${error.message}")
                    isLoadingAd = false
                }
            }
        )
    }

    private fun isAdAvailable(): Boolean {
        return appOpenAd != null && wasLoadTimeLessThanNHoursAgo(4)
    }

    private fun wasLoadTimeLessThanNHoursAgo(numHours: Long): Boolean {
        val dateDifference = Date().time - loadTime
        val numMilliSecondsPerHour = 3600000L
        return dateDifference < numHours * numMilliSecondsPerHour
    }

    fun showAdIfAvailable(activity: Activity, onAdDismissed: () -> Unit = {}) {
        if (isUserInActiveGameplay) {
            Log.d(TAG, "User in active gameplay. Skipping App Open Ad.")
            onAdDismissed()
            return
        }

        if (AdManager.isAdShowing()) {
            Log.d(TAG, "Another ad is currently showing. Skipping App Open Ad.")
            onAdDismissed()
            return
        }

        val currentTime = System.currentTimeMillis()
        if (currentTime - AdManager.lastRewardedAdDismissTime() < AdManager.postRewardedCooldownMs()) {
            Log.d(TAG, "Post-rewarded ad cooldown active. Skipping App Open Ad.")
            onAdDismissed()
            return
        }

        if (currentTime - lastShowTime < COOLDOWN_MS) {
            Log.d(TAG, "App Open Ad cooldown active. Skipping.")
            onAdDismissed()
            return
        }

        if (!isAdAvailable()) {
            Log.d(TAG, "App Open Ad not available. Loading one.")
            loadAd()
            onAdDismissed()
            return
        }

        val ad = appOpenAd
        if (ad != null) {
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "App Open Ad dismissed.")
                    appOpenAd = null
                    lastShowTime = System.currentTimeMillis()
                    loadAd()
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Log.e(TAG, "App Open Ad failed to show: ${error.message}")
                    appOpenAd = null
                    loadAd()
                    onAdDismissed()
                }
            }
            ad.show(activity)
        } else {
            onAdDismissed()
        }
    }
}
