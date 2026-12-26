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
    weightUnit: String = "lbs",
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
    var unitExpanded by remember { mutableStateOf(false) }
    val weightUnitOptions = listOf("lbs", "kg")
    var sets by remember(exerciseToEdit) { mutableStateOf(exerciseToEdit?.sets?.toString() ?: "") }
    var reps by remember(exerciseToEdit) { mutableStateOf(exerciseToEdit?.reps?.toString() ?: "") }
    var notes by remember(exerciseToEdit) { mutableStateOf(exerciseToEdit?.notes ?: "") }
    var exerciseType by remember(exerciseToEdit, isRestDay) {
        mutableStateOf(if (!isEditing && isRestDay) "Rest Day" else "Weight Exercise")
    }
    var expanded by remember { mutableStateOf(false) }

    val trimmedName = name.trim()
    val isExactMatch = remember(trimmedName) {
        PopularExercises.all.any { it.equals(trimmedName, ignoreCase = true) }
    }
    // Hide the dropdown once the input exactly matches a known exercise name.
    val suggestions = remember(trimmedName, showSuggestions, isExactMatch) {
        if (showSuggestions && !isExactMatch) {
            PopularExercises.search(trimmedName)
        } else {
            emptyList()
        }
    }

    val weightVal = weight.toIntOrNull() ?: 0
    // 907 kg is the floor of 2000 lbs (~907.18 kg), keeping limits equivalent across units and
    // safely below the DB trigger's hard cap of 2000.
    val maxWeight = if (selectedWeightUnit == "lbs") 2000 else 907
    // Checking length > 1 avoids flagging a bare "-" as an error state while typing.
    val isWeightError = weight.isNotEmpty() && (weightVal !in 0..maxWeight || (weight.startsWith("-") && weight.length > 1))
    val setsVal = sets.toIntOrNull() ?: 0
    val isSetsError = sets.isNotEmpty() && (setsVal !in 0..100 || (sets.startsWith("-") && sets.length > 1))
    val repsVal = reps.toIntOrNull() ?: 0
    val isRepsError = reps.isNotEmpty() && (repsVal !in 0..100 || (reps.startsWith("-") && reps.length > 1))

    val scrollState = rememberScrollState()

    // Block back-press and outside-tap dismissal so users exit explicitly via Cancel or Save.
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
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = exerciseType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Exercise Type") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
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
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Weight Exercise") },
                                onClick = {
                                    exerciseType = "Weight Exercise"
                                    expanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Rest Day") },
                                onClick = {
                                    exerciseType = "Rest Day"
                                    expanded = false
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (exerciseType == "Weight Exercise") {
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
                                                .clickable {
                                                    name = suggestion
                                                    showSuggestions = false
                                                }
                                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                        )
                                        if (index < suggestions.lastIndex) {
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            OutlinedTextField(
                                value = weight,
                                onValueChange = { weight = it },
                                label = { Text("Weight") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                isError = isWeightError,
                                supportingText = {
                                    if (weightVal > maxWeight) {
                                        Text(text = "Max weight is $maxWeight", color = MaterialTheme.colorScheme.error)
                                    } else if (weightVal < 0 || weight.startsWith("-")) {
                                        Text(text = "Must be positive", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            )

                            ExposedDropdownMenuBox(
                                expanded = unitExpanded,
                                onExpandedChange = { unitExpanded = !unitExpanded },
                                modifier = Modifier.width(104.dp)
                            ) {
                                OutlinedTextField(
                                    value = selectedWeightUnit,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Unit") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                                    modifier = Modifier
                                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                                        .fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true
                                )
                                ExposedDropdownMenu(
                                    expanded = unitExpanded,
                                    onDismissRequest = { unitExpanded = false }
                                ) {
                                    weightUnitOptions.forEach { unit ->
                                        DropdownMenuItem(
                                            text = { Text(unit) },
                                            onClick = {
                                                selectedWeightUnit = unit
                                                unitExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = sets,
                                onValueChange = { sets = it },
                                label = { Text("Sets") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                isError = isSetsError,
                                supportingText = {
                                    if (setsVal > 100) {
                                        Text(text = "Max 100", color = MaterialTheme.colorScheme.error)
                                    } else if (setsVal < 0 || sets.startsWith("-")) {
                                        Text(text = "Must be positive", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            )
                            OutlinedTextField(
                                value = reps,
                                onValueChange = { reps = it },
                                label = { Text("Reps") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                isError = isRepsError,
                                supportingText = {
                                    if (repsVal > 100) {
                                        Text(text = "Max 100", color = MaterialTheme.colorScheme.error)
                                    } else if (repsVal < 0 || reps.startsWith("-")) {
                                        Text(text = "Must be positive", color = MaterialTheme.colorScheme.error)
                                    }
                                }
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
                    weight.isNotBlank() && !isWeightError &&
                    sets.isNotBlank() && !isSetsError &&
                    reps.isNotBlank() && !isRepsError

                val isButtonEnabled = when {
                    isEditing -> isWeightFormValid
                    exerciseType == "Weight Exercise" -> !isRestDay && isWeightFormValid
                    else -> !isRestDay
                }

                Button(
                    onClick = {
                        if (exerciseType == "Weight Exercise") {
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
                            exerciseType == "Weight Exercise" -> "Save Exercise"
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

/**
 * Confirmation dialog requiring an explicit user choice before deleting an exercise.
 */
@Composable
fun DeleteConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        // Require explicit Remove or Cancel confirmation instead of implicit dismissal.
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
