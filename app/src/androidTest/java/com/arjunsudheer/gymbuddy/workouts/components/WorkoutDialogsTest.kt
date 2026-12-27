package com.arjunsudheer.gymbuddy.workouts.components

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.arjunsudheer.gymbuddy.ui.theme.GymbuddyTheme
import com.arjunsudheer.gymbuddy.workouts.models.WeightExercise
import org.junit.Rule
import org.junit.Test

class WorkoutDialogsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun addExerciseModal_displaysLbs_whenUnitIsLbs() {
        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    weightUnit = "lbs",
                    onDismiss = {},
                    onSave = { _, _, _, _, _, _ -> },
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Weight").assertIsDisplayed()
        composeTestRule.onNodeWithText("lbs").assertIsDisplayed()
    }

    @Test
    fun addExerciseModal_displaysKg_whenUnitIsKg() {
        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    weightUnit = "kg",
                    onDismiss = {},
                    onSave = { _, _, _, _, _, _ -> },
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Weight").assertIsDisplayed()
        composeTestRule.onNodeWithText("kg").assertIsDisplayed()
    }

    @Test
    fun addExerciseModal_allowsChangingWeightUnitInline() {
        var savedUnit = ""

        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    weightUnit = "lbs",
                    onDismiss = {},
                    onSave = { _, _, _, _, unit, _ -> savedUnit = unit },
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Exercise Name").performTextInput("Bench Press")
        composeTestRule.onNodeWithText("Weight").performTextInput("60")
        composeTestRule.onNodeWithText("Sets").performTextInput("3")
        composeTestRule.onNodeWithText("Reps").performTextInput("10")

        composeTestRule.onNodeWithText("lbs").performClick()
        composeTestRule.onNodeWithText("kg").performClick()
        composeTestRule.onNodeWithText("Save Exercise").performClick()

        assert(savedUnit == "kg")
    }

    @Test
    fun addExerciseModal_editMode_prepopulatesFieldsAndSavesChanges() {
        var savedName = ""
        var savedWeight = ""
        var savedUnit = ""
        var savedNotes = ""

        val existing = WeightExercise(
            id = 7,
            name = "Bench Press",
            sets = 4,
            reps = 8,
            weight = 80,
            notes = "Pause reps",
            weightUnit = "kg"
        )

        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    exerciseToEdit = existing,
                    onDismiss = {},
                    onSave = { name, weight, _, _, unit, notes ->
                        savedName = name
                        savedWeight = weight
                        savedUnit = unit
                        savedNotes = notes
                    },
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Edit Exercise").assertIsDisplayed()
        composeTestRule.onNodeWithText("Exercise Type").assertDoesNotExist()
        composeTestRule.onNodeWithText("Bench Press").assertIsDisplayed()
        composeTestRule.onNodeWithText("80").assertIsDisplayed()
        composeTestRule.onNodeWithText("kg").assertIsDisplayed()
        composeTestRule.onNodeWithText("4").assertIsDisplayed()
        composeTestRule.onNodeWithText("8").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pause reps").assertIsDisplayed()

        composeTestRule.onNodeWithText("80").performTextReplacement("85")
        composeTestRule.onNodeWithText("Save Changes").performClick()

        assert(savedName == "Bench Press")
        assert(savedWeight == "85")
        assert(savedUnit == "kg")
        assert(savedNotes == "Pause reps")
    }

    @Test
    fun addExerciseModal_showsSuggestionsAndSelectsMatch() {
        var savedName = ""

        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    onDismiss = {},
                    onSave = { name, _, _, _, _, _ -> savedName = name },
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Exercise Name").performTextInput("ben")
        composeTestRule.onNodeWithText("Bench Press").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bench Press").performClick()

        composeTestRule.onNodeWithText("Incline Bench Press").assertDoesNotExist()
        composeTestRule.onNodeWithText("Weight").performTextInput("135")
        composeTestRule.onNodeWithText("Sets").performTextInput("3")
        composeTestRule.onNodeWithText("Reps").performTextInput("10")
        composeTestRule.onNodeWithText("Save Exercise").performClick()

        assert(savedName == "Bench Press")
    }

    @Test
    fun addExerciseModal_keepsCustomNameWhenNoSuggestionsMatch() {
        var savedName = ""

        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    onDismiss = {},
                    onSave = { name, _, _, _, _, _ -> savedName = name },
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Exercise Name").performTextInput("Custom Cable Move")
        composeTestRule.onNodeWithText("Weight").performTextInput("40")
        composeTestRule.onNodeWithText("Sets").performTextInput("3")
        composeTestRule.onNodeWithText("Reps").performTextInput("12")
        composeTestRule.onNodeWithText("Save Exercise").performClick()

        assert(savedName == "Custom Cable Move")
    }

    @Test
    fun addExerciseModal_editMode_showsSuggestionsWhenEditingName() {
        val existing = WeightExercise(
            id = 7,
            name = "Bench Press",
            sets = 4,
            reps = 8,
            weight = 80,
            notes = "",
            weightUnit = "kg"
        )

        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    exerciseToEdit = existing,
                    onDismiss = {},
                    onSave = { _, _, _, _, _, _ -> },
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Incline Bench Press").assertDoesNotExist()
        composeTestRule.onNodeWithText("Bench Press").performTextReplacement("squ")
        composeTestRule.onNodeWithText("Barbell Squat").assertIsDisplayed()
    }

    @Test
    fun addExerciseModal_saveButtonDisabled_whenFieldsEmpty() {
        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    onDismiss = {},
                    onSave = { _, _, _, _, _, _ -> },
                    onAddRestDay = {}
                )
            }
        }

        // Initially "Weight Exercise" is selected, fields are empty
        composeTestRule.onNodeWithText("Save Exercise").assertIsNotEnabled()

        // Fill one field
        composeTestRule.onNodeWithText("Exercise Name").performTextInput("Bench Press")
        composeTestRule.onNodeWithText("Save Exercise").assertIsNotEnabled()

        // Fill all fields
        composeTestRule.onNodeWithText("Weight").performTextInput("60")
        composeTestRule.onNodeWithText("Sets").performTextInput("3")
        composeTestRule.onNodeWithText("Reps").performTextInput("10")

        composeTestRule.onNodeWithText("Save Exercise").assertIsEnabled()
    }

    @Test
    fun addExerciseModal_saveButtonDisabled_whenValuesExceedMax() {
        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    onDismiss = {},
                    onSave = { _, _, _, _, _, _ -> },
                    onAddRestDay = {}
                )
            }
        }

        // Fill fields with valid data first
        composeTestRule.onNodeWithText("Exercise Name").performTextInput("Bench Press")
        composeTestRule.onNodeWithText("Weight").performTextInput("60")
        composeTestRule.onNodeWithText("Sets").performTextInput("3")
        composeTestRule.onNodeWithText("Reps").performTextInput("10")
        composeTestRule.onNodeWithText("Save Exercise").assertIsEnabled()

        // Test weight > 2000
        composeTestRule.onNodeWithText("Weight").performTextReplacement("2001")
        composeTestRule.onNodeWithText("Max weight is 2000").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save Exercise").assertIsNotEnabled()
        composeTestRule.onNodeWithText("Weight").performTextReplacement("60")

        // Test sets > 100
        composeTestRule.onNodeWithText("Sets").performTextReplacement("101")
        composeTestRule.onNodeWithText("Max 100").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save Exercise").assertIsNotEnabled()
        composeTestRule.onNodeWithText("Sets").performTextReplacement("3")

        // Test reps > 100
        composeTestRule.onNodeWithText("Reps").performTextReplacement("101")
        composeTestRule.onNodeWithText("Max 100").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save Exercise").assertIsNotEnabled()
    }

    @Test
    fun addExerciseModal_saveButtonDisabled_whenValuesNegative() {
        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    onDismiss = {},
                    onSave = { _, _, _, _, _, _ -> },
                    onAddRestDay = {}
                )
            }
        }

        // Fill fields with valid data first
        composeTestRule.onNodeWithText("Exercise Name").performTextInput("Bench Press")
        composeTestRule.onNodeWithText("Weight").performTextInput("60")
        composeTestRule.onNodeWithText("Sets").performTextInput("3")
        composeTestRule.onNodeWithText("Reps").performTextInput("10")
        composeTestRule.onNodeWithText("Save Exercise").assertIsEnabled()

        // Test weight negative
        composeTestRule.onNodeWithText("Weight").performTextReplacement("-1")
        composeTestRule.onNodeWithText("Must be positive").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save Exercise").assertIsNotEnabled()
        composeTestRule.onNodeWithText("Weight").performTextReplacement("60")

        // Test sets negative
        composeTestRule.onNodeWithText("Sets").performTextReplacement("-5")
        composeTestRule.onNodeWithText("Must be positive").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save Exercise").assertIsNotEnabled()
    }

    @Test
    fun addExerciseModal_saveButtonDisabled_whenFieldContainsOnlyMinus() {
        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    onDismiss = {},
                    onSave = { _, _, _, _, _, _ -> },
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Exercise Name").performTextInput("Bench Press")
        composeTestRule.onNodeWithText("Weight").performTextInput("-")
        composeTestRule.onNodeWithText("Sets").performTextInput("3")
        composeTestRule.onNodeWithText("Reps").performTextInput("10")

        composeTestRule.onNodeWithText("Must be positive").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save Exercise").assertIsNotEnabled()
    }
}
