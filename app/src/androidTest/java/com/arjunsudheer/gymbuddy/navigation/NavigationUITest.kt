package com.arjunsudheer.gymbuddy.navigation

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.arjunsudheer.gymbuddy.ui.theme.GymbuddyTheme
import org.junit.Rule
import org.junit.Test

class NavigationUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun topDaySelector_showsDaysAndSelects() {
        val days = listOf("Sun", "Mon", "Tue")
        var selectedDay = "Sun"

        composeTestRule.setContent {
            GymbuddyTheme {
                TopDaySelector(
                    days = days,
                    selectedDay = selectedDay,
                    onDaySelected = { selectedDay = it }
                )
            }
        }

        composeTestRule.onNodeWithText("Sunday").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sunday").performClick()

        composeTestRule.onNodeWithText("Monday").assertIsDisplayed()
        composeTestRule.onNodeWithText("Tuesday").assertIsDisplayed()

        composeTestRule.onNodeWithText("Monday").performClick()
        assert(selectedDay == "Mon")
    }

    @Test
    fun bottomNavBar_displaysAllItems() {
        composeTestRule.setContent {
            GymbuddyTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = "workouts"
                ) {
                    composable("workouts") {}
                    composable("timers") {}
                    composable("settings") {}
                }
                BottomNavBar(navController = navController)
            }
        }

        composeTestRule.onNodeWithText("Workouts").assertIsDisplayed()
        composeTestRule.onNodeWithText("Timers").assertIsDisplayed()
        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()

        val workoutsLeft = composeTestRule.onNodeWithText("Workouts").fetchSemanticsNode().boundsInRoot.left
        val timersLeft = composeTestRule.onNodeWithText("Timers").fetchSemanticsNode().boundsInRoot.left
        val settingsLeft = composeTestRule.onNodeWithText("Settings").fetchSemanticsNode().boundsInRoot.left
        assert(workoutsLeft < timersLeft && timersLeft < settingsLeft)
    }

    @Test
    fun bottomNavBar_itemIsClickable() {
        composeTestRule.setContent {
            GymbuddyTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = "workouts"
                ) {
                    composable("workouts") {}
                    composable("timers") {}
                    composable("settings") {}
                }
                BottomNavBar(navController = navController)
            }
        }

        composeTestRule.onNodeWithText("Workouts").performClick()
        composeTestRule.onNodeWithText("Timers").performClick()
        composeTestRule.onNodeWithText("Settings").performClick()
    }
}
