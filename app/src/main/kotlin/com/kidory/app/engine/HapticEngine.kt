package com.kidory.app.engine

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Precision tactile feedback engine (API 24+ safe).
 * Automatically suppresses vibrations when Bedtime Mode is enabled.
 */
class HapticEngine(context: Context) {
    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    @Volatile var enabled: Boolean = true
    @Volatile var bedtimeSilent: Boolean = false

    fun subtleTick() {
        if (!canVibrate()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(12L, 80))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(12L)
        }
    }

    fun choiceClick() {
        if (!canVibrate()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(22L, 140))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(22L)
        }
    }

    fun chapterTurn() = waveform(longArrayOf(0, 14, 48, 10), intArrayOf(0, 90, 0, 55))

    fun secretUnlock() = waveform(longArrayOf(0, 18, 45, 22, 40, 38), intArrayOf(0, 110, 0, 160, 0, 210))

    fun endingChord() = waveform(longArrayOf(0, 24, 60, 44), intArrayOf(0, 130, 0, 190))

    private fun waveform(timings: LongArray, amps: IntArray) {
        if (!canVibrate()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(timings, -1)
        }
    }

    private fun canVibrate(): Boolean = enabled && !bedtimeSilent && vibrator?.hasVibrator() == true
}
