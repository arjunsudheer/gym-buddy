package com.arjunsudheer.gymbuddy.workouts

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.arjunsudheer.gymbuddy.workouts.components.AddExerciseModal
import org.junit.Rule
import org.junit.Test

class WorkoutsUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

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
