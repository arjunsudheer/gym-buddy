package com.arjunsudheer.gymbuddy.workouts.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.arjunsudheer.gymbuddy.workouts.models.PopularExercises
import com.arjunsudheer.gymbuddy.workouts.models.WeightExercise
import com.arjunsudheer.gymbuddy.workouts.models.WeightUnits

private const val TYPE_WEIGHT_EXERCISE = "Weight Exercise"
private const val TYPE_REST_DAY = "Rest Day"

/**
 * Validates a bounded non-negative integer input string.
 *
 * Returns `null` when empty or valid; otherwise returns a user-facing error message so the field's
 * error border, helper text, and Save button enablement always stay in sync.
 */
private fun boundedNumberError(raw: String, maxValue: Int, maxMessage: String): String? {
    if (raw.isEmpty()) return null
    val parsed = raw.toIntOrNull()
    return when {
        raw.startsWith("-") || (parsed != null && parsed < 0) -> "Must be positive"
        parsed == null -> "Invalid number"
        parsed > maxValue -> maxMessage
        else -> null
    }
}

/**
 * Modal dialog for adding a new exercise, editing an existing [WeightExercise], or marking a day
 * as a rest day.
 *
 * @param isRestDay Whether the selected day is already marked as a rest day (blocks new additions).
 * @param weightUnit Initial weight unit when creating a new exercise; ignored when [exerciseToEdit] is set.
 * @param exerciseToEdit Non-null to open in edit mode pre-populated with the exercise's values.
 * @param onDismiss Invoked when the user taps Cancel.
 * @param onSave Invoked with `(name, weight, sets, reps, unit, notes)` on valid submission.
 * @param onAddRestDay Invoked when the user submits the `"Rest Day"` option.
 */
