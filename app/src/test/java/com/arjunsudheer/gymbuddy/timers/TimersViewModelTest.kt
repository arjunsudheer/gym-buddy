package com.arjunsudheer.gymbuddy.timers

import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class TimersViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)
    private lateinit var hapticFeedback: TimerHapticFeedback
    private lateinit var viewModel: TimersViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        hapticFeedback = mockk(relaxed = true)
        viewModel = TimersViewModel(
            hapticFeedback = hapticFeedback,
            elapsedRealtimeMs = { testScope.testScheduler.currentTime }
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `workout hours and minutes are clamped to valid ranges`() {
        viewModel.setWorkoutHours(15)
        assertEquals(9, viewModel.workoutTimer.value.selectedHours)

        viewModel.setWorkoutHours(-3)
        assertEquals(0, viewModel.workoutTimer.value.selectedHours)

        viewModel.setWorkoutMinutes(75)
        assertEquals(59, viewModel.workoutTimer.value.selectedMinutes)

        viewModel.setWorkoutMinutes(-5)
        assertEquals(0, viewModel.workoutTimer.value.selectedMinutes)
    }

    @Test
    fun `rest minutes are clamped to 0 to 59 with no hours`() {
        viewModel.setRestMinutes(120)
        assertEquals(59, viewModel.restTimer.value.selectedMinutes)
        assertEquals(0, viewModel.restTimer.value.selectedHours)

        viewModel.setRestMinutes(-1)
        assertEquals(0, viewModel.restTimer.value.selectedMinutes)
        assertEquals(0, viewModel.restTimer.value.selectedHours)
    }

    @Test
    fun `cannot start timer when duration is zero`() {
        viewModel.setWorkoutHours(0)
        viewModel.setWorkoutMinutes(0)
        viewModel.toggleWorkoutTimer()
        assertFalse(viewModel.workoutTimer.value.isRunning)

        viewModel.setRestMinutes(0)
        viewModel.toggleRestTimer()
        assertFalse(viewModel.restTimer.value.isRunning)
    }

    @Test
    fun `rest timer counts down and triggers single haptic feedback on completion`() = testScope.runTest {
        viewModel.setRestMinutes(1)
        viewModel.toggleRestTimer()
        runCurrent()

        assertTrue(viewModel.restTimer.value.isRunning)
        assertEquals("01:00", viewModel.restTimer.value.formattedTime(includeHours = false))

        advanceTimeBy(30.seconds)
        runCurrent()
        assertEquals("00:30", viewModel.restTimer.value.formattedTime(includeHours = false))
        verify(exactly = 0) { hapticFeedback.onRestTimerFinished() }

        advanceTimeBy(30.seconds)
        runCurrent()
        assertFalse(viewModel.restTimer.value.isRunning)
        assertEquals(60_000L, viewModel.restTimer.value.remainingMillis)
        verify(exactly = 1) { hapticFeedback.onRestTimerFinished() }
        verify(exactly = 0) { hapticFeedback.onWorkoutTimerFinished() }
    }

    @Test
    fun `workout timer counts down and triggers workout haptic feedback on completion`() = testScope.runTest {
        viewModel.setWorkoutHours(0)
        viewModel.setWorkoutMinutes(2)
        viewModel.toggleWorkoutTimer()
        runCurrent()

        assertTrue(viewModel.workoutTimer.value.isRunning)
        assertEquals("00:02:00", viewModel.workoutTimer.value.formattedTime(includeHours = true))

        advanceTimeBy(60.seconds)
        runCurrent()
        assertEquals("00:01:00", viewModel.workoutTimer.value.formattedTime(includeHours = true))
        verify(exactly = 0) { hapticFeedback.onWorkoutTimerFinished() }

        advanceTimeBy(60.seconds)
        runCurrent()
        assertFalse(viewModel.workoutTimer.value.isRunning)
        assertEquals(120_000L, viewModel.workoutTimer.value.remainingMillis)
        verify(exactly = 1) { hapticFeedback.onWorkoutTimerFinished() }
        verify(exactly = 0) { hapticFeedback.onRestTimerFinished() }
    }

    @Test
    fun `stopping a running timer resets remaining time without triggering haptics`() = testScope.runTest {
        viewModel.setRestMinutes(2)
        viewModel.toggleRestTimer()
        runCurrent()

        advanceTimeBy(15.seconds)
        runCurrent()
        assertEquals("01:45", viewModel.restTimer.value.formattedTime(includeHours = false))

        viewModel.toggleRestTimer()
        assertFalse(viewModel.restTimer.value.isRunning)
        assertEquals(120_000L, viewModel.restTimer.value.remainingMillis)
        verify(exactly = 0) { hapticFeedback.onRestTimerFinished() }
    }

    @Test
    fun `duration edits are ignored while timer is running`() = testScope.runTest {
        viewModel.setWorkoutHours(1)
        viewModel.setWorkoutMinutes(30)
        viewModel.toggleWorkoutTimer()
        runCurrent()

        viewModel.setWorkoutHours(4)
        viewModel.setWorkoutMinutes(45)
        assertEquals(1, viewModel.workoutTimer.value.selectedHours)
        assertEquals(30, viewModel.workoutTimer.value.selectedMinutes)

        viewModel.toggleWorkoutTimer()
    }
}
