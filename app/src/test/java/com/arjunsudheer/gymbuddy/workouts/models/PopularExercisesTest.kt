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
}
