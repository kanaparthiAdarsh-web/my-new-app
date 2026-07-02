package com.example.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import android.widget.Toast
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicBoolean

object AdManager {
    private const val TAG = "AdManager"

    // Official Test Unit IDs
    const val APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val BANNER_AD_UNIT = "ca-app-pub-3940256099942544/9214589741"
    const val INTERSTITIAL_AD_UNIT = "ca-app-pub-3940256099942544/1033173712"
    const val REWARDED_AD_UNIT = "ca-app-pub-3940256099942544/5224354917"
    const val REWARDED_INTERSTITIAL_AD_UNIT = "ca-app-pub-3940256099942544/5354046379"
    const val NATIVE_AD_UNIT = "ca-app-pub-3940256099942544/2247696110"

    private val isMobileAdsInitializeCalled = AtomicBoolean(false)
    private var isInitialized = false

    // Ad Preload references
    private var interstitialAd: InterstitialAd? = null
    private var isInterstitialLoading = false

    private var rewardedAd: RewardedAd? = null
    private var isRewardedLoading = false

    private var rewardedInterstitialAd: RewardedInterstitialAd? = null
    private var isRewardedInterstitialLoading = false

    // Interstitial Cap Rules
    private var lastInterstitialShowTime = 0L
    private const val INTERSTITIAL_COOLDOWN_MS = 120 * 1000L // 120 seconds

    private var isAdShowing = false
    private var lastRewardedAdDismissTime = 0L
    private const val POST_REWARDED_COOLDOWN_MS = 60 * 1000L // 60 seconds

    fun isAdShowing(): Boolean = isAdShowing
    fun lastRewardedAdDismissTime(): Long = lastRewardedAdDismissTime
    fun postRewardedCooldownMs(): Long = POST_REWARDED_COOLDOWN_MS

    fun initialize(context: Context, onInitComplete: () -> Unit = {}) {
        if (isMobileAdsInitializeCalled.getAndSet(true)) {
            onInitComplete()
            return
        }

        Log.d(TAG, "Initializing MobileAds SDK...")
        MobileAds.initialize(context.applicationContext) { status ->
            Log.d(TAG, "MobileAds SDK Initialized: ${status.adapterStatusMap}")
            isInitialized = true
            preloadAds(context.applicationContext)
            onInitComplete()
        }
    }

    private fun preloadAds(context: Context) {
        val appCtx = context.applicationContext
        loadInterstitial(appCtx)
        loadRewarded(appCtx)
        loadRewardedInterstitial(appCtx)
    }

