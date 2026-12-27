package com.arjunsudheer.gymbuddy.workouts.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PopularExercisesTest {

    @Test
    fun `search returns empty list for blank query`() {
        assertTrue(PopularExercises.search("").isEmpty())
        assertTrue(PopularExercises.search("   ").isEmpty())
    }

    @Test
    fun `search returns prefix matches before substring matches`() {
        val results = PopularExercises.search("bench")
        assertTrue(results.isNotEmpty())
        assertEquals("Bench Press", results.first())
        assertTrue(results.all { it.contains("bench", ignoreCase = true) })
    }

    @Test
    fun `search is case insensitive and caps results`() {
        val results = PopularExercises.search("PRESS", maxResults = 3)
        assertEquals(3, results.size)
        assertTrue(results.all { it.contains("press", ignoreCase = true) })
    }

    @Test
    fun `search returns empty list when no exercises match`() {
        assertTrue(PopularExercises.search("xyznonexistent").isEmpty())
    }

    @Test
    fun `search scopes suggestions to selected workout category`() {
        val cardio = PopularExercises.search("run", WorkoutType.CARDIO)
        assertTrue(cardio.contains("Outdoor Run"))
        assertTrue(cardio.none { it == "Bench Press" })

        val flex = PopularExercises.search("hamstring", WorkoutType.FLEXIBILITY)
        assertTrue(flex.contains("Hamstring Stretch"))

        val mindBody = PopularExercises.search("vinyasa", WorkoutType.MIND_BODY)
        assertTrue(mindBody.contains("Vinyasa Flow"))

        val other = PopularExercises.search("pickle", WorkoutType.OTHER)
        assertTrue(other.contains("Pickleball"))

        assertTrue(PopularExercises.search("a", WorkoutType.REST).isEmpty())
    }

    @Test
    fun `each active category catalog contains no duplicate entries`() {
        WorkoutType.entries
            .filter { it != WorkoutType.REST }
            .forEach { type ->
                val list = PopularExercises.forType(type)
                assertTrue("Expected non-empty catalog for $type", list.isNotEmpty())
                assertEquals(
                    "Duplicate entry found in $type catalog",
                    list.size,
                    list.distinct().size
                )
            }
    }
}