@Composable
fun AddExerciseModal(
    isRestDay: Boolean = false,
    weightUnit: String = WeightUnits.DEFAULT,
    exerciseToEdit: WeightExercise? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit,
    onAddRestDay: () -> Unit
) {
    val isEditing = exerciseToEdit != null
    // Key remember blocks on exerciseToEdit (and defaults) so switching between add and edit modes
    // resets form state instead of retaining values from a previous dialog invocation.
    var name by remember(exerciseToEdit) { mutableStateOf(exerciseToEdit?.name ?: "") }
    // Keep suggestions hidden until the user edits the name field so edit mode opens cleanly.
    var showSuggestions by remember(exerciseToEdit) { mutableStateOf(false) }
    var weight by remember(exerciseToEdit) { mutableStateOf(exerciseToEdit?.weight?.toString() ?: "") }
    var selectedWeightUnit by remember(exerciseToEdit, weightUnit) {
        mutableStateOf(exerciseToEdit?.weightUnit ?: weightUnit)
    }
    var sets by remember(exerciseToEdit) { mutableStateOf(exerciseToEdit?.sets?.toString() ?: "") }
    var reps by remember(exerciseToEdit) { mutableStateOf(exerciseToEdit?.reps?.toString() ?: "") }
    var notes by remember(exerciseToEdit) { mutableStateOf(exerciseToEdit?.notes ?: "") }
    var exerciseType by remember(exerciseToEdit, isRestDay) {
        mutableStateOf(if (!isEditing && isRestDay) TYPE_REST_DAY else TYPE_WEIGHT_EXERCISE)
    }
    var typeExpanded by remember { mutableStateOf(false) }

    val trimmedName = name.trim()
    val isExactMatch = remember(trimmedName) {
        PopularExercises.all.any { it.equals(trimmedName, ignoreCase = true) }
    }
    // Hide the dropdown once the input exactly matches a known exercise name.
    val suggestions = remember(trimmedName, showSuggestions, isExactMatch) {
        if (showSuggestions && !isExactMatch) PopularExercises.search(trimmedName) else emptyList()
    }

    val maxWeight = WeightUnits.maxWeightFor(selectedWeightUnit)
    val weightError = boundedNumberError(weight, maxWeight, "Max weight is $maxWeight")
    val setsError = boundedNumberError(sets, WeightUnits.MAX_SETS, "Max ${WeightUnits.MAX_SETS}")
    val repsError = boundedNumberError(reps, WeightUnits.MAX_REPS, "Max ${WeightUnits.MAX_REPS}")

    val scrollState = rememberScrollState()

    // Block back-press and outside-tap dismissal to avoid accidental loss of input.
    Dialog(
        onDismissRequest = { },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isEditing) "Edit Exercise" else "Add New Exercise",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                if (!isEditing) {
                    ExposedDropdownMenuBox(
                        expanded = typeExpanded,
                        onExpandedChange = { typeExpanded = !typeExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = exerciseType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Exercise Type") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = typeExpanded,
                            onDismissRequest = { typeExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(TYPE_WEIGHT_EXERCISE) },
                                onClick = {
                                    exerciseType = TYPE_WEIGHT_EXERCISE
                                    typeExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(TYPE_REST_DAY) },
                                onClick = {
                                    exerciseType = TYPE_REST_DAY
                                    typeExpanded = false
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (exerciseType == TYPE_WEIGHT_EXERCISE) {
                    if (!isEditing && isRestDay) {
                        Text(
                            text = "Cannot add exercises as this day is marked as a rest day.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                showSuggestions = true
                            },
                            label = { Text("Exercise Name") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        if (suggestions.isNotEmpty()) {
                            ExerciseSuggestionsList(
                                suggestions = suggestions,
                                onSelect = { selected ->
                                    name = selected
                                    showSuggestions = false
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            BoundedNumberField(
                                value = weight,
                                onValueChange = { weight = it },
                                label = "Weight",
                                errorMessage = weightError,
                                modifier = Modifier.weight(1f)
                            )

                            WeightUnitDropdown(
                                selectedUnit = selectedWeightUnit,
                                onUnitSelected = { selectedWeightUnit = it },
                                modifier = Modifier.width(104.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BoundedNumberField(
                                value = sets,
                                onValueChange = { sets = it },
                                label = "Sets",
                                errorMessage = setsError,
                                modifier = Modifier.weight(1f)
                            )
                            BoundedNumberField(
                                value = reps,
                                onValueChange = { reps = it },
                                label = "Reps",
                                errorMessage = repsError,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Notes") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                } else {
                    Text(
                        text = if (isRestDay) "This day is already marked as a rest day."
                        else "Marking this day as a rest day will clear all other exercises.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                val isWeightFormValid = name.isNotBlank() &&
                    weight.isNotBlank() && weightError == null &&
                    sets.isNotBlank() && setsError == null &&
                    reps.isNotBlank() && repsError == null

                val isButtonEnabled = when {
                    isEditing -> isWeightFormValid
                    exerciseType == TYPE_WEIGHT_EXERCISE -> !isRestDay && isWeightFormValid
                    else -> !isRestDay
                }

                Button(
                    onClick = {
                        if (exerciseType == TYPE_WEIGHT_EXERCISE) {
                            onSave(name, weight, sets, reps, selectedWeightUnit, notes)
                        } else {
                            onAddRestDay()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = isButtonEnabled,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = when {
                            isEditing -> "Save Changes"
                            exerciseType == TYPE_WEIGHT_EXERCISE -> "Save Exercise"
                            else -> "Set Rest Day"
                        }
                    )
                }

                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun ExerciseSuggestionsList(
    suggestions: List<String>,
    onSelect: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            suggestions.forEachIndexed { index, suggestion ->
                Text(
                    text = suggestion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(suggestion) }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                )
                if (index < suggestions.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

@Composable
private fun BoundedNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    errorMessage: String?,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        isError = errorMessage != null,
        supportingText = errorMessage?.let { message ->
            { Text(text = message, color = MaterialTheme.colorScheme.error) }
        }
    )
}

@Composable
private fun WeightUnitDropdown(
    selectedUnit: String,
    onUnitSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedUnit,
            onValueChange = {},
            readOnly = true,
            label = { Text("Unit") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            WeightUnits.all.forEach { unit ->
                DropdownMenuItem(
                    text = { Text(unit) },
                    onClick = {
                        onUnitSelected(unit)
                        expanded = false
                    }
                )
            }
        }
    }
}

/**
 * Confirmation dialog requiring an explicit user choice before deleting an exercise.
 */
@Composable
fun DeleteConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        // Require explicit Remove or Cancel confirmation to prevent mispresses.
        onDismissRequest = { },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        title = { Text("Remove this exercise?") },
        text = { Text("This action cannot be undone.") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Remove", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/**
 * Confirmation dialog warning that setting a rest day clears all existing exercises for that day.
 */
@Composable
fun RestDayConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        // Require explicit confirmation before clearing the day's scheduled exercises.
        onDismissRequest = { },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        ),
        title = { Text("Set as Rest Day?") },
        text = { Text("This will clear all existing exercises for this day. Continue?") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Set Rest Day", color = MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
