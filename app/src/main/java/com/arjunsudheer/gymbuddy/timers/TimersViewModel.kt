package com.arjunsudheer.gymbuddy.timers

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * ViewModel managing independent workout duration and rest countdown timers.
 *
 * Uses a monotonic clock ([elapsedRealtimeMs]) rather than summing fixed delays so countdowns
 * stay accurate across thread scheduling jitter.
 */
class TimersViewModel(
    private val hapticFeedback: TimerHapticFeedback,
    private val elapsedRealtimeMs: () -> Long = { SystemClock.elapsedRealtime() }
) : ViewModel() {

    private val _workoutTimer = MutableStateFlow(
        TimerUiState(
            selectedHours = TimerUiState.DEFAULT_WORKOUT_HOURS,
            selectedMinutes = TimerUiState.DEFAULT_WORKOUT_MINUTES
        )
    )
    val workoutTimer: StateFlow<TimerUiState> = _workoutTimer.asStateFlow()

    private val _restTimer = MutableStateFlow(
        TimerUiState(
            selectedHours = 0,
            selectedMinutes = TimerUiState.DEFAULT_REST_MINUTES
        )
    )
    val restTimer: StateFlow<TimerUiState> = _restTimer.asStateFlow()

    private var workoutJob: Job? = null
    private var restJob: Job? = null

    /** Updates the configured workout timer hours (`0..9`). Ignored while running. */
    fun setWorkoutHours(hours: Int) {
        if (_workoutTimer.value.isRunning) return
        val clamped = hours.coerceIn(TimerUiState.WORKOUT_HOURS_RANGE)
        _workoutTimer.update { current ->
            current.copy(
                selectedHours = clamped,
                remainingMillis = TimerUiState.durationMillis(clamped, current.selectedMinutes)
            )
        }
    }

    /** Updates the configured workout timer minutes (`0..59`). Ignored while running. */
    fun setWorkoutMinutes(minutes: Int) {
        if (_workoutTimer.value.isRunning) return
        val clamped = minutes.coerceIn(TimerUiState.MINUTES_RANGE)
        _workoutTimer.update { current ->
            current.copy(
                selectedMinutes = clamped,
                remainingMillis = TimerUiState.durationMillis(current.selectedHours, clamped)
            )
        }
    }

    /** Starts the workout timer if stopped, or stops and resets it if running. */
    fun toggleWorkoutTimer() {
        if (_workoutTimer.value.isRunning) {
            stopWorkoutTimer()
        } else {
            startWorkoutTimer()
        }
    }

    /** Updates the configured rest timer minutes (`0..59`). Ignored while running. */
    fun setRestMinutes(minutes: Int) {
        if (_restTimer.value.isRunning) return
        val clamped = minutes.coerceIn(TimerUiState.MINUTES_RANGE)
        _restTimer.update { current ->
            current.copy(
                selectedHours = 0,
                selectedMinutes = clamped,
                remainingMillis = TimerUiState.durationMillis(0, clamped)
            )
        }
    }

    /** Starts the rest timer if stopped, or stops and resets it if running. */
    fun toggleRestTimer() {
        if (_restTimer.value.isRunning) {
            stopRestTimer()
        } else {
            startRestTimer()
        }
    }

    private fun startWorkoutTimer() {
        val current = _workoutTimer.value
        if (!current.canStart) return
        workoutJob?.cancel()
        workoutJob = launchCountdown(
            stateFlow = _workoutTimer,
            onFinished = { hapticFeedback.onWorkoutTimerFinished() }
        )
    }

    private fun stopWorkoutTimer() {
        workoutJob?.cancel()
        workoutJob = null
        _workoutTimer.update { current ->
            current.copy(
                remainingMillis = current.totalDurationMillis,
                isRunning = false
            )
        }
    }

    private fun startRestTimer() {
        val current = _restTimer.value
        if (!current.canStart) return
        restJob?.cancel()
        restJob = launchCountdown(
            stateFlow = _restTimer,
            onFinished = { hapticFeedback.onRestTimerFinished() }
        )
    }

    private fun stopRestTimer() {
        restJob?.cancel()
        restJob = null
        _restTimer.update { current ->
            current.copy(
                remainingMillis = current.totalDurationMillis,
                isRunning = false
            )
        }
    }

    private fun launchCountdown(
        stateFlow: MutableStateFlow<TimerUiState>,
        onFinished: () -> Unit
    ): Job {
        val totalDuration = stateFlow.value.totalDurationMillis
        val endTimeMs = elapsedRealtimeMs() + totalDuration

        stateFlow.update { current ->
            current.copy(
                remainingMillis = totalDuration,
                isRunning = true
            )
        }

        return viewModelScope.launch {
            while (true) {
                val remaining = (endTimeMs - elapsedRealtimeMs()).coerceAtLeast(0L)
                if (remaining <= 0L) {
                    stateFlow.update { current ->
                        current.copy(
                            remainingMillis = current.totalDurationMillis,
                            isRunning = false
                        )
                    }
                    onFinished()
                    break
                }

                stateFlow.update { it.copy(remainingMillis = remaining) }

                val remainder = remaining % 1000L
                val nextDelay = if (remainder == 0L) 1000L else remainder
                delay(nextDelay.milliseconds)
            }
        }
    }

    override fun onCleared() {
        workoutJob?.cancel()
        restJob?.cancel()
    }
}
