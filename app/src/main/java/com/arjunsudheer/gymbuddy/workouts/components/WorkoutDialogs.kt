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
import com.arjunsudheer.gymbuddy.workouts.models.CardioExercise
import com.arjunsudheer.gymbuddy.workouts.models.DistanceUnits
import com.arjunsudheer.gymbuddy.workouts.models.Exercise
import com.arjunsudheer.gymbuddy.workouts.models.FlexibilityExercise
import com.arjunsudheer.gymbuddy.workouts.models.MAX_DURATION_MINUTES
import com.arjunsudheer.gymbuddy.workouts.models.MindBodyExercise
import com.arjunsudheer.gymbuddy.workouts.models.OtherExercise
import com.arjunsudheer.gymbuddy.workouts.models.PopularExercises
import com.arjunsudheer.gymbuddy.workouts.models.RestExercise
import com.arjunsudheer.gymbuddy.workouts.models.StrengthExercise
import com.arjunsudheer.gymbuddy.workouts.models.TargetAreas
import com.arjunsudheer.gymbuddy.workouts.models.WeightUnits
import com.arjunsudheer.gymbuddy.workouts.models.WorkoutType

private const val TARGET_AREA_NONE = "None"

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
 * Validates a bounded non-negative decimal input string.
 */
private fun boundedDecimalError(raw: String, maxValue: Double, maxMessage: String): String? {
    if (raw.isEmpty()) return null
    val parsed = raw.toDoubleOrNull()
    return when {
        raw.startsWith("-") || (parsed != null && parsed < 0.0) -> "Must be positive"
        parsed == null || !parsed.isFinite() -> "Invalid number"
        parsed > maxValue -> maxMessage
        else -> null
    }
}

/**
 * Modal dialog for adding a new workout, editing an existing non-rest [Exercise], or marking a day
 * as a rest day.
 *
 * @param isRestDay Whether the selected day is already marked as a rest day (blocks new additions).
 * @param weightUnit Initial weight unit when creating a new Strength entry.
 * @param distanceUnit Initial distance unit when creating a new Cardio entry.
 * @param exerciseToEdit Non-null to open in edit mode pre-populated with the exercise's values.
 * @param onDismiss Invoked when the user taps Cancel.
 * @param onSave Invoked with the constructed [Exercise] on valid submission.
 * @param onAddRestDay Invoked when the user submits the `"Rest Day"` option.
 */
