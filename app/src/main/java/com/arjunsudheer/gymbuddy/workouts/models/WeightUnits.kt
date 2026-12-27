package com.arjunsudheer.gymbuddy.workouts.models

/**
 * Shared weight unit options and numeric input bounds used across settings, dialogs, and persistence.
 */
object WeightUnits {
    const val LBS = "lbs"
    const val KG = "kg"
    const val DEFAULT = LBS

    val all: List<String> = listOf(LBS, KG)

    const val MAX_WEIGHT_LBS = 2000

    // Floor of 2000 lbs in kilograms (~907.18 kg) so limits stay equivalent across units.
    const val MAX_WEIGHT_KG = 907

    const val MAX_SETS = 100
    const val MAX_REPS = 100

    /**
     * Returns the maximum allowed weight value for [unit].
     */
    fun maxWeightFor(unit: String): Int = if (unit == LBS) MAX_WEIGHT_LBS else MAX_WEIGHT_KG
}
