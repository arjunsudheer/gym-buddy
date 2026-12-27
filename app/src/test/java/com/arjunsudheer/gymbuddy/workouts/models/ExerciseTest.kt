package com.arjunsudheer.gymbuddy.workouts.models

import org.junit.Assert.assertEquals
import org.junit.Test

class ExerciseTest {

    @Test
    fun `StrengthExercise properties are correctly assigned`() {
        val exercise = StrengthExercise(
            id = 1,
            name = "Bench Press",
            sets = 3,
            reps = 10,
            weight = 60,
            notes = "Feeling strong"
        )

        assertEquals(1, exercise.id)
        assertEquals("Bench Press", exercise.name)
        assertEquals(3, exercise.sets)
        assertEquals(10, exercise.reps)
        assertEquals(60, exercise.weight)
        assertEquals("lbs", exercise.weightUnit)
        assertEquals("Feeling strong", exercise.notes)
        assertEquals(WorkoutType.STRENGTH, exercise.workoutType)
    }

    @Test
    fun `CardioExercise defaults optional fields`() {
        val exercise = CardioExercise(id = 2, name = "Outdoor Run")

        assertEquals(0, exercise.durationMinutes)
        assertEquals(0.0, exercise.distance, 0.0)
        assertEquals(DistanceUnits.MI, exercise.distanceUnit)
        assertEquals("", exercise.notes)
        assertEquals(WorkoutType.CARDIO, exercise.workoutType)
    }

    @Test
    fun `FlexibilityExercise defaults optional fields`() {
        val exercise = FlexibilityExercise(id = 3, name = "Hamstring Stretch")

        assertEquals(0, exercise.durationMinutes)
        assertEquals("", exercise.targetArea)
        assertEquals("", exercise.notes)
        assertEquals(WorkoutType.FLEXIBILITY, exercise.workoutType)
    }

    @Test
    fun `MindBodyExercise defaults optional fields`() {
        val exercise = MindBodyExercise(id = 4, name = "Vinyasa Flow")

        assertEquals(0, exercise.durationMinutes)
        assertEquals("", exercise.notes)
        assertEquals(WorkoutType.MIND_BODY, exercise.workoutType)
    }

    @Test
    fun `OtherExercise defaults notes to empty`() {
        val exercise = OtherExercise(id = 5, name = "Pickleball")

        assertEquals("", exercise.notes)
        assertEquals(WorkoutType.OTHER, exercise.workoutType)
    }

    @Test
    fun `RestExercise properties are correctly assigned`() {
        val exercise = RestExercise(id = 6)

        assertEquals(6, exercise.id)
        assertEquals("Rest Day", exercise.name)
        assertEquals(WorkoutType.REST, exercise.workoutType)
    }

    @Test
    fun `RestExercise with custom name`() {
        val exercise = RestExercise(id = 7, name = "Active Recovery")

        assertEquals(7, exercise.id)
        assertEquals("Active Recovery", exercise.name)
    }

    @Test
    fun `WorkoutType fromDbKey maps legacy WEIGHT and unknown values to STRENGTH`() {
        assertEquals(WorkoutType.STRENGTH, WorkoutType.fromDbKey("STRENGTH"))
        assertEquals(WorkoutType.STRENGTH, WorkoutType.fromDbKey("WEIGHT"))
        assertEquals(WorkoutType.STRENGTH, WorkoutType.fromDbKey("UNKNOWN"))
        assertEquals(WorkoutType.CARDIO, WorkoutType.fromDbKey("CARDIO"))
        assertEquals(WorkoutType.FLEXIBILITY, WorkoutType.fromDbKey("FLEXIBILITY"))
        assertEquals(WorkoutType.MIND_BODY, WorkoutType.fromDbKey("MIND_BODY"))
        assertEquals(WorkoutType.OTHER, WorkoutType.fromDbKey("OTHER"))
        assertEquals(WorkoutType.REST, WorkoutType.fromDbKey("REST"))
    }

    @Test
    fun `isCompleted defaults to false and can be set on workout types`() {
        assertEquals(false, StrengthExercise(1, "Bench", 3, 10, 60, "").isCompleted)
        assertEquals(true, StrengthExercise(1, "Bench", 3, 10, 60, "", isCompleted = true).isCompleted)
        assertEquals(true, CardioExercise(2, "Run", isCompleted = true).isCompleted)
        assertEquals(true, FlexibilityExercise(3, "Stretch", isCompleted = true).isCompleted)
        assertEquals(true, MindBodyExercise(4, "Yoga", isCompleted = true).isCompleted)
        assertEquals(true, OtherExercise(5, "Sauna", isCompleted = true).isCompleted)
        assertEquals(false, RestExercise(6).isCompleted)
    }
}
