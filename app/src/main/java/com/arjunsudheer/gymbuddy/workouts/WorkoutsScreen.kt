package com.arjunsudheer.gymbuddy.workouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arjunsudheer.gymbuddy.navigation.TopDaySelector
import com.arjunsudheer.gymbuddy.ui.theme.CompletedGreenSwipe
import com.arjunsudheer.gymbuddy.workouts.components.AddExerciseModal
import com.arjunsudheer.gymbuddy.workouts.components.DeleteConfirmationDialog
import com.arjunsudheer.gymbuddy.workouts.components.RestDayConfirmationDialog
import com.arjunsudheer.gymbuddy.workouts.components.WorkoutCard
import com.arjunsudheer.gymbuddy.workouts.models.CardioExercise
import com.arjunsudheer.gymbuddy.workouts.models.DistanceUnits
import com.arjunsudheer.gymbuddy.workouts.models.RestExercise
import com.arjunsudheer.gymbuddy.workouts.models.StrengthExercise
import com.arjunsudheer.gymbuddy.workouts.models.WeightUnits

/**
 * Main screen displaying the selected day's workouts, swipe-to-delete actions, and add/edit dialogs.
 *
 * @param weightUnit Global default unit (`"lbs"` or `"kg"`) applied when creating new Strength entries.
 * @param distanceUnit Global default unit (`"mi"`, `"km"`, or `"m"`) applied when creating new Cardio entries.
 */
@Composable
fun WorkoutsScreen(
    modifier: Modifier = Modifier,
    weightUnit: String = WeightUnits.DEFAULT,
    distanceUnit: String = DistanceUnits.DEFAULT,
    viewModel: WorkoutsViewModel = viewModel(
        factory = WorkoutsViewModelFactory(LocalContext.current)
    )
) {
    val workouts by viewModel.workoutsForSelectedDay.collectAsState()
    val selectedDay by viewModel.selectedDay.collectAsState()
    val workoutToEdit by viewModel.workoutToEdit.collectAsState()
    val isAddVisible by viewModel.isAddModalVisible.collectAsState()
    val workoutToDelete by viewModel.workoutToDelete.collectAsState()
    val showRestDayConfirmation by viewModel.showRestDayConfirmation.collectAsState()

    // Re-check the current week whenever the user returns to the app so cards reset after Sunday midnight.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshCurrentWeek()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.showAddModal(true) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Workout") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TopDaySelector(
                days = viewModel.daysOfWeek,
                selectedDay = selectedDay,
                onDaySelected = { viewModel.selectDay(it) }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (workouts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No Scheduled Workouts",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(8.dp)) }
                    // Stable keys preserve per-item SwipeToDismissBox state across list updates.
                    items(workouts, key = { it.id }) { workout ->
                        val dismissState = rememberSwipeToDismissBoxState()
                        val currentWorkout by rememberUpdatedState(workout)
                        val canToggleCompletion = workout !is RestExercise

                        LaunchedEffect(dismissState.currentValue) {
                            when (dismissState.currentValue) {
                                SwipeToDismissBoxValue.StartToEnd -> {
                                    if (currentWorkout !is RestExercise) {
                                        viewModel.toggleWorkoutCompletion(currentWorkout)
                                    }
                                    dismissState.snapTo(SwipeToDismissBoxValue.Settled)
                                }
                                SwipeToDismissBoxValue.EndToStart -> {
                                    viewModel.confirmDeleteWorkout(currentWorkout)
                                    // Snap back immediately so the card is not stuck off-screen if the
                                    // user cancels the confirmation dialog.
                                    dismissState.snapTo(SwipeToDismissBoxValue.Settled)
                                }
                                SwipeToDismissBoxValue.Settled -> Unit
                            }
                        }

                        SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = canToggleCompletion,
                            backgroundContent = {
                                val direction = dismissState.dismissDirection
                                val backgroundColor = when (direction) {
                                    SwipeToDismissBoxValue.StartToEnd -> if (canToggleCompletion) {
                                        if (workout.isCompleted) MaterialTheme.colorScheme.surfaceVariant
                                        else CompletedGreenSwipe
                                    } else Color.Transparent
                                    SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.error
                                    SwipeToDismissBoxValue.Settled -> Color.Transparent
                                }
                                val alignment = if (direction == SwipeToDismissBoxValue.StartToEnd) {
                                    Alignment.CenterStart
                                } else {
                                    Alignment.CenterEnd
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(backgroundColor)
                                        .padding(horizontal = 20.dp),
                                    contentAlignment = alignment
                                ) {
                                    when (direction) {
                                        SwipeToDismissBoxValue.StartToEnd -> if (canToggleCompletion) {
                                            Icon(
                                                imageVector = if (workout.isCompleted) {
                                                    Icons.Default.Replay
                                                } else {
                                                    Icons.Default.Check
                                                },
                                                contentDescription = if (workout.isCompleted) {
                                                    "Mark incomplete"
                                                } else {
                                                    "Mark complete"
                                                },
                                                tint = if (workout.isCompleted) {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                } else {
                                                    Color.White
                                                }
                                            )
                                        }
                                        SwipeToDismissBoxValue.EndToStart -> Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = Color.White
                                        )
                                        SwipeToDismissBoxValue.Settled -> Unit
                                    }
                                }
                            }
                        ) {
                            WorkoutCard(
                                exercise = workout,
                                onClick = {
                                    // Rest-day cards have no editable fields.
                                    if (workout !is RestExercise) {
                                        viewModel.setWorkoutToEdit(workout)
                                    }
                                }
                            )
                        }
                    }
                    // Trailing space lets the final card scroll clear of the floating action button.
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }

    if (isAddVisible || workoutToEdit != null) {
        val editing = workoutToEdit
        val isRestDay = workouts.any { it is RestExercise }
        AddExerciseModal(
            // Rest-day restriction applies only when adding a new entry, not editing an existing one.
            isRestDay = editing == null && isRestDay,
            // Preserve the exercise's saved unit when editing instead of overriding with the global default.
            weightUnit = (editing as? StrengthExercise)?.weightUnit ?: weightUnit,
            distanceUnit = (editing as? CardioExercise)?.distanceUnit ?: distanceUnit,
            exerciseToEdit = editing,
            onDismiss = {
                viewModel.showAddModal(false)
                viewModel.setWorkoutToEdit(null)
            },
            onSave = { exercise ->
                viewModel.saveExercise(exercise)
            },
            onAddRestDay = {
                viewModel.onAddRestDayRequested()
                viewModel.showAddModal(false)
            }
        )
    }

    if (showRestDayConfirmation) {
        RestDayConfirmationDialog(
            onDismiss = { viewModel.setShowRestDayConfirmation(false) },
            onConfirm = { viewModel.addRestDay() }
        )
    }

    workoutToDelete?.let { workout ->
        DeleteConfirmationDialog(
            onDismiss = { viewModel.confirmDeleteWorkout(null) },
            onConfirm = { viewModel.deleteWorkout(workout) }
        )
    }
}
