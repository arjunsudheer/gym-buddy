package com.arjunsudheer.gymbuddy.settings

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.arjunsudheer.gymbuddy.ui.theme.GymbuddyTheme
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

class SettingsUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val viewModel: SettingsViewModel = mockk(relaxed = true)
    private val weightUnitFlow = MutableStateFlow("lbs")
    private val distanceUnitFlow = MutableStateFlow("mi")

    @Test
    fun settingsScreen_displaysOptionsAndSelects() {
        every { viewModel.weightUnit } returns weightUnitFlow
        every { viewModel.distanceUnit } returns distanceUnitFlow

        composeTestRule.setContent {
            GymbuddyTheme {
                SettingsScreen(viewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()
        composeTestRule.onNodeWithText("Default Weight Unit").assertIsDisplayed()
        composeTestRule.onNodeWithText("Default Distance Unit").assertIsDisplayed()
        composeTestRule.onNodeWithText("lbs").assertIsDisplayed()
        composeTestRule.onNodeWithText("mi").assertIsDisplayed()

        // Open weight unit dropdown and select kg
        composeTestRule.onNodeWithText("lbs").performClick()
        composeTestRule.onNodeWithText("kg").assertIsDisplayed()
        composeTestRule.onNodeWithText("kg").performClick()
        verify { viewModel.setWeightUnit("kg") }

        // Open distance unit dropdown and verify mi/km/m are offered
        composeTestRule.onNodeWithText("mi").performClick()
        composeTestRule.onNodeWithText("km").assertIsDisplayed()
        composeTestRule.onNodeWithText("m").assertIsDisplayed()
        composeTestRule.onNodeWithText("km").performClick()
        verify { viewModel.setDistanceUnit("km") }
    }
}
