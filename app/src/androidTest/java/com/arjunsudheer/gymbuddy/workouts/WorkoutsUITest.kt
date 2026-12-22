package com.arjunsudheer.gymbuddy.workouts

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.arjunsudheer.gymbuddy.workouts.components.AddExerciseModal
import com.arjunsudheer.gymbuddy.workouts.components.WeightExerciseCard
import com.arjunsudheer.gymbuddy.workouts.models.WeightExercise
import org.junit.Rule
import org.junit.Test

class WorkoutsUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun weightExerciseCard_showsCorrectData() {
        val exercise = WeightExercise(
            id = 1,
            name = "Bench Press",
            sets = 3,
            reps = 10,
            weight = 60,
            notes = "Feeling strong",
            weightUnit = "lbs"
        )

        composeTestRule.setContent {
            WeightExerciseCard(
                workout = exercise,
                onClick = {}
            )
        }

        composeTestRule.onNodeWithText("Bench Press").assertIsDisplayed()
        composeTestRule.onNodeWithText("60 lbs • 3 sets • 10 reps").assertIsDisplayed()
        composeTestRule.onNodeWithText("Feeling strong").assertIsDisplayed()
    }

    @Test
    fun weightExerciseCard_clickInvokesEditCallback() {
        var clicked = false
        val exercise = WeightExercise(
            id = 1,
            name = "Bench Press",
            sets = 3,
            reps = 10,
            weight = 60,
            notes = "Feeling strong"
        )

        composeTestRule.setContent {
            WeightExerciseCard(
                workout = exercise,
                onClick = { clicked = true }
            )
        }

        composeTestRule.onNodeWithText("Bench Press").performClick()
        assert(clicked)
    }

    @Test
    fun addExerciseModal_canInputData() {
        var savedName = ""
        var savedWeight = ""
        var savedUnit = ""

        composeTestRule.setContent {
            AddExerciseModal(
                isRestDay = false,
                onDismiss = {},
                onSave = { name, weight, _, _, unit, _ ->
                    savedName = name
                    savedWeight = weight
                    savedUnit = unit
                },
                onAddRestDay = {}
            )
        }

        composeTestRule.onNodeWithText("Exercise Name").performTextInput("Deadlift")
        composeTestRule.onNodeWithText("Weight").performTextInput("100")
        composeTestRule.onNodeWithText("Sets").performTextInput("3")
        composeTestRule.onNodeWithText("Reps").performTextInput("5")

        composeTestRule.onNodeWithText("Save Exercise").performClick()

        assert(savedName == "Deadlift")
        assert(savedWeight == "100")
        assert(savedUnit == "lbs")
    }
}
