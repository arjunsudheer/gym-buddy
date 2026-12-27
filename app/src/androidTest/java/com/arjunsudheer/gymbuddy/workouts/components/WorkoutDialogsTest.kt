package com.arjunsudheer.gymbuddy.workouts.components

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.arjunsudheer.gymbuddy.ui.theme.GymbuddyTheme
import com.arjunsudheer.gymbuddy.workouts.models.CardioExercise
import com.arjunsudheer.gymbuddy.workouts.models.Exercise
import com.arjunsudheer.gymbuddy.workouts.models.FlexibilityExercise
import com.arjunsudheer.gymbuddy.workouts.models.MindBodyExercise
import com.arjunsudheer.gymbuddy.workouts.models.OtherExercise
import com.arjunsudheer.gymbuddy.workouts.models.StrengthExercise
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
                    onSave = {},
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Strength").assertIsDisplayed()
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
                    onSave = {},
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Weight").assertIsDisplayed()
        composeTestRule.onNodeWithText("kg").assertIsDisplayed()
    }

    @Test
    fun addExerciseModal_allowsChangingWeightUnitInline() {
        var saved: Exercise? = null

        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    weightUnit = "lbs",
                    onDismiss = {},
                    onSave = { saved = it },
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Workout Name").performTextInput("Bench Press")
        composeTestRule.onNodeWithText("Weight").performTextInput("60")
        composeTestRule.onNodeWithText("Sets").performTextInput("3")
        composeTestRule.onNodeWithText("Reps").performTextInput("10")

        composeTestRule.onNodeWithText("lbs").performClick()
        composeTestRule.onNodeWithText("kg").performClick()
        composeTestRule.onNodeWithText("Save Workout").performClick()

        assert((saved as? StrengthExercise)?.weightUnit == "kg")
    }

    @Test
    fun addExerciseModal_cardioRequiresOnlyNameAndAllowsInlineDistanceUnit() {
        var saved: Exercise? = null

        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    distanceUnit = "mi",
                    onDismiss = {},
                    onSave = { saved = it },
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Strength").performClick()
        composeTestRule.onNodeWithText("Cardio").performClick()

        composeTestRule.onNodeWithText("Save Workout").assertIsNotEnabled()
        composeTestRule.onNodeWithText("Workout Name").performTextInput("Outdoor Run")
        composeTestRule.onNodeWithText("Save Workout").assertIsEnabled()

        composeTestRule.onNodeWithText("Distance (optional)").performTextInput("5.2")
        composeTestRule.onNodeWithText("mi").performClick()
        composeTestRule.onNodeWithText("km").performClick()
        composeTestRule.onNodeWithText("Save Workout").performClick()

        val cardio = saved as? CardioExercise
        assert(cardio != null)
        assert(cardio!!.name == "Outdoor Run")
        assert(cardio.durationMinutes == 0)
        assert(cardio.distance == 5.2)
        assert(cardio.distanceUnit == "km")
    }

    @Test
    fun addExerciseModal_flexibilitySupportsTargetAreaAndAutofill() {
        var saved: Exercise? = null

        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    onDismiss = {},
                    onSave = { saved = it },
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Strength").performClick()
        composeTestRule.onNodeWithText("Flexibility / Mobility").performClick()

        composeTestRule.onNodeWithText("Workout Name").performTextInput("ham")
        composeTestRule.onNodeWithText("Hamstring Stretch").assertIsDisplayed()
        composeTestRule.onNodeWithText("Hamstring Stretch").performClick()

        composeTestRule.onNodeWithText("None").performClick()
        composeTestRule.onNodeWithText("Lower Body").performClick()
        composeTestRule.onNodeWithText("Duration (min, optional)").performTextInput("15")
        composeTestRule.onNodeWithText("Save Workout").performClick()

        val flexibility = saved as? FlexibilityExercise
        assert(flexibility != null)
        assert(flexibility!!.name == "Hamstring Stretch")
        assert(flexibility.durationMinutes == 15)
        assert(flexibility.targetArea == "Lower Body")
    }

    @Test
    fun addExerciseModal_mindBodyAndOtherModes() {
        var saved: Exercise? = null

        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    onDismiss = {},
                    onSave = { saved = it },
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Strength").performClick()
        composeTestRule.onNodeWithText("Mind / Body").performClick()
        composeTestRule.onNodeWithText("Workout Name").performTextInput("Vinyasa Flow")
        composeTestRule.onNodeWithText("Duration (min, optional)").performTextInput("45")
        composeTestRule.onNodeWithText("Save Workout").performClick()

        assert(saved is MindBodyExercise)
        assert((saved as MindBodyExercise).durationMinutes == 45)

        composeTestRule.onNodeWithText("Mind / Body").performClick()
        composeTestRule.onNodeWithText("Other").performClick()
        composeTestRule.onNodeWithText("Workout Name").performTextReplacement("Sauna")
        composeTestRule.onNodeWithText("Duration (min, optional)").assertDoesNotExist()
        composeTestRule.onNodeWithText("Notes").performTextInput("Post-workout")
        composeTestRule.onNodeWithText("Save Workout").performClick()

        assert(saved is OtherExercise)
        assert((saved as OtherExercise).notes == "Post-workout")
    }

    @Test
    fun addExerciseModal_editMode_prepopulatesFieldsAndSavesChanges() {
        var saved: Exercise? = null

        val existing = StrengthExercise(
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
                    onSave = { saved = it },
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Edit Workout").assertIsDisplayed()
        composeTestRule.onNodeWithText("Workout Type").assertDoesNotExist()
        composeTestRule.onNodeWithText("Bench Press").assertIsDisplayed()
        composeTestRule.onNodeWithText("80").assertIsDisplayed()
        composeTestRule.onNodeWithText("kg").assertIsDisplayed()
        composeTestRule.onNodeWithText("4").assertIsDisplayed()
        composeTestRule.onNodeWithText("8").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pause reps").assertIsDisplayed()

        composeTestRule.onNodeWithText("80").performTextReplacement("85")
        composeTestRule.onNodeWithText("Save Changes").performClick()

        val updated = saved as? StrengthExercise
        assert(updated != null)
        assert(updated!!.name == "Bench Press")
        assert(updated.weight == 85)
        assert(updated.weightUnit == "kg")
        assert(updated.notes == "Pause reps")
    }

    @Test
    fun addExerciseModal_showsSuggestionsAndSelectsMatch() {
        var saved: Exercise? = null

        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    onDismiss = {},
                    onSave = { saved = it },
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Workout Name").performTextInput("ben")
        composeTestRule.onNodeWithText("Bench Press").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bench Press").performClick()

        composeTestRule.onNodeWithText("Incline Bench Press").assertDoesNotExist()
        composeTestRule.onNodeWithText("Weight").performTextInput("135")
        composeTestRule.onNodeWithText("Sets").performTextInput("3")
        composeTestRule.onNodeWithText("Reps").performTextInput("10")
        composeTestRule.onNodeWithText("Save Workout").performClick()

        assert(saved?.name == "Bench Press")
    }

    @Test
    fun addExerciseModal_keepsCustomNameWhenNoSuggestionsMatch() {
        var saved: Exercise? = null

        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    onDismiss = {},
                    onSave = { saved = it },
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Workout Name").performTextInput("Custom Cable Move")
        composeTestRule.onNodeWithText("Weight").performTextInput("40")
        composeTestRule.onNodeWithText("Sets").performTextInput("3")
        composeTestRule.onNodeWithText("Reps").performTextInput("12")
        composeTestRule.onNodeWithText("Save Workout").performClick()

        assert(saved?.name == "Custom Cable Move")
    }

    @Test
    fun addExerciseModal_editMode_showsSuggestionsWhenEditingName() {
        val existing = StrengthExercise(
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
                    onSave = {},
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
                    onSave = {},
                    onAddRestDay = {}
                )
            }
        }

        // Initially "Strength" is selected, fields are empty
        composeTestRule.onNodeWithText("Save Workout").assertIsNotEnabled()

        // Fill one field
        composeTestRule.onNodeWithText("Workout Name").performTextInput("Bench Press")
        composeTestRule.onNodeWithText("Save Workout").assertIsNotEnabled()

        // Fill all fields
        composeTestRule.onNodeWithText("Weight").performTextInput("60")
        composeTestRule.onNodeWithText("Sets").performTextInput("3")
        composeTestRule.onNodeWithText("Reps").performTextInput("10")

        composeTestRule.onNodeWithText("Save Workout").assertIsEnabled()
    }

    @Test
    fun addExerciseModal_saveButtonDisabled_whenValuesExceedMax() {
        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    onDismiss = {},
                    onSave = {},
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Workout Name").performTextInput("Bench Press")
        composeTestRule.onNodeWithText("Weight").performTextInput("60")
        composeTestRule.onNodeWithText("Sets").performTextInput("3")
        composeTestRule.onNodeWithText("Reps").performTextInput("10")
        composeTestRule.onNodeWithText("Save Workout").assertIsEnabled()

        composeTestRule.onNodeWithText("Weight").performTextReplacement("2001")
        composeTestRule.onNodeWithText("Max weight is 2000").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save Workout").assertIsNotEnabled()
        composeTestRule.onNodeWithText("Weight").performTextReplacement("60")

        composeTestRule.onNodeWithText("Sets").performTextReplacement("101")
        composeTestRule.onNodeWithText("Max 100").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save Workout").assertIsNotEnabled()
        composeTestRule.onNodeWithText("Sets").performTextReplacement("3")

        composeTestRule.onNodeWithText("Reps").performTextReplacement("101")
        composeTestRule.onNodeWithText("Max 100").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save Workout").assertIsNotEnabled()
    }

    @Test
    fun addExerciseModal_cardioValidationBounds() {
        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    distanceUnit = "mi",
                    onDismiss = {},
                    onSave = {},
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Strength").performClick()
        composeTestRule.onNodeWithText("Cardio").performClick()
        composeTestRule.onNodeWithText("Workout Name").performTextInput("Run")

        composeTestRule.onNodeWithText("Duration (min, optional)").performTextInput("1441")
        composeTestRule.onNodeWithText("Max 1440 min").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save Workout").assertIsNotEnabled()
        composeTestRule.onNodeWithText("Duration (min, optional)").performTextReplacement("30")

        composeTestRule.onNodeWithText("Distance (optional)").performTextInput("501")
        composeTestRule.onNodeWithText("Max 500").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save Workout").assertIsNotEnabled()
    }

    @Test
    fun addExerciseModal_saveButtonDisabled_whenValuesNegative() {
        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    onDismiss = {},
                    onSave = {},
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Workout Name").performTextInput("Bench Press")
        composeTestRule.onNodeWithText("Weight").performTextInput("60")
        composeTestRule.onNodeWithText("Sets").performTextInput("3")
        composeTestRule.onNodeWithText("Reps").performTextInput("10")
        composeTestRule.onNodeWithText("Save Workout").assertIsEnabled()

        composeTestRule.onNodeWithText("Weight").performTextReplacement("-1")
        composeTestRule.onNodeWithText("Must be positive").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save Workout").assertIsNotEnabled()
        composeTestRule.onNodeWithText("Weight").performTextReplacement("60")

        composeTestRule.onNodeWithText("Sets").performTextReplacement("-5")
        composeTestRule.onNodeWithText("Must be positive").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save Workout").assertIsNotEnabled()
    }

    @Test
    fun addExerciseModal_saveButtonDisabled_whenFieldContainsOnlyMinus() {
        composeTestRule.setContent {
            GymbuddyTheme {
                AddExerciseModal(
                    isRestDay = false,
                    onDismiss = {},
                    onSave = {},
                    onAddRestDay = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Workout Name").performTextInput("Bench Press")
        composeTestRule.onNodeWithText("Weight").performTextInput("-")
        composeTestRule.onNodeWithText("Sets").performTextInput("3")
        composeTestRule.onNodeWithText("Reps").performTextInput("10")

        composeTestRule.onNodeWithText("Must be positive").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save Workout").assertIsNotEnabled()
    }
}
