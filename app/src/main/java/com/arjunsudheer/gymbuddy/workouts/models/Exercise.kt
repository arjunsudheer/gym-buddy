package com.arjunsudheer.gymbuddy.workouts.models

/**
 * Domain model for an item scheduled on a workout day.
 */
sealed interface Exercise {
    /** Unique identifier matching the backing `WorkoutEntity.id`. */
    val id: Int

    /** Display title shown on the workout card. */
    val name: String
}

/**
 * A weighted strength-training exercise with sets, reps, load, and optional notes.
 */
data class WeightExercise(
    override val id: Int,
    override val name: String,
    val sets: Int,
    val reps: Int,
    val weight: Int,
    val notes: String,
    val weightUnit: String = "lbs"
) : Exercise

/**
 * Marker entry indicating the user has designated a day as a rest day.
 *
 * Defaults [name] to `"Rest Day"` because rest entries have no user-supplied title.
 */
data class RestExercise(
    override val id: Int,
    override val name: String = "Rest Day"
) : Exercise
