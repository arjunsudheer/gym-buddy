package com.arjunsudheer.gymbuddy.workouts

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.arjunsudheer.gymbuddy.workouts.components.AddExerciseModal
import com.arjunsudheer.gymbuddy.workouts.models.Exercise
import com.arjunsudheer.gymbuddy.workouts.models.StrengthExercise
import org.junit.Rule
import org.junit.Test

class WorkoutsUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun addExerciseModal_canInputData() {
        var saved: Exercise? = null

        composeTestRule.setContent {
            AddExerciseModal(
                isRestDay = false,
                onDismiss = {},
                onSave = { saved = it },
                onAddRestDay = {}
            )
        }

        composeTestRule.onNodeWithText("Workout Name").performTextInput("Deadlift")
        composeTestRule.onNodeWithText("Weight").performTextInput("100")
        composeTestRule.onNodeWithText("Sets").performTextInput("3")
        composeTestRule.onNodeWithText("Reps").performTextInput("5")

        composeTestRule.onNodeWithText("Save Workout").performClick()

        val strength = saved as? StrengthExercise
        assert(strength != null)
        assert(strength!!.name == "Deadlift")
        assert(strength.weight == 100)
        assert(strength.weightUnit == "lbs")
    }
}
