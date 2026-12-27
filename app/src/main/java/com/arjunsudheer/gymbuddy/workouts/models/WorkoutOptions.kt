package com.arjunsudheer.gymbuddy.workouts.models

import java.math.BigDecimal

/**
 * Shared distance unit options and numeric input bounds used across settings, dialogs, and storage.
 */
object DistanceUnits {
    const val MI = "mi"
    const val KM = "km"
    const val M = "m"
    const val DEFAULT = MI

    /** Units offered in both Settings and Cardio's inline dropdown. */
    val all: List<String> = listOf(MI, KM, M)

    const val MAX_DISTANCE_MI_OR_KM = 500.0
    const val MAX_DISTANCE_M = 50000.0

    /**
     * Returns the maximum allowed distance value for [unit].
     */
    fun maxDistanceFor(unit: String): Double = if (unit == M) MAX_DISTANCE_M else MAX_DISTANCE_MI_OR_KM

    /**
     * Formats a distance value for display without trailing zeros (e.g., `5.0` -> `"5"`,
     * `3.10` -> `"3.1"`).
     */
    fun formatDistance(distance: Double): String =
        BigDecimal.valueOf(distance).stripTrailingZeros().toPlainString()
}

/**
 * Shared target-area options for flexibility and mobility workouts.
 */
object TargetAreas {
    val all: List<String> = listOf(
        "Full Body",
        "Upper Body",
        "Lower Body",
        "Back",
        "Hips",
        "Shoulders",
        "Neck"
    )
}

/** Maximum duration in minutes accepted by workout forms (24 hours). */
const val MAX_DURATION_MINUTES = 1440
