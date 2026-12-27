package com.arjunsudheer.gymbuddy.workouts

import com.arjunsudheer.gymbuddy.workouts.models.CardioExercise
import com.arjunsudheer.gymbuddy.workouts.models.FlexibilityExercise
import com.arjunsudheer.gymbuddy.workouts.models.MindBodyExercise
import com.arjunsudheer.gymbuddy.workouts.models.OtherExercise
import com.arjunsudheer.gymbuddy.workouts.models.RestExercise
import com.arjunsudheer.gymbuddy.workouts.models.StrengthExercise
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutsViewModelTest {

    private val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()

    private lateinit var viewModel: WorkoutsViewModel
    private val workoutDao: WorkoutDao = mockk(relaxed = true)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        // Mock DAO returns for all days
        listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday").forEach { day ->
            every { workoutDao.getWorkoutsForDay(day) } returns flowOf(emptyList())
        }

        viewModel = WorkoutsViewModel(workoutDao)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is correct`() = runTest {
        val days = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        assertEquals(days, viewModel.daysOfWeek)

        // selectedDay depends on current time, so we just check it's one of the days
        assertTrue(days.contains(viewModel.selectedDay.value))

        assertNull(viewModel.workoutToEdit.value)
        assertEquals(false, viewModel.isAddModalVisible.value)
        assertNull(viewModel.workoutToDelete.value)
        assertEquals(false, viewModel.showRestDayConfirmation.value)
    }

    @Test
    fun `selectDay updates selectedDay`() = runTest {
        viewModel.selectDay("Mon")
        assertEquals("Mon", viewModel.selectedDay.value)

        viewModel.selectDay("Fri")
        assertEquals("Fri", viewModel.selectedDay.value)
    }

    @Test
    fun `setWorkoutToEdit accepts editable exercises and ignores RestExercise`() = runTest {
        val strength = StrengthExercise(1, "Bench", 3, 10, 60, "", "lbs")
        viewModel.setWorkoutToEdit(strength)
        assertEquals(strength, viewModel.workoutToEdit.value)

        val cardio = CardioExercise(2, "Run", durationMinutes = 30, distance = 3.1)
        viewModel.setWorkoutToEdit(cardio)
        assertEquals(cardio, viewModel.workoutToEdit.value)

        viewModel.setWorkoutToEdit(RestExercise(3))
        assertNull(viewModel.workoutToEdit.value)
    }

    @Test
    fun `showAddModal updates isAddModalVisible`() = runTest {
        viewModel.showAddModal(true)
        assertEquals(true, viewModel.isAddModalVisible.value)

        viewModel.showAddModal(false)
        assertEquals(false, viewModel.isAddModalVisible.value)
    }

    @Test
    fun `confirmDeleteWorkout updates workoutToDelete`() = runTest {
        val exercise = StrengthExercise(1, "Bench", 3, 10, 60, "")
        viewModel.confirmDeleteWorkout(exercise)
        assertEquals(exercise, viewModel.workoutToDelete.value)

        viewModel.confirmDeleteWorkout(null)
        assertNull(viewModel.workoutToDelete.value)
    }

    @Test
    fun `setShowRestDayConfirmation updates showRestDayConfirmation`() = runTest {
        viewModel.setShowRestDayConfirmation(true)
        assertEquals(true, viewModel.showRestDayConfirmation.value)

        viewModel.setShowRestDayConfirmation(false)
        assertEquals(false, viewModel.showRestDayConfirmation.value)
    }

    @Test
    fun `addWorkout calls DAO insert with STRENGTH type`() = runTest {
        viewModel.selectDay("Mon")

        viewModel.addWorkout("Squat", "100", "5", "5", "kg")

        coVerify {
            workoutDao.insertWorkout(match {
                it.exerciseName == "Squat" &&
                    it.dayOfWeek == "Monday" &&
                    it.weight == 100 &&
                    it.weightUnit == "kg" &&
                    it.sets == 5 &&
                    it.reps == 5 &&
                    it.type == "STRENGTH"
            })
        }
        assertEquals(false, viewModel.isAddModalVisible.value)
    }

    @Test
    fun `addWorkout handles malformed numeric input by using 0`() = runTest {
        viewModel.selectDay("Mon")

        viewModel.addWorkout("Squat", "abc", "", "reps")

        coVerify {
            workoutDao.insertWorkout(match {
                it.exerciseName == "Squat" &&
                    it.weight == 0 &&
                    it.sets == 0 &&
                    it.reps == 0
            })
        }
    }

    @Test
    fun `addWorkout handles negative numeric input by using 0`() = runTest {
        viewModel.selectDay("Mon")

        viewModel.addWorkout("Squat", "-50", "-1", "-5")

        coVerify {
            workoutDao.insertWorkout(match {
                it.exerciseName == "Squat" &&
                    it.weight == 0 &&
                    it.sets == 0 &&
                    it.reps == 0
            })
        }
    }

    @Test
    fun `saveExercise persists cardio flexibility mindBody and other workouts`() = runTest {
        viewModel.selectDay("Tue")
        viewModel.showAddModal(true)

        viewModel.saveExercise(CardioExercise(0, "Outdoor Run", durationMinutes = 30, distance = 5.0, distanceUnit = "km", notes = "Zone 2"))
        viewModel.saveExercise(FlexibilityExercise(0, "Pigeon Pose", durationMinutes = 10, targetArea = "Hips"))
        viewModel.saveExercise(MindBodyExercise(0, "Vinyasa Flow", durationMinutes = 45, notes = "Morning"))
        viewModel.saveExercise(OtherExercise(0, "Sauna", notes = "15 min"))

        coVerify {
            workoutDao.insertWorkout(match {
                it.type == "CARDIO" && it.exerciseName == "Outdoor Run" &&
                    it.durationMinutes == 30 && it.distance == 5.0 && it.distanceUnit == "km" && it.notes == "Zone 2"
            })
            workoutDao.insertWorkout(match {
                it.type == "FLEXIBILITY" && it.exerciseName == "Pigeon Pose" &&
                    it.durationMinutes == 10 && it.targetArea == "Hips"
            })
            workoutDao.insertWorkout(match {
                it.type == "MIND_BODY" && it.exerciseName == "Vinyasa Flow" &&
                    it.durationMinutes == 45 && it.notes == "Morning"
            })
            workoutDao.insertWorkout(match {
                it.type == "OTHER" && it.exerciseName == "Sauna" && it.notes == "15 min"
            })
        }
        assertEquals(false, viewModel.isAddModalVisible.value)
        assertNull(viewModel.workoutToEdit.value)
    }

    @Test
    fun `saveExercise clamps negative and non-finite values on cardio`() = runTest {
        viewModel.selectDay("Mon")

        viewModel.saveExercise(CardioExercise(0, "Swim", durationMinutes = -10, distance = Double.NaN, distanceUnit = "m"))

        coVerify {
            workoutDao.insertWorkout(match {
                it.type == "CARDIO" && it.durationMinutes == 0 && it.distance == 0.0
            })
        }
    }

    @Test
    fun `workoutsForSelectedDay maps all entity types including legacy WEIGHT`() = runTest {
        every { workoutDao.getWorkoutsForDay("Monday") } returns flowOf(
            listOf(
                WorkoutEntity(id = 1, dayOfWeek = "Monday", exerciseName = "Bench", sets = 3, reps = 10, weight = 135, type = "WEIGHT"),
                WorkoutEntity(id = 2, dayOfWeek = "Monday", exerciseName = "Run", durationMinutes = 25, distance = 2.5, distanceUnit = "mi", type = "CARDIO"),
                WorkoutEntity(id = 3, dayOfWeek = "Monday", exerciseName = "Hamstring Stretch", durationMinutes = 10, targetArea = "Lower Body", type = "FLEXIBILITY"),
                WorkoutEntity(id = 4, dayOfWeek = "Monday", exerciseName = "Meditation", durationMinutes = 15, type = "MIND_BODY"),
                WorkoutEntity(id = 5, dayOfWeek = "Monday", exerciseName = "Pickleball", notes = "Doubles", type = "OTHER"),
                WorkoutEntity(id = 6, dayOfWeek = "Monday", exerciseName = "Rest Day", type = "REST")
            )
        )

        viewModel = WorkoutsViewModel(workoutDao)
        viewModel.selectDay("Mon")

        val exercises = viewModel.workoutsForSelectedDay.first { it.size == 6 }
        assertTrue(exercises[0] is StrengthExercise)
        assertTrue(exercises[1] is CardioExercise)
        assertTrue(exercises[2] is FlexibilityExercise)
        assertTrue(exercises[3] is MindBodyExercise)
        assertTrue(exercises[4] is OtherExercise)
        assertTrue(exercises[5] is RestExercise)
    }

    @Test
    fun `addRestDay deletes all workouts for the day and inserts rest day`() = runTest {
        viewModel.selectDay("Tue")

        viewModel.addRestDay()

        coVerify {
            workoutDao.deleteAllWorkoutsForDay("Tuesday")
            workoutDao.insertWorkout(match {
                it.exerciseName == "Rest Day" &&
                    it.dayOfWeek == "Tuesday" &&
                    it.type == "REST"
            })
        }
        assertEquals(false, viewModel.showRestDayConfirmation.value)
    }

    @Test
    fun `deleteWorkout calls DAO delete`() = runTest {
        viewModel.selectDay("Wed")
        val exercise = StrengthExercise(10, "Deadlift", 1, 5, 140, "")

        viewModel.deleteWorkout(exercise)

        coVerify {
            workoutDao.deleteWorkout(match {
                it.id == 10 && it.dayOfWeek == "Wednesday"
            })
        }
        assertNull(viewModel.workoutToDelete.value)
    }

    @Test
    fun `updateWorkout calls DAO insert for StrengthExercise`() = runTest {
        viewModel.selectDay("Thu")
        val exercise = StrengthExercise(5, "Press", 3, 8, 40, "Hard")

        viewModel.updateWorkout(exercise)

        coVerify {
            workoutDao.insertWorkout(match {
                it.id == 5 &&
                    it.dayOfWeek == "Thursday" &&
                    it.exerciseName == "Press" &&
                    it.weight == 40 &&
                    it.sets == 3 &&
                    it.reps == 8 &&
                    it.notes == "Hard" &&
                    it.type == "STRENGTH"
            })
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `selectDay rejects unknown weekday key`() = runTest {
        viewModel.selectDay("InvalidDay")
    }

    @Test
    fun `onAddRestDayRequested shows confirmation if workouts exist without collecting lazy flow`() = runTest {
        every { workoutDao.getWorkoutsForDay("Monday") } returns flowOf(
            listOf(
                WorkoutEntity(id = 1, dayOfWeek = "Monday", exerciseName = "Bench", type = "STRENGTH")
            )
        )

        viewModel = WorkoutsViewModel(workoutDao)
        viewModel.selectDay("Mon")

        viewModel.onAddRestDayRequested()

        assertEquals(true, viewModel.showRestDayConfirmation.value)
        coVerify(exactly = 0) { workoutDao.deleteAllWorkoutsForDay(any()) }
    }

    @Test
    fun `onAddRestDayRequested adds rest day immediately if no workouts exist`() = runTest {
        viewModel.selectDay("Mon")

        viewModel.onAddRestDayRequested()

        assertEquals(false, viewModel.showRestDayConfirmation.value)
        coVerify { workoutDao.deleteAllWorkoutsForDay("Monday") }
        coVerify { workoutDao.insertWorkout(match { it.type == "REST" }) }
    }

    @Test
    fun `toggleWorkoutCompletion marks incomplete exercise complete for current week`() = runTest {
        every { workoutDao.getWorkoutsForDay("Monday") } returns flowOf(
            listOf(
                WorkoutEntity(id = 7, dayOfWeek = "Monday", exerciseName = "Squat", completedWeekStart = null)
            )
        )
        viewModel = WorkoutsViewModel(workoutDao, weekStartProvider = { "2026-12-20" })
        viewModel.selectDay("Mon")

        viewModel.toggleWorkoutCompletion(StrengthExercise(7, "Squat", 5, 5, 225, "", isCompleted = false))

        coVerify { workoutDao.updateWorkoutCompletion(7, "2026-12-20") }
    }

    @Test
    fun `toggleWorkoutCompletion marks completed exercise incomplete`() = runTest {
        every { workoutDao.getWorkoutsForDay("Monday") } returns flowOf(
            listOf(
                WorkoutEntity(id = 7, dayOfWeek = "Monday", exerciseName = "Squat", completedWeekStart = "2026-12-20")
            )
        )
        viewModel = WorkoutsViewModel(workoutDao, weekStartProvider = { "2026-12-20" })
        viewModel.selectDay("Mon")

        viewModel.toggleWorkoutCompletion(StrengthExercise(7, "Squat", 5, 5, 225, "", isCompleted = true))

        coVerify { workoutDao.updateWorkoutCompletion(7, null) }
    }

    @Test
    fun `toggleWorkoutCompletion ignores RestExercise`() = runTest {
        viewModel.selectDay("Sun")

        viewModel.toggleWorkoutCompletion(RestExercise(9))

        coVerify(exactly = 0) { workoutDao.updateWorkoutCompletion(any(), any()) }
    }

    @Test
    fun `workoutsForSelectedDay resets completion when week advances`() = runTest {
        var currentWeek = "2026-12-20"
        every { workoutDao.getWorkoutsForDay("Monday") } returns flowOf(
            listOf(
                WorkoutEntity(id = 1, dayOfWeek = "Monday", exerciseName = "Bench", type = "STRENGTH", completedWeekStart = "2026-12-20"),
                WorkoutEntity(id = 2, dayOfWeek = "Monday", exerciseName = "Run", type = "CARDIO", completedWeekStart = "2026-12-13"),
                WorkoutEntity(id = 3, dayOfWeek = "Monday", exerciseName = "Rest Day", type = "REST", completedWeekStart = "2026-12-20")
            )
        )
        viewModel = WorkoutsViewModel(workoutDao, weekStartProvider = { currentWeek })
        viewModel.selectDay("Mon")

        val week1 = viewModel.workoutsForSelectedDay.first { it.size == 3 }
        assertEquals(true, week1[0].isCompleted)
        assertEquals(false, week1[1].isCompleted)
        assertEquals(false, week1[2].isCompleted)

        currentWeek = "2026-12-27"
        viewModel.refreshCurrentWeek()

        val week2 = viewModel.workoutsForSelectedDay.first { it.size == 3 && !it[0].isCompleted }
        assertEquals(false, week2[0].isCompleted)
        assertEquals(false, week2[1].isCompleted)
    }

    @Test
    fun `toggleWorkoutCompletion on stale previous-week card marks it complete for new week`() = runTest {
        var currentWeek = "2026-12-20"
        every { workoutDao.getWorkoutsForDay("Monday") } returns flowOf(
            listOf(
                WorkoutEntity(id = 4, dayOfWeek = "Monday", exerciseName = "Rows", type = "STRENGTH", completedWeekStart = "2026-12-20")
            )
        )
        viewModel = WorkoutsViewModel(workoutDao, weekStartProvider = { currentWeek })
        viewModel.selectDay("Mon")

        currentWeek = "2026-12-27"
        viewModel.toggleWorkoutCompletion(StrengthExercise(4, "Rows", 3, 10, 135, "", isCompleted = true))

        coVerify { workoutDao.updateWorkoutCompletion(4, "2026-12-27") }
    }

    @Test
    fun `saveExercise and updateWorkout preserve existing completedWeekStart`() = runTest {
        every { workoutDao.getWorkoutsForDay("Thursday") } returns flowOf(
            listOf(
                WorkoutEntity(id = 5, dayOfWeek = "Thursday", exerciseName = "Press", type = "STRENGTH", completedWeekStart = "2026-12-20")
            )
        )
        viewModel = WorkoutsViewModel(workoutDao, weekStartProvider = { "2026-12-20" })
        viewModel.selectDay("Thu")

        val edited = StrengthExercise(5, "OHP", 4, 8, 95, "PR", isCompleted = false)
        viewModel.saveExercise(edited)
        viewModel.updateWorkout(edited)

        coVerify(exactly = 2) {
            workoutDao.insertWorkout(match {
                it.id == 5 &&
                    it.exerciseName == "OHP" &&
                    it.completedWeekStart == "2026-12-20"
            })
        }
    }
}
