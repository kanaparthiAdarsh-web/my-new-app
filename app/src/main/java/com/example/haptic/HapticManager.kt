package com.example.haptic

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log

class HapticManager(context: Context) {
    private val TAG = "HapticManager"
    private val appContext = context.applicationContext
    
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun triggerTick(enabled: Boolean = true) {
        if (!enabled) return
        vibratePredefined(VibrationEffect.EFFECT_TICK, 10L)
    }

    fun triggerHeavyClick(enabled: Boolean = true) {
        if (!enabled) return
        vibratePredefined(VibrationEffect.EFFECT_HEAVY_CLICK, 80L)
    }

    fun triggerSuccessWaveform(enabled: Boolean = true) {
        if (!enabled) return
        vibratePattern(longArrayOf(0, 40, 80, 40, 80, 150))
    }

    fun triggerErrorWaveform(enabled: Boolean = true) {
        if (!enabled) return
        vibratePattern(longArrayOf(0, 15, 30, 15))
    }

    fun triggerGameOverWaveform(enabled: Boolean = true) {
        if (!enabled) return
        vibratePattern(longArrayOf(0, 150, 100, 150))
    }

    private fun vibratePredefined(effectId: Int, fallbackDuration: Long) {
        if (vibrator == null) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(effectId))
            } else {
                vibrateOneShot(fallbackDuration)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Predefined vibration failed, using fallback", e)
            vibrateOneShot(fallbackDuration)
        }
    }

    private fun vibrateOneShot(milliseconds: Long) {
        if (vibrator == null) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(milliseconds)
            }
        } catch (e: Exception) {
            Log.e(TAG, "OneShot vibration failed", e)
        }
    }

    private fun vibratePattern(pattern: LongArray) {
        if (vibrator == null) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(pattern, -1)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Pattern vibration failed", e)
        }
    }
}
