package com.arjunsudheer.gymbuddy.timers

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.arjunsudheer.gymbuddy.ui.theme.GymbuddyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TimersUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun timersScreen_displaysBothTimersAndOnlyMinutesForRest() {
        composeTestRule.setContent {
            GymbuddyTheme {
                TimersScreenContent(
                    workoutTimer = TimerUiState(selectedHours = 1, selectedMinutes = 0),
                    restTimer = TimerUiState(selectedMinutes = 2),
                    onWorkoutHoursChange = {},
                    onWorkoutMinutesChange = {},
                    onToggleWorkoutTimer = {},
                    onRestMinutesChange = {},
                    onToggleRestTimer = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Timers").assertIsDisplayed()
        composeTestRule.onNodeWithText("Workout Timer").assertIsDisplayed()
        composeTestRule.onNodeWithText("Rest Timer").assertIsDisplayed()
        composeTestRule.onNodeWithTag("workout_timer_display").assertTextEquals("01:00:00")
        composeTestRule.onNodeWithTag("rest_timer_display").assertTextEquals("02:00")
        composeTestRule.onNodeWithTag("workout_hours_dropdown").assertIsDisplayed()
        composeTestRule.onNodeWithTag("workout_minutes_dropdown").assertIsDisplayed()
        composeTestRule.onNodeWithTag("rest_minutes_dropdown").assertIsDisplayed()
    }

    @Test
    fun timerToggleButton_changesLabelBetweenStartAndStop() {
        var workoutToggleCount = 0
        var restToggleCount = 0

        composeTestRule.setContent {
            GymbuddyTheme {
                TimersScreenContent(
                    workoutTimer = TimerUiState(selectedHours = 1, selectedMinutes = 0, isRunning = false),
                    restTimer = TimerUiState(selectedMinutes = 2, isRunning = true),
                    onWorkoutHoursChange = {},
                    onWorkoutMinutesChange = {},
                    onToggleWorkoutTimer = { workoutToggleCount++ },
                    onRestMinutesChange = {},
                    onToggleRestTimer = { restToggleCount++ }
                )
            }
        }

        composeTestRule.onNodeWithTag("workout_timer_toggle").performClick()
        composeTestRule.onNodeWithTag("rest_timer_toggle").performClick()
        composeTestRule.onNodeWithText("Start").assertIsDisplayed()
        composeTestRule.onNodeWithText("Stop").assertIsDisplayed()

        // Progress bar appears only when running; duration pickers hide when running.
        composeTestRule.onNodeWithTag("workout_timer_progress").assertDoesNotExist()
        composeTestRule.onNodeWithTag("rest_timer_progress").assertIsDisplayed()
        composeTestRule.onNodeWithTag("workout_hours_dropdown").assertIsDisplayed()
        composeTestRule.onNodeWithTag("rest_minutes_dropdown").assertDoesNotExist()

        assertEquals(1, workoutToggleCount)
        assertEquals(1, restToggleCount)
    }
}
