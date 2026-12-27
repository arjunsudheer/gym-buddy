package com.arjunsudheer.gymbuddy.workouts.components

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.arjunsudheer.gymbuddy.ui.theme.GymbuddyTheme
import com.arjunsudheer.gymbuddy.workouts.models.CardioExercise
import com.arjunsudheer.gymbuddy.workouts.models.FlexibilityExercise
import com.arjunsudheer.gymbuddy.workouts.models.MindBodyExercise
import com.arjunsudheer.gymbuddy.workouts.models.OtherExercise
import com.arjunsudheer.gymbuddy.workouts.models.RestExercise
import com.arjunsudheer.gymbuddy.workouts.models.StrengthExercise
import org.junit.Rule
import org.junit.Test

class ExerciseCardTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun strengthExerciseCard_displaysLbs_andIcon() {
        val exercise = StrengthExercise(1, "Bench Press", 3, 10, 60, "", weightUnit = "lbs")

        composeTestRule.setContent {
            GymbuddyTheme {
                StrengthExerciseCard(workout = exercise, onClick = {})
            }
        }

        composeTestRule.onNodeWithText("Bench Press").assertIsDisplayed()
        composeTestRule.onNodeWithText("60 lbs • 3 sets • 10 reps").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Strength").assertIsDisplayed()
    }

    @Test
    fun strengthExerciseCard_displaysKg_andInvokesOnClick() {
        val exercise = StrengthExercise(1, "Bench Press", 3, 10, 60, "Pause reps", weightUnit = "kg")
        var clicked = false

        composeTestRule.setContent {
            GymbuddyTheme {
                StrengthExerciseCard(workout = exercise, onClick = { clicked = true })
            }
        }

        composeTestRule.onNodeWithText("60 kg • 3 sets • 10 reps").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pause reps").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bench Press").performClick()
        assert(clicked)
    }

    @Test
    fun cardioExerciseCard_formatsOptionalMetricsWithoutDanglingSeparator() {
        val exercise = CardioExercise(2, "Outdoor Run", durationMinutes = 30, distance = 5.0, distanceUnit = "km")

        composeTestRule.setContent {
            GymbuddyTheme {
                CardioExerciseCard(workout = exercise, onClick = {})
            }
        }

        composeTestRule.onNodeWithText("Outdoor Run").assertIsDisplayed()
        composeTestRule.onNodeWithText("30 min • 5 km").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Cardio").assertIsDisplayed()
    }

    @Test
    fun cardioExerciseCard_omitsSummaryWhenOptionalMetricsEmpty() {
        val exercise = CardioExercise(3, "Spin Class", notes = "High energy")

        composeTestRule.setContent {
            GymbuddyTheme {
                CardioExerciseCard(workout = exercise, onClick = {})
            }
        }

        composeTestRule.onNodeWithText("Spin Class").assertIsDisplayed()
        composeTestRule.onNodeWithText("High energy").assertIsDisplayed()
        composeTestRule.onNodeWithText("•", substring = true).assertDoesNotExist()
    }

    @Test
    fun flexibilityExerciseCard_displaysDurationAndTargetArea() {
        val exercise = FlexibilityExercise(4, "Hamstring Stretch", durationMinutes = 15, targetArea = "Lower Body")

        composeTestRule.setContent {
            GymbuddyTheme {
                FlexibilityExerciseCard(workout = exercise, onClick = {})
            }
        }

        composeTestRule.onNodeWithText("Hamstring Stretch").assertIsDisplayed()
        composeTestRule.onNodeWithText("15 min • Lower Body").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Flexibility / Mobility").assertIsDisplayed()
    }

    @Test
    fun mindBodyExerciseCard_displaysDurationAndIcon() {
        val exercise = MindBodyExercise(5, "Vinyasa Flow", durationMinutes = 45, notes = "Morning")

        composeTestRule.setContent {
            GymbuddyTheme {
                MindBodyExerciseCard(workout = exercise, onClick = {})
            }
        }

        composeTestRule.onNodeWithText("Vinyasa Flow").assertIsDisplayed()
        composeTestRule.onNodeWithText("45 min").assertIsDisplayed()
        composeTestRule.onNodeWithText("Morning").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Mind / Body").assertIsDisplayed()
    }

    @Test
    fun otherExerciseCard_displaysNameNotesAndIcon() {
        val exercise = OtherExercise(6, "Sauna", notes = "20 min recovery")

        composeTestRule.setContent {
            GymbuddyTheme {
                OtherExerciseCard(workout = exercise, onClick = {})
            }
        }

        composeTestRule.onNodeWithText("Sauna").assertIsDisplayed()
        composeTestRule.onNodeWithText("20 min recovery").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Other").assertIsDisplayed()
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

    @Test
    fun strengthExerciseCard_incompleteStateDescriptionAndNoCheckmark() {
        val exercise = StrengthExercise(1, "Bench Press", 3, 10, 135, "", isCompleted = false)

        composeTestRule.setContent {
            GymbuddyTheme {
                StrengthExerciseCard(workout = exercise, onClick = {})
            }
        }

        composeTestRule.onNode(hasStateDescription("Incomplete")).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Completed").assertDoesNotExist()
    }

    @Test
    fun strengthExerciseCard_completedShowsStateDescriptionAndCheckmark() {
        val exercise = StrengthExercise(1, "Bench Press", 3, 10, 135, "", isCompleted = true)

        composeTestRule.setContent {
            GymbuddyTheme {
                StrengthExerciseCard(workout = exercise, onClick = {})
            }
        }

        composeTestRule.onNode(hasStateDescription("Completed")).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Completed").assertIsDisplayed()
    }

    @Test
    fun cardioExerciseCard_completedShowsCheckmark() {
        val exercise = CardioExercise(2, "Outdoor Run", durationMinutes = 30, isCompleted = true)

        composeTestRule.setContent {
            GymbuddyTheme {
                CardioExerciseCard(workout = exercise, onClick = {})
            }
        }

        composeTestRule.onNode(hasStateDescription("Completed")).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Completed").assertIsDisplayed()
    }
}
