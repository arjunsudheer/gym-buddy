package com.arjunsudheer.gymbuddy.workouts.models

/**
 * Supported workout categories and their database discriminator keys and UI labels.
 */
enum class WorkoutType(val dbKey: String, val displayName: String) {
    STRENGTH("STRENGTH", "Strength"),
    CARDIO("CARDIO", "Cardio"),
    FLEXIBILITY("FLEXIBILITY", "Flexibility / Mobility"),
    MIND_BODY("MIND_BODY", "Mind / Body"),
    OTHER("OTHER", "Other"),
    REST("REST", "Rest Day");

    companion object {
        /**
         * Maps a stored `WorkoutEntity.type` string to its [WorkoutType].
         *
         * Legacy `"WEIGHT"` values and unrecognized keys fall back to [STRENGTH] so pre-v9 rows
         * remain readable.
         */
        fun fromDbKey(key: String): WorkoutType = when (key) {
            "WEIGHT" -> STRENGTH
            else -> entries.firstOrNull { it.dbKey == key } ?: STRENGTH
        }
    }
}

/**
 * Domain model for an item scheduled on a workout day.
 */
sealed interface Exercise {
    /** Unique identifier matching the backing `WorkoutEntity.id`. */
    val id: Int

    /** Display title shown on the workout card. */
    val name: String

    /** Category discriminator corresponding to this exercise type. */
    val workoutType: WorkoutType

    /** Whether this item has been completed in the current repeat week. */
    val isCompleted: Boolean
        get() = false
}

/**
 * A strength-training exercise with sets, reps, load, unit, and optional notes.
 */
data class StrengthExercise(
    override val id: Int,
    override val name: String,
    val sets: Int,
    val reps: Int,
    val weight: Int,
    val notes: String,
    val weightUnit: String = WeightUnits.DEFAULT,
    override val isCompleted: Boolean = false
) : Exercise {
    override val workoutType: WorkoutType = WorkoutType.STRENGTH
}

/**
 * A cardio workout with a required name and optional duration, distance (with unit), and notes.
 *
 * A `0` duration or `0.0` distance indicates the optional metric was omitted.
 */
data class CardioExercise(
    override val id: Int,
    override val name: String,
    val durationMinutes: Int = 0,
    val distance: Double = 0.0,
    val distanceUnit: String = DistanceUnits.DEFAULT,
    val notes: String = "",
    override val isCompleted: Boolean = false
) : Exercise {
    override val workoutType: WorkoutType = WorkoutType.CARDIO
}

/**
 * A flexibility or mobility session with a required name and optional duration, target area,
 * and notes.
 */
data class FlexibilityExercise(
    override val id: Int,
    override val name: String,
    val durationMinutes: Int = 0,
    val targetArea: String = "",
    val notes: String = "",
    override val isCompleted: Boolean = false
) : Exercise {
    override val workoutType: WorkoutType = WorkoutType.FLEXIBILITY
}

/**
 * A mind/body session (such as yoga, Pilates, breathwork, or meditation) with optional duration
 * and notes.
 */
data class MindBodyExercise(
    override val id: Int,
    override val name: String,
    val durationMinutes: Int = 0,
    val notes: String = "",
    override val isCompleted: Boolean = false
) : Exercise {
    override val workoutType: WorkoutType = WorkoutType.MIND_BODY
}

/**
 * A catch-all activity entry with a name and optional notes.
 */
data class OtherExercise(
    override val id: Int,
    override val name: String,
    val notes: String = "",
    override val isCompleted: Boolean = false
) : Exercise {
    override val workoutType: WorkoutType = WorkoutType.OTHER
}

/**
 * Marker entry indicating the user has designated a day as a rest day.
 *
 * Defaults [name] to `"Rest Day"` because rest entries have no user-supplied title.
 */
data class RestExercise(
    override val id: Int,
    override val name: String = "Rest Day"
) : Exercise {
    override val workoutType: WorkoutType = WorkoutType.REST
}
