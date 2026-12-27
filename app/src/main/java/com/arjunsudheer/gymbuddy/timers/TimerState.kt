package com.arjunsudheer.gymbuddy.timers

/**
 * UI state for a single countdown timer.
 *
 * @property selectedHours Configured hours (always `0` for the rest timer; `0..9` for workout).
 * @property selectedMinutes Configured minutes (`0..59`).
 * @property remainingMillis Remaining countdown time in milliseconds.
 * @property isRunning Whether the timer is actively counting down.
 */
data class TimerUiState(
    val selectedHours: Int = 0,
    val selectedMinutes: Int = 0,
    val remainingMillis: Long = durationMillis(selectedHours, selectedMinutes),
    val isRunning: Boolean = false
) {
    /** Total configured duration in milliseconds. */
    val totalDurationMillis: Long
        get() = durationMillis(selectedHours, selectedMinutes)

    /** Whether a non-zero duration is configured so the timer can be started. */
    val canStart: Boolean
        get() = totalDurationMillis > 0L

    /** Remaining fraction in `[0f, 1f]` for progress indicators. */
    val progress: Float
        get() = if (totalDurationMillis <= 0L) {
            0f
        } else {
            (remainingMillis.toFloat() / totalDurationMillis.toFloat()).coerceIn(0f, 1f)
        }

    /** Remaining time rounded up to whole seconds for display. */
    private val displaySeconds: Long
        get() = ((remainingMillis + 999L) / 1000L).coerceAtLeast(0L)

    /** Formatted countdown string: `HH:MM:SS` when [includeHours] is true, else `MM:SS`. */
    fun formattedTime(includeHours: Boolean): String {
        val totalSec = displaySeconds
        return if (includeHours) {
            val hours = totalSec / 3600L
            val minutes = (totalSec % 3600L) / 60L
            val seconds = totalSec % 60L
            "${hours.pad2()}:${minutes.pad2()}:${seconds.pad2()}"
        } else {
            val minutes = totalSec / 60L
            val seconds = totalSec % 60L
            "${minutes.pad2()}:${seconds.pad2()}"
        }
    }

    private fun Long.pad2(): String = toString().padStart(2, '0')

    companion object {
        val WORKOUT_HOURS_RANGE = 0..9
        val MINUTES_RANGE = 0..59

        const val DEFAULT_WORKOUT_HOURS = 1
        const val DEFAULT_WORKOUT_MINUTES = 0
        const val DEFAULT_REST_MINUTES = 2

        fun durationMillis(hours: Int, minutes: Int): Long {
            return (hours.toLong() * 3600L + minutes.toLong() * 60L) * 1000L
        }
    }
}
