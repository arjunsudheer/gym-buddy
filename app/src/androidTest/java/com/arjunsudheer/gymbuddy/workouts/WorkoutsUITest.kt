package com.arjunsudheer.gymbuddy.workouts

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.arjunsudheer.gymbuddy.ui.theme.GymbuddyTheme
import com.arjunsudheer.gymbuddy.workouts.components.AddExerciseModal
import com.arjunsudheer.gymbuddy.workouts.models.Exercise
import com.arjunsudheer.gymbuddy.workouts.models.StrengthExercise
import com.arjunsudheer.gymbuddy.workouts.models.WeekDay
import com.arjunsudheer.gymbuddy.workouts.models.WorkoutType
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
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

    @Test
    fun swipeRightTogglesCompletion_andSwipeLeftOpensDeleteDialog() {
        val currentWeek = "2026-12-20"
        val mondayFlow = MutableStateFlow(
            listOf(
                WorkoutEntity(
                    id = 1,
                    dayOfWeek = "Monday",
                    exerciseName = "Bench Press",
                    sets = 3,
                    reps = 10,
                    weight = 135,
                    type = WorkoutType.STRENGTH.dbKey,
                    completedWeekStart = null
                )
            )
        )
        val dao = mockk<WorkoutDao>(relaxed = true)
        WeekDay.entries.forEach { day ->
            every { dao.getWorkoutsForDay(day.fullName) } returns
                if (day == WeekDay.MONDAY) mondayFlow else flowOf(emptyList())
        }
        coEvery { dao.updateWorkoutCompletion(1, any()) } answers {
            val newWeek = secondArg<String?>()
            mondayFlow.value = mondayFlow.value.map { it.copy(completedWeekStart = newWeek) }
        }
        val viewModel = WorkoutsViewModel(dao, weekStartProvider = { currentWeek }).apply {
            selectDay(WeekDay.MONDAY.shortName)
        }

        composeTestRule.setContent {
            GymbuddyTheme {
                WorkoutsScreen(viewModel = viewModel)
            }
        }

        composeTestRule.onNode(hasStateDescription("Incomplete")).assertIsDisplayed()

        // Swipe left-to-right marks complete.
        composeTestRule.onNodeWithText("Bench Press").performTouchInput { swipeRight() }
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasStateDescription("Completed")).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Completed").assertIsDisplayed()

        // Swipe left-to-right again toggles back to incomplete.
        composeTestRule.onNodeWithText("Bench Press").performTouchInput { swipeRight() }
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasStateDescription("Incomplete")).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Completed").assertDoesNotExist()

        // Swipe right-to-left still triggers delete confirmation dialog.
        composeTestRule.onNodeWithText("Bench Press").performTouchInput { swipeLeft() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Remove this exercise?").assertIsDisplayed()
    }

    @Test
    fun swipeRightDoesNotToggleRestDayCard() {
        val dao = mockk<WorkoutDao>(relaxed = true)
        WeekDay.entries.forEach { day ->
            every { dao.getWorkoutsForDay(day.fullName) } returns
                if (day == WeekDay.SUNDAY) {
                    flowOf(
                        listOf(
                            WorkoutEntity(
                                id = 2,
                                dayOfWeek = "Sunday",
                                exerciseName = "Rest Day",
                                type = WorkoutType.REST.dbKey
                            )
                        )
                    )
                } else {
                    flowOf(emptyList())
                }
        }
        val viewModel = WorkoutsViewModel(dao, weekStartProvider = { "2026-12-20" }).apply {
            selectDay(WeekDay.SUNDAY.shortName)
        }

        composeTestRule.setContent {
            GymbuddyTheme {
                WorkoutsScreen(viewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithText("Rest Day").performTouchInput { swipeRight() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription("Completed").assertDoesNotExist()
    }
}
