package com.arjunsudheer.gymbuddy.workouts.components

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.arjunsudheer.gymbuddy.ui.theme.GymbuddyTheme
import com.arjunsudheer.gymbuddy.workouts.models.RestExercise
import com.arjunsudheer.gymbuddy.workouts.models.WeightExercise
import org.junit.Rule
import org.junit.Test

class ExerciseCardTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun weightExerciseCard_displaysLbs_whenUnitIsLbs() {
        val exercise = WeightExercise(1, "Bench Press", 3, 10, 60, "", weightUnit = "lbs")

        composeTestRule.setContent {
            GymbuddyTheme {
                WeightExerciseCard(
                    workout = exercise,
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Bench Press").assertIsDisplayed()
        composeTestRule.onNodeWithText("60 lbs • 3 sets • 10 reps").assertIsDisplayed()
    }

    @Test
    fun weightExerciseCard_displaysKg_whenUnitIsKg() {
        val exercise = WeightExercise(1, "Bench Press", 3, 10, 60, "", weightUnit = "kg")

        composeTestRule.setContent {
            GymbuddyTheme {
                WeightExerciseCard(
                    workout = exercise,
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("60 kg • 3 sets • 10 reps").assertIsDisplayed()
    }

    @Test
    fun weightExerciseCard_displaysNotes_andInvokesOnClick() {
        val exercise = WeightExercise(1, "Bench Press", 3, 10, 60, "Pause reps", weightUnit = "kg")
        var clicked = false

        composeTestRule.setContent {
            GymbuddyTheme {
                WeightExerciseCard(
                    workout = exercise,
                    onClick = { clicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Pause reps").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bench Press").performClick()
        assert(clicked)
    }

    @Test
    fun restExerciseCard_displaysRestDay() {
        composeTestRule.setContent {
            GymbuddyTheme {
                RestExerciseCard(exercise = RestExercise(id = 1))
            }
        }

        composeTestRule.onNodeWithText("Rest Day").assertIsDisplayed()
    }
}
