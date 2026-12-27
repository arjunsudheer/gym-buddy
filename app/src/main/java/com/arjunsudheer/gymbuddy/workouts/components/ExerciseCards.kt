package com.arjunsudheer.gymbuddy.workouts.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arjunsudheer.gymbuddy.ui.theme.CompletedGreenAccentDark
import com.arjunsudheer.gymbuddy.ui.theme.CompletedGreenAccentLight
import com.arjunsudheer.gymbuddy.ui.theme.CompletedGreenDark
import com.arjunsudheer.gymbuddy.ui.theme.CompletedGreenLight
import com.arjunsudheer.gymbuddy.workouts.models.CardioExercise
import com.arjunsudheer.gymbuddy.workouts.models.DistanceUnits
import com.arjunsudheer.gymbuddy.workouts.models.Exercise
import com.arjunsudheer.gymbuddy.workouts.models.FlexibilityExercise
import com.arjunsudheer.gymbuddy.workouts.models.MindBodyExercise
import com.arjunsudheer.gymbuddy.workouts.models.OtherExercise
import com.arjunsudheer.gymbuddy.workouts.models.RestExercise
import com.arjunsudheer.gymbuddy.workouts.models.StrengthExercise

/**
 * Dispatches rendering of an [Exercise] to the card composable matching its category.
 *
 * [onClick] is only forwarded for editable entries because rest days have no editable fields.
 */
@Composable
fun WorkoutCard(
    exercise: Exercise,
    onClick: () -> Unit
) {
    when (exercise) {
        is StrengthExercise -> StrengthExerciseCard(exercise, onClick)
        is CardioExercise -> CardioExerciseCard(exercise, onClick)
        is FlexibilityExercise -> FlexibilityExerciseCard(exercise, onClick)
        is MindBodyExercise -> MindBodyExerciseCard(exercise, onClick)
        is OtherExercise -> OtherExerciseCard(exercise, onClick)
        is RestExercise -> RestExerciseCard(exercise)
    }
}

/**
 * Clickable card displaying a strength exercise's load/volume summary and optional notes.
 */
@Composable
fun StrengthExerciseCard(
    workout: StrengthExercise,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BaseWorkoutCard(
        title = workout.name,
        summary = "${workout.weight} ${workout.weightUnit} • ${workout.sets} sets • ${workout.reps} reps",
        notes = workout.notes,
        icon = Icons.Default.FitnessCenter,
        iconContentDescription = workout.workoutType.displayName,
        isCompleted = workout.isCompleted,
        onClick = onClick,
        modifier = modifier
    )
}

/**
 * Clickable card displaying a cardio workout's populated duration/distance metrics and notes.
 */
@Composable
fun CardioExerciseCard(
    workout: CardioExercise,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = listOfNotNull(
        "${workout.durationMinutes} min".takeIf { workout.durationMinutes > 0 },
        "${DistanceUnits.formatDistance(workout.distance)} ${workout.distanceUnit}"
            .takeIf { workout.distance > 0.0 }
    ).joinToString(" • ")

    BaseWorkoutCard(
        title = workout.name,
        summary = summary,
        notes = workout.notes,
        icon = Icons.AutoMirrored.Filled.DirectionsRun,
        iconContentDescription = workout.workoutType.displayName,
        isCompleted = workout.isCompleted,
        onClick = onClick,
        modifier = modifier
    )
}

/**
 * Clickable card displaying a flexibility/mobility entry's optional duration, target area,
 * and notes.
 */
@Composable
fun FlexibilityExerciseCard(
    workout: FlexibilityExercise,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = listOfNotNull(
        "${workout.durationMinutes} min".takeIf { workout.durationMinutes > 0 },
        workout.targetArea.takeIf { it.isNotBlank() }
    ).joinToString(" • ")

    BaseWorkoutCard(
        title = workout.name,
        summary = summary,
        notes = workout.notes,
        icon = Icons.Default.AccessibilityNew,
        iconContentDescription = workout.workoutType.displayName,
        isCompleted = workout.isCompleted,
        onClick = onClick,
        modifier = modifier
    )
}

/**
 * Clickable card displaying a mind/body session's optional duration and notes.
 */
@Composable
fun MindBodyExerciseCard(
    workout: MindBodyExercise,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val summary = if (workout.durationMinutes > 0) "${workout.durationMinutes} min" else ""

    BaseWorkoutCard(
        title = workout.name,
        summary = summary,
        notes = workout.notes,
        icon = Icons.Default.SelfImprovement,
        iconContentDescription = workout.workoutType.displayName,
        isCompleted = workout.isCompleted,
        onClick = onClick,
        modifier = modifier
    )
}

/**
 * Clickable card displaying an "Other" entry's title and optional notes.
 */
@Composable
fun OtherExerciseCard(
    workout: OtherExercise,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BaseWorkoutCard(
        title = workout.name,
        summary = "",
        notes = workout.notes,
        icon = Icons.AutoMirrored.Filled.EventNote,
        iconContentDescription = workout.workoutType.displayName,
        isCompleted = workout.isCompleted,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
private fun BaseWorkoutCard(
    title: String,
    summary: String,
    notes: String,
    icon: ImageVector,
    iconContentDescription: String,
    isCompleted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Derive darkness from the active MaterialTheme surface so explicit dark/light overrides
    // (such as previews or future theme toggles) always match card contrast.
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val targetContainerColor = if (isCompleted) {
        if (isDark) CompletedGreenDark else CompletedGreenLight
    } else {
        MaterialTheme.colorScheme.surface
    }
    val containerColor by animateColorAsState(
        targetValue = targetContainerColor,
        label = "workoutCardContainerColor"
    )
    val accentColor = if (isCompleted) {
        if (isDark) CompletedGreenAccentDark else CompletedGreenAccentLight
    } else {
        MaterialTheme.colorScheme.primary
    }
    val secondaryColor = if (isCompleted) {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .semantics {
                stateDescription = if (isCompleted) "Completed" else "Incomplete"
            }
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Completed",
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Icon(
                    imageVector = icon,
                    contentDescription = iconContentDescription,
                    tint = secondaryColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            if (summary.isNotBlank()) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyLarge,
                    color = secondaryColor
                )
            }
            if (notes.isNotBlank()) {
                Text(
                    text = notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryColor.copy(alpha = 0.85f)
                )
            }
        }
    }
}

/**
 * Non-interactive card representing a scheduled rest day.
 */
@Composable
fun RestExerciseCard(exercise: RestExercise) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = exercise.name,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