    // --- INTERSTITIAL ADS ---
    fun loadInterstitial(context: Context) {
        if (isInterstitialLoading || interstitialAd != null) return
        isInterstitialLoading = true

        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            context.applicationContext,
            INTERSTITIAL_AD_UNIT,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    Log.d(TAG, "Interstitial loaded successfully.")
                    interstitialAd = ad
                    isInterstitialLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.e(TAG, "Interstitial failed to load: ${error.message}")
                    interstitialAd = null
                    isInterstitialLoading = false
                }
            }
        )
    }

    fun showInterstitial(
        activity: Activity,
        levelCompleted: Int,
        onAdDismissed: () -> Unit
    ) {
        if (isAdShowing) {
            Log.d(TAG, "An ad is already showing. Skipping interstitial.")
            onAdDismissed()
            return
        }

        val currentTime = System.currentTimeMillis()
        if (currentTime - lastRewardedAdDismissTime < POST_REWARDED_COOLDOWN_MS) {
            Log.d(TAG, "Post-rewarded ad cooldown active. Skipping interstitial.")
            onAdDismissed()
            return
        }

        // Frequency Cap Rules:
        // 1. Do not show during the first 2 completed levels.
        if (levelCompleted <= 2) {
            Log.d(TAG, "Cap check: Level <= 2 ($levelCompleted). Skipping interstitial.")
            onAdDismissed()
            return
        }

        // 2. Show only after every 3 completed levels (e.g. Level 3, 6, 9 etc).
        if ((levelCompleted) % 3 != 0) {
            Log.d(TAG, "Cap check: Level $levelCompleted is not a multiple of 3. Skipping.")
            onAdDismissed()
            return
        }

        // 3. Minimum cooldown of 120 seconds between shows
        if (currentTime - lastInterstitialShowTime < INTERSTITIAL_COOLDOWN_MS) {
            Log.d(TAG, "Cap check: Cooldown not met. Skipping interstitial.")
            onAdDismissed()
            return
        }

        val ad = interstitialAd
        if (ad != null && !activity.isFinishing && !activity.isDestroyed) {
            isAdShowing = true
            val activityRef = WeakReference(activity)
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Interstitial dismissed.")
                    interstitialAd = null
                    isAdShowing = false
                    lastInterstitialShowTime = System.currentTimeMillis()
                    val act = activityRef.get()
                    if (act != null && !act.isFinishing && !act.isDestroyed) {
                        preloadAds(act.applicationContext)
                    }
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Log.e(TAG, "Interstitial failed to show: ${error.message}")
                    interstitialAd = null
                    isAdShowing = false
                    val act = activityRef.get()
                    if (act != null && !act.isFinishing && !act.isDestroyed) {
                        preloadAds(act.applicationContext)
                    }
                    onAdDismissed()
                }
            }
            ad.show(activity)
        } else {
            Log.d(TAG, "Interstitial not preloaded or activity finishing. Continuing immediately.")
            if (!activity.isFinishing && !activity.isDestroyed) {
                loadInterstitial(activity.applicationContext)
            }
            onAdDismissed()
        }
    }

    // --- REWARDED ADS ---
    fun loadRewarded(context: Context) {
        if (isRewardedLoading || rewardedAd != null) return
        isRewardedLoading = true

        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(
            context.applicationContext,
            REWARDED_AD_UNIT,
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    Log.d(TAG, "Rewarded ad loaded successfully.")
                    rewardedAd = ad
                    isRewardedLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.e(TAG, "Rewarded ad failed to load: ${error.message}")
                    rewardedAd = null
                    isRewardedLoading = false
                }
            }
        )
    }

    fun showRewarded(
        activity: Activity,
        onRewardGranted: () -> Unit,
        onAdDismissed: () -> Unit
    ) {
        if (isAdShowing) {
            Log.d(TAG, "Another ad is currently showing. Skipping.")
            onAdDismissed()
            return
        }

        val ad = rewardedAd
        if (ad != null && !activity.isFinishing && !activity.isDestroyed) {
            isAdShowing = true
            var rewardEarned = false
            val activityRef = WeakReference(activity)
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Rewarded ad dismissed.")
                    rewardedAd = null
                    isAdShowing = false
                    lastRewardedAdDismissTime = System.currentTimeMillis()
                    val act = activityRef.get()
                    if (act != null && !act.isFinishing && !act.isDestroyed) {
                        loadRewarded(act.applicationContext)
                    }
                    // Trigger callback in deterministic order: grant reward first, then dismiss
                    if (rewardEarned) {
                        onRewardGranted()
                    }
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Log.e(TAG, "Rewarded ad failed to show: ${error.message}")
                    rewardedAd = null
                    isAdShowing = false
                    val act = activityRef.get()
                    if (act != null && !act.isFinishing && !act.isDestroyed) {
                        loadRewarded(act.applicationContext)
                    }
                    onAdDismissed()
                }
            }
            ad.show(activity) { reward ->
                Log.d(TAG, "User earned reward: ${reward.amount} ${reward.type}")
                rewardEarned = true
            }
        } else {
            Log.d(TAG, "Rewarded ad not loaded. Mimicking success in development mode.")
            if (!activity.isFinishing && !activity.isDestroyed) {
                Toast.makeText(activity, "Demo mode: Ad not ready, reward automatically granted!", Toast.LENGTH_SHORT).show()
                loadRewarded(activity.applicationContext)
            }
            onRewardGranted()
            onAdDismissed()
        }
    }

    fun showRewardedForExtraTime(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onAdUnavailable: () -> Unit,
        onAdClosed: () -> Unit
    ) {
        if (isAdShowing) {
            Log.d(TAG, "Another ad is currently showing. Skipping.")
            onAdUnavailable()
            return
        }

        val ad = rewardedAd
        if (ad != null && !activity.isFinishing && !activity.isDestroyed) {
            isAdShowing = true
            var rewardEarned = false
            val activityRef = WeakReference(activity)
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Rewarded ad for extra time dismissed.")
                    rewardedAd = null
                    isAdShowing = false
                    lastRewardedAdDismissTime = System.currentTimeMillis()
                    val act = activityRef.get()
                    if (act != null && !act.isFinishing && !act.isDestroyed) {
                        loadRewarded(act.applicationContext)
                    }
                    // Trigger reward flow in logical order: grant first, then close/dismiss dialog
                    if (rewardEarned) {
                        onRewardEarned()
                    }
                    onAdClosed()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Log.e(TAG, "Rewarded ad for extra time failed to show: ${error.message}")
                    rewardedAd = null
                    isAdShowing = false
                    val act = activityRef.get()
                    if (act != null && !act.isFinishing && !act.isDestroyed) {
                        loadRewarded(act.applicationContext)
                    }
                    onAdClosed()
                }
            }
            ad.show(activity) { reward ->
                Log.d(TAG, "User earned reward for extra time: ${reward.amount} ${reward.type}")
                rewardEarned = true
            }
        } else {
            Log.d(TAG, "Rewarded ad for extra time not loaded. Mimicking success in development mode.")
            if (!activity.isFinishing && !activity.isDestroyed) {
                Toast.makeText(activity, "Demo mode: Ad not ready, extra time automatically granted!", Toast.LENGTH_SHORT).show()
                loadRewarded(activity.applicationContext)
            }
            onRewardEarned()
            onAdClosed()
        }
    }

    // --- REWARDED INTERSTITIAL ---
    fun loadRewardedInterstitial(context: Context) {
        if (isRewardedInterstitialLoading || rewardedInterstitialAd != null) return
        isRewardedInterstitialLoading = true

        val adRequest = AdRequest.Builder().build()
        RewardedInterstitialAd.load(
            context.applicationContext,
            REWARDED_INTERSTITIAL_AD_UNIT,
            adRequest,
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) {
                    Log.d(TAG, "Rewarded Interstitial loaded successfully.")
                    rewardedInterstitialAd = ad
                    isRewardedInterstitialLoading = false
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.e(TAG, "Rewarded Interstitial failed to load: ${error.message}")
                    rewardedInterstitialAd = null
                    isRewardedInterstitialLoading = false
                }
            }
        )
    }

    fun showRewardedInterstitial(
        activity: Activity,
        onRewardGranted: () -> Unit,
        onAdDismissed: () -> Unit
    ) {
        if (isAdShowing) {
            Log.d(TAG, "Another ad is currently showing. Skipping.")
            onAdDismissed()
            return
        }

        val ad = rewardedInterstitialAd
        if (ad != null && !activity.isFinishing && !activity.isDestroyed) {
            isAdShowing = true
            var rewardEarned = false
            val activityRef = WeakReference(activity)
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Rewarded Interstitial dismissed.")
                    rewardedInterstitialAd = null
                    isAdShowing = false
                    lastRewardedAdDismissTime = System.currentTimeMillis()
                    val act = activityRef.get()
                    if (act != null && !act.isFinishing && !act.isDestroyed) {
                        loadRewardedInterstitial(act.applicationContext)
                    }
                    if (rewardEarned) {
                        onRewardGranted()
                    }
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Log.e(TAG, "Rewarded Interstitial failed to show: ${error.message}")
                    rewardedInterstitialAd = null
                    isAdShowing = false
                    val act = activityRef.get()
                    if (act != null && !act.isFinishing && !act.isDestroyed) {
                        loadRewardedInterstitial(act.applicationContext)
                    }
                    onAdDismissed()
                }
            }
            ad.show(activity) { reward ->
                Log.d(TAG, "User earned rewarded interstitial reward: ${reward.amount} ${reward.type}")
                rewardEarned = true
            }
        } else {
            Log.d(TAG, "Rewarded Interstitial not loaded. Granting fallback reward.")
            if (!activity.isFinishing && !activity.isDestroyed) {
                Toast.makeText(activity, "Demo mode: Bonus Chest granted!", Toast.LENGTH_SHORT).show()
                loadRewardedInterstitial(activity.applicationContext)
            }
            onRewardGranted()
            onAdDismissed()
        }
    }
}

fun Context.findActivity(): Activity? {
    var currentContext = this
    while (currentContext is ContextWrapper) {
        if (currentContext is Activity) {
            return currentContext
        }
        currentContext = currentContext.baseContext
    }
    return null
}

