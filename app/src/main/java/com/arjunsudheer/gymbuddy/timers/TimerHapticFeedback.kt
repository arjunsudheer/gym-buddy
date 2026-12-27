package com.arjunsudheer.gymbuddy.timers

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Triggers tactile feedback when a countdown timer finishes.
 */
interface TimerHapticFeedback {
    /** Emits a single vibration when the rest timer ends. */
    fun onRestTimerFinished()

    /** Emits three distinct vibrations when the workout timer ends. */
    fun onWorkoutTimerFinished()
}

/**
 * Android [Vibrator]-backed implementation of [TimerHapticFeedback] using maximum supported
 * amplitude and alarm usage attributes so vibrations are felt in a pocket.
 */
class AndroidTimerHapticFeedback(context: Context) : TimerHapticFeedback {

    private val appContext = context.applicationContext

    override fun onRestTimerFinished() {
        val vibrator = getVibrator() ?: return
        if (!vibrator.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val amplitude = if (vibrator.hasAmplitudeControl()) {
                MAX_AMPLITUDE
            } else {
                VibrationEffect.DEFAULT_AMPLITUDE
            }
            val effect = VibrationEffect.createOneShot(PULSE_DURATION_MS, amplitude)
            vibrateWithEffect(vibrator, effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(PULSE_DURATION_MS)
        }
    }

    override fun onWorkoutTimerFinished() {
        val vibrator = getVibrator() ?: return
        if (!vibrator.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = if (vibrator.hasAmplitudeControl()) {
                VibrationEffect.createWaveform(
                    WORKOUT_END_PATTERN,
                    WORKOUT_END_AMPLITUDES,
                    NO_REPEAT
                )
            } else {
                VibrationEffect.createWaveform(WORKOUT_END_PATTERN, NO_REPEAT)
            }
            vibrateWithEffect(vibrator, effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(WORKOUT_END_PATTERN, NO_REPEAT)
        }
    }

    private fun vibrateWithEffect(vibrator: Vibrator, effect: VibrationEffect) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val attributes = VibrationAttributes.Builder()
                .setUsage(VibrationAttributes.USAGE_ALARM)
                .build()
            vibrator.vibrate(effect, attributes)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build()
            @Suppress("DEPRECATION")
            vibrator.vibrate(effect, audioAttributes)
        }
    }

    private fun getVibrator(): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Vibrator::class.java)
        }
    }

    companion object {
        const val MAX_AMPLITUDE = 255
        const val PULSE_DURATION_MS = 600L
        const val PAUSE_DURATION_MS = 250L
        const val NO_REPEAT = -1

        /** Pattern producing three distinct pulses: wait 0ms, on, off, on, off, on. */
        val WORKOUT_END_PATTERN = longArrayOf(
            0L,
            PULSE_DURATION_MS,
            PAUSE_DURATION_MS,
            PULSE_DURATION_MS,
            PAUSE_DURATION_MS,
            PULSE_DURATION_MS
        )

        /** Full-strength amplitudes matching [WORKOUT_END_PATTERN]. */
        val WORKOUT_END_AMPLITUDES = intArrayOf(
            0,
            MAX_AMPLITUDE,
            0,
            MAX_AMPLITUDE,
            0,
            MAX_AMPLITUDE
        )
    }
}
