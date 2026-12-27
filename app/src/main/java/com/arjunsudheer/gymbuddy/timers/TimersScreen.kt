package com.arjunsudheer.gymbuddy.timers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.arjunsudheer.gymbuddy.ui.theme.GymbuddyTheme

/**
 * Timers screen hosting the workout duration timer (0-9h, 0-59m) and rest timer (0-59m).
 */
@Composable
fun TimersScreen(
    viewModel: TimersViewModel,
    modifier: Modifier = Modifier
) {
    val workoutTimer by viewModel.workoutTimer.collectAsState()
    val restTimer by viewModel.restTimer.collectAsState()

    TimersScreenContent(
        workoutTimer = workoutTimer,
        restTimer = restTimer,
        onWorkoutHoursChange = viewModel::setWorkoutHours,
        onWorkoutMinutesChange = viewModel::setWorkoutMinutes,
        onToggleWorkoutTimer = viewModel::toggleWorkoutTimer,
        onRestMinutesChange = viewModel::setRestMinutes,
        onToggleRestTimer = viewModel::toggleRestTimer,
        modifier = modifier
    )
}

@Composable
internal fun TimersScreenContent(
    workoutTimer: TimerUiState,
    restTimer: TimerUiState,
    onWorkoutHoursChange: (Int) -> Unit,
    onWorkoutMinutesChange: (Int) -> Unit,
    onToggleWorkoutTimer: () -> Unit,
    onRestMinutesChange: (Int) -> Unit,
    onToggleRestTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            text = "Timers",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Vibration,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Vibration strength follows your phone's alarm vibration slider in Settings.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        TimerCard(
            title = "Workout Timer",
            icon = Icons.Filled.FitnessCenter,
            state = workoutTimer,
            includeHours = true,
            onToggle = onToggleWorkoutTimer,
            buttonTestTag = "workout_timer_toggle",
            displayTestTag = "workout_timer_display",
            progressTestTag = "workout_timer_progress"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DurationDropdown(
                    label = "Hours",
                    value = workoutTimer.selectedHours,
                    range = TimerUiState.WORKOUT_HOURS_RANGE,
                    enabled = !workoutTimer.isRunning,
                    onValueSelected = onWorkoutHoursChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("workout_hours_dropdown")
                )
                DurationDropdown(
                    label = "Minutes",
                    value = workoutTimer.selectedMinutes,
                    range = TimerUiState.MINUTES_RANGE,
                    enabled = !workoutTimer.isRunning,
                    onValueSelected = onWorkoutMinutesChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("workout_minutes_dropdown")
                )
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        TimerCard(
            title = "Rest Timer",
            icon = Icons.Filled.HourglassBottom,
            state = restTimer,
            includeHours = false,
            onToggle = onToggleRestTimer,
            buttonTestTag = "rest_timer_toggle",
            displayTestTag = "rest_timer_display",
            progressTestTag = "rest_timer_progress"
        ) {
            DurationDropdown(
                label = "Minutes",
                value = restTimer.selectedMinutes,
                range = TimerUiState.MINUTES_RANGE,
                enabled = !restTimer.isRunning,
                onValueSelected = onRestMinutesChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rest_minutes_dropdown")
            )
        }
    }
}

@Composable
private fun TimerCard(
    title: String,
    icon: ImageVector,
    state: TimerUiState,
    includeHours: Boolean,
    onToggle: () -> Unit,
    buttonTestTag: String,
    displayTestTag: String,
    progressTestTag: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = state.formattedTime(includeHours = includeHours),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag(displayTestTag)
                )

                if (state.isRunning) {
                    LinearProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .testTag(progressTestTag),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        trackColor = MaterialTheme.colorScheme.outlineVariant,
                        strokeCap = StrokeCap.Round,
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )
                }
            }

            if (!state.isRunning) {
                content()
            }

            val buttonColor = if (state.isRunning) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.primary
            }

            Button(
                onClick = onToggle,
                enabled = state.isRunning || state.canStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag(buttonTestTag),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = if (state.isRunning) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (state.isRunning) "Stop" else "Start",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun DurationDropdown(
    label: String,
    value: Int,
    range: IntRange,
    enabled: Boolean,
    onValueSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = value.toString(),
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled)
                .fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            )
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 280.dp)
        ) {
            range.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.toString()) },
                    onClick = {
                        onValueSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Preview(name = "Timers Light", showBackground = true)
@Composable
private fun TimersScreenLightPreview() {
    GymbuddyTheme(darkTheme = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            TimersScreenContent(
                workoutTimer = TimerUiState(selectedHours = 1, selectedMinutes = 0),
                restTimer = TimerUiState(
                    selectedMinutes = 2,
                    remainingMillis = 75_000L,
                    isRunning = true
                ),
                onWorkoutHoursChange = {},
                onWorkoutMinutesChange = {},
                onToggleWorkoutTimer = {},
                onRestMinutesChange = {},
                onToggleRestTimer = {}
            )
        }
    }
}

@Preview(name = "Timers Dark", showBackground = true)
@Composable
private fun TimersScreenDarkPreview() {
    GymbuddyTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            TimersScreenContent(
                workoutTimer = TimerUiState(
                    selectedHours = 1,
                    selectedMinutes = 30,
                    remainingMillis = 3_600_000L,
                    isRunning = true
                ),
                restTimer = TimerUiState(selectedMinutes = 2),
                onWorkoutHoursChange = {},
                onWorkoutMinutesChange = {},
                onToggleWorkoutTimer = {},
                onRestMinutesChange = {},
                onToggleRestTimer = {}
            )
        }
    }
}