@Composable
fun AddExerciseModal(
    isRestDay: Boolean = false,
    weightUnit: String = WeightUnits.DEFAULT,
    distanceUnit: String = DistanceUnits.DEFAULT,
    exerciseToEdit: Exercise? = null,
    onDismiss: () -> Unit,
    onSave: (Exercise) -> Unit,
    onAddRestDay: () -> Unit
) {
    val isEditing = exerciseToEdit != null
    // Key remember blocks on exerciseToEdit (and defaults) so switching between add and edit modes
    // resets form state instead of retaining values from a previous dialog invocation.
    var selectedType by remember(exerciseToEdit, isRestDay) {
        mutableStateOf(
            exerciseToEdit?.workoutType ?: if (isRestDay) WorkoutType.REST else WorkoutType.STRENGTH
        )
    }
    var name by remember(exerciseToEdit) { mutableStateOf(exerciseToEdit?.name ?: "") }
    // Keep suggestions hidden until the user edits the name field so edit mode opens cleanly.
    var showSuggestions by remember(exerciseToEdit) { mutableStateOf(false) }

    var weight by remember(exerciseToEdit) {
        mutableStateOf((exerciseToEdit as? StrengthExercise)?.weight?.toString() ?: "")
    }
    var selectedWeightUnit by remember(exerciseToEdit, weightUnit) {
        mutableStateOf((exerciseToEdit as? StrengthExercise)?.weightUnit ?: weightUnit)
    }
    var sets by remember(exerciseToEdit) {
        mutableStateOf((exerciseToEdit as? StrengthExercise)?.sets?.toString() ?: "")
    }
    var reps by remember(exerciseToEdit) {
        mutableStateOf((exerciseToEdit as? StrengthExercise)?.reps?.toString() ?: "")
    }

    var duration by remember(exerciseToEdit) {
        val initialDuration = when (exerciseToEdit) {
            is CardioExercise -> exerciseToEdit.durationMinutes
            is FlexibilityExercise -> exerciseToEdit.durationMinutes
            is MindBodyExercise -> exerciseToEdit.durationMinutes
            else -> 0
        }
        mutableStateOf(if (initialDuration > 0) initialDuration.toString() else "")
    }
    var distance by remember(exerciseToEdit) {
        val initialDistance = (exerciseToEdit as? CardioExercise)?.distance ?: 0.0
        mutableStateOf(
            if (initialDistance > 0.0) DistanceUnits.formatDistance(initialDistance) else ""
        )
    }
    var selectedDistanceUnit by remember(exerciseToEdit, distanceUnit) {
        mutableStateOf((exerciseToEdit as? CardioExercise)?.distanceUnit ?: distanceUnit)
    }
    var targetArea by remember(exerciseToEdit) {
        mutableStateOf((exerciseToEdit as? FlexibilityExercise)?.targetArea ?: "")
    }

    var notes by remember(exerciseToEdit) {
        mutableStateOf(
            when (exerciseToEdit) {
                is StrengthExercise -> exerciseToEdit.notes
                is CardioExercise -> exerciseToEdit.notes
                is FlexibilityExercise -> exerciseToEdit.notes
                is MindBodyExercise -> exerciseToEdit.notes
                is OtherExercise -> exerciseToEdit.notes
                else -> ""
            }
        )
    }
    var typeExpanded by remember { mutableStateOf(false) }

    val trimmedName = name.trim()
    val categoryCatalog = remember(selectedType) { PopularExercises.forType(selectedType) }
    val isExactMatch = remember(trimmedName, categoryCatalog) {
        categoryCatalog.any { it.equals(trimmedName, ignoreCase = true) }
    }
    // Hide the dropdown once the input exactly matches a known workout name in this category.
    val suggestions = remember(trimmedName, selectedType, showSuggestions, isExactMatch) {
        if (showSuggestions && !isExactMatch) {
            PopularExercises.search(trimmedName, type = selectedType)
        } else {
            emptyList()
        }
    }

    val maxWeight = WeightUnits.maxWeightFor(selectedWeightUnit)
    val weightError = boundedNumberError(weight, maxWeight, "Max weight is $maxWeight")
    val setsError = boundedNumberError(sets, WeightUnits.MAX_SETS, "Max ${WeightUnits.MAX_SETS}")
    val repsError = boundedNumberError(reps, WeightUnits.MAX_REPS, "Max ${WeightUnits.MAX_REPS}")
    val durationError = boundedNumberError(
        duration,
        MAX_DURATION_MINUTES,
        "Max $MAX_DURATION_MINUTES min"
    )
    val maxDistance = DistanceUnits.maxDistanceFor(selectedDistanceUnit)
    val distanceError = boundedDecimalError(
        distance,
        maxDistance,
        "Max ${DistanceUnits.formatDistance(maxDistance)}"
    )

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
                    text = if (isEditing) "Edit Workout" else "Add New Workout",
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
                            value = selectedType.displayName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Workout Type") },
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
                            WorkoutType.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.displayName) },
                                    onClick = {
                                        if (option != selectedType) {
                                            selectedType = option
                                            // Reset category-specific inputs so stale values never
                                            // leak into a different workout type.
                                            weight = ""
                                            sets = ""
                                            reps = ""
                                            duration = ""
                                            distance = ""
                                            targetArea = ""
                                        }
                                        typeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (selectedType == WorkoutType.REST) {
                    Text(
                        text = if (isRestDay) "This day is already marked as a rest day."
                        else "Marking this day as a rest day will clear all other exercises.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else if (!isEditing && isRestDay) {
                    Text(
                        text = "Cannot add workouts as this day is marked as a rest day.",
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
                        label = { Text("Workout Name") },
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

                    when (selectedType) {
                        WorkoutType.STRENGTH -> {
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

                                OptionDropdown(
                                    label = "Unit",
                                    selectedOption = selectedWeightUnit,
                                    options = WeightUnits.all,
                                    onOptionSelected = { selectedWeightUnit = it },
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
                        }

                        WorkoutType.CARDIO -> {
                            Spacer(modifier = Modifier.height(12.dp))

                            BoundedNumberField(
                                value = duration,
                                onValueChange = { duration = it },
                                label = "Duration (min, optional)",
                                errorMessage = durationError,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                BoundedDecimalField(
                                    value = distance,
                                    onValueChange = { distance = it },
                                    label = "Distance (optional)",
                                    errorMessage = distanceError,
                                    modifier = Modifier.weight(1f)
                                )

                                OptionDropdown(
                                    label = "Unit",
                                    selectedOption = selectedDistanceUnit,
                                    options = DistanceUnits.all,
                                    onOptionSelected = { selectedDistanceUnit = it },
                                    modifier = Modifier.width(104.dp)
                                )
                            }
                        }

                        WorkoutType.FLEXIBILITY -> {
                            Spacer(modifier = Modifier.height(12.dp))

                            BoundedNumberField(
                                value = duration,
                                onValueChange = { duration = it },
                                label = "Duration (min, optional)",
                                errorMessage = durationError,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            val targetAreaOptions = remember { listOf(TARGET_AREA_NONE) + TargetAreas.all }
                            OptionDropdown(
                                label = "Target Area (optional)",
                                selectedOption = targetArea.ifBlank { TARGET_AREA_NONE },
                                options = targetAreaOptions,
                                onOptionSelected = { chosen ->
                                    targetArea = if (chosen == TARGET_AREA_NONE) "" else chosen
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        WorkoutType.MIND_BODY -> {
                            Spacer(modifier = Modifier.height(12.dp))

                            BoundedNumberField(
                                value = duration,
                                onValueChange = { duration = it },
                                label = "Duration (min, optional)",
                                errorMessage = durationError,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        WorkoutType.OTHER, WorkoutType.REST -> Unit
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

                Spacer(modifier = Modifier.height(24.dp))

                val isFormValid = when (selectedType) {
                    WorkoutType.STRENGTH -> name.isNotBlank() &&
                        weight.isNotBlank() && weightError == null &&
                        sets.isNotBlank() && setsError == null &&
                        reps.isNotBlank() && repsError == null

                    WorkoutType.CARDIO -> name.isNotBlank() &&
                        durationError == null &&
                        distanceError == null

                    WorkoutType.FLEXIBILITY,
                    WorkoutType.MIND_BODY -> name.isNotBlank() && durationError == null

                    WorkoutType.OTHER -> name.isNotBlank()

                    WorkoutType.REST -> true
                }

                val isButtonEnabled = when {
                    isEditing -> isFormValid
                    selectedType == WorkoutType.REST -> !isRestDay
                    else -> !isRestDay && isFormValid
                }

                Button(
                    onClick = {
                        if (selectedType == WorkoutType.REST) {
                            onAddRestDay()
                        } else {
                            val id = exerciseToEdit?.id ?: 0
                            val exercise = when (selectedType) {
                                WorkoutType.STRENGTH -> StrengthExercise(
                                    id = id,
                                    name = name,
                                    weight = (weight.toIntOrNull() ?: 0).coerceAtLeast(0),
                                    weightUnit = selectedWeightUnit,
                                    sets = (sets.toIntOrNull() ?: 0).coerceAtLeast(0),
                                    reps = (reps.toIntOrNull() ?: 0).coerceAtLeast(0),
                                    notes = notes
                                )
                                WorkoutType.CARDIO -> CardioExercise(
                                    id = id,
                                    name = name,
                                    durationMinutes = (duration.toIntOrNull() ?: 0).coerceAtLeast(0),
                                    distance = (distance.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                                    distanceUnit = selectedDistanceUnit,
                                    notes = notes
                                )
                                WorkoutType.FLEXIBILITY -> FlexibilityExercise(
                                    id = id,
                                    name = name,
                                    durationMinutes = (duration.toIntOrNull() ?: 0).coerceAtLeast(0),
                                    targetArea = targetArea,
                                    notes = notes
                                )
                                WorkoutType.MIND_BODY -> MindBodyExercise(
                                    id = id,
                                    name = name,
                                    durationMinutes = (duration.toIntOrNull() ?: 0).coerceAtLeast(0),
                                    notes = notes
                                )
                                WorkoutType.OTHER -> OtherExercise(
                                    id = id,
                                    name = name,
                                    notes = notes
                                )
                                WorkoutType.REST -> RestExercise(id = id)
                            }
                            onSave(exercise)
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
                            selectedType == WorkoutType.REST -> "Set Rest Day"
                            else -> "Save Workout"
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
private fun BoundedDecimalField(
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
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        isError = errorMessage != null,
        supportingText = errorMessage?.let { message ->
            { Text(text = message, color = MaterialTheme.colorScheme.error) }
        }
    )
}

@Composable
private fun OptionDropdown(
    label: String,
    selectedOption: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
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
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onOptionSelected(option)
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
