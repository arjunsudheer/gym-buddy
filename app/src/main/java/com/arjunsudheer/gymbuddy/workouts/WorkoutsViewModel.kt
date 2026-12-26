package com.arjunsudheer.gymbuddy.workouts

import android.app.Application
import java.util.Calendar
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.arjunsudheer.gymbuddy.workouts.models.Exercise
import com.arjunsudheer.gymbuddy.workouts.models.RestExercise
import com.arjunsudheer.gymbuddy.workouts.models.WeightExercise
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Manages workout schedule state, dialog visibility, and CRUD operations backed by [WorkoutDao].
 *
 * UI components select days using short labels (`"Sun"`–`"Sat"`), while database rows are stored
 * under full weekday names (`"Sunday"`–`"Saturday"`).
 */
class WorkoutsViewModel(
    application: Application,
    private val workoutDao: WorkoutDao
) : AndroidViewModel(application) {

    /** Short weekday keys shown in the day selector, ordered Sunday through Saturday. */
    val daysOfWeek =
        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    private val fullDaysOfWeek =
        listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

    private val dayMapping = daysOfWeek.zip(fullDaysOfWeek).toMap()

    // Calendar.DAY_OF_WEEK is 1-based (SUNDAY = 1), so subtract 1 to index into daysOfWeek.
    private val _selectedDay = MutableStateFlow(
        daysOfWeek[Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1]
    )
    val selectedDay: StateFlow<String> = _selectedDay

    private val _workoutsByDay = MutableStateFlow<Map<String, List<WorkoutEntity>>>(emptyMap())

    /**
     * Domain exercises for the currently selected day.
     *
     * Uses [SharingStarted.Lazily] so collection starts on first subscriber and remains active
     * for the ViewModel's lifetime, keeping `.value` current for actions like [onAddRestDayRequested].
     */
    val workoutsForSelectedDay: StateFlow<List<Exercise>> = combine(
        _selectedDay,
        _workoutsByDay
    ) { selected, allWorkouts ->
        val fullDay = dayMapping[selected] ?: "Monday"
        allWorkouts[fullDay]?.map { it.toDomain() } ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _workoutToEdit = MutableStateFlow<WeightExercise?>(null)
    val workoutToEdit: StateFlow<WeightExercise?> = _workoutToEdit

    private val _isAddModalVisible = MutableStateFlow(false)
    val isAddModalVisible: StateFlow<Boolean> = _isAddModalVisible

    private val _workoutToDelete = MutableStateFlow<Exercise?>(null)
    val workoutToDelete: StateFlow<Exercise?> = _workoutToDelete

    private val _showRestDayConfirmation = MutableStateFlow(false)
    val showRestDayConfirmation: StateFlow<Boolean> = _showRestDayConfirmation

    init {
        // Combine all 7 per-day Room Flows into a single map keyed by full weekday name so
        // switching days is an instant in-memory lookup rather than restarting a DB query.
        viewModelScope.launch {
            val flows = fullDaysOfWeek.map { day ->
                workoutDao.getWorkoutsForDay(day)
            }
            combine(flows) { lists ->
                fullDaysOfWeek.zip(lists).toMap()
            }.collect { combinedMap ->
                _workoutsByDay.value = combinedMap
            }
        }
    }

    /**
     * Selects the active weekday tab using its short key (e.g., `"Mon"`).
     */
    fun selectDay(day: String) {
        _selectedDay.value = day
    }

    /**
     * Sets the [WeightExercise] currently being edited, or `null` to close edit mode.
     */
    fun setWorkoutToEdit(workout: WeightExercise?) {
        _workoutToEdit.value = workout
    }

    /**
     * Controls whether the add-exercise modal is displayed.
     */
    fun showAddModal(show: Boolean) {
        _isAddModalVisible.value = show
    }

    /**
     * Sets the exercise pending deletion confirmation, or `null` to dismiss the dialog.
     */
    fun confirmDeleteWorkout(workout: Exercise?) {
        _workoutToDelete.value = workout
    }

    /**
     * Controls visibility of the confirmation dialog shown before replacing workouts with a rest day.
     */
    fun setShowRestDayConfirmation(show: Boolean) {
        _showRestDayConfirmation.value = show
    }

    /**
     * Persists a new [WeightExercise] on the selected day and closes the add modal.
     *
     * Unparseable numeric inputs default to `0`, and negative values are clamped to `0`.
     */
    fun addWorkout(
        exerciseName: String,
        weight: String,
        sets: String,
        reps: String,
        weightUnit: String = "lbs",
        notes: String = ""
    ) {
        viewModelScope.launch {
            val fullDay = dayMapping[_selectedDay.value] ?: "Monday"
            workoutDao.insertWorkout(
                WorkoutEntity(
                    dayOfWeek = fullDay,
                    exerciseName = exerciseName,
                    weight = (weight.toIntOrNull() ?: 0).coerceAtLeast(0),
                    weightUnit = weightUnit,
                    sets = (sets.toIntOrNull() ?: 0).coerceAtLeast(0),
                    reps = (reps.toIntOrNull() ?: 0).coerceAtLeast(0),
                    notes = notes,
                    type = "WEIGHT"
                )
            )
            showAddModal(false)
        }
    }

    /**
     * Marks the selected day as a rest day immediately if it is empty, or requests confirmation
     * before clearing existing entries.
     */
    fun onAddRestDayRequested() {
        if (workoutsForSelectedDay.value.isNotEmpty()) {
            _showRestDayConfirmation.value = true
        } else {
            addRestDay()
        }
    }

    /**
     * Clears all entries on the selected day, inserts a rest-day marker, and hides the
     * confirmation dialog.
     */
    fun addRestDay() {
        viewModelScope.launch {
            val fullDay = dayMapping[_selectedDay.value] ?: "Monday"
            workoutDao.deleteAllWorkoutsForDay(fullDay)
            workoutDao.insertWorkout(
                WorkoutEntity(
                    dayOfWeek = fullDay,
                    exerciseName = "Rest Day",
                    type = "REST"
                )
            )
            _showRestDayConfirmation.value = false
        }
    }

    /**
     * Deletes [exercise] from the database and clears the pending delete confirmation state.
     */
    fun deleteWorkout(exercise: Exercise) {
        viewModelScope.launch {
            val fullDay = dayMapping[_selectedDay.value] ?: "Monday"
            // Room's @Delete matches rows solely by primary key (id), so a stub entity is sufficient.
            workoutDao.deleteWorkout(
                WorkoutEntity(
                    id = exercise.id,
                    dayOfWeek = fullDay
                )
            )
            confirmDeleteWorkout(null)
        }
    }

    /**
     * Replaces the stored row matching [exercise]'s `id` on the currently selected day.
     */
    fun updateWorkout(exercise: Exercise) {
        viewModelScope.launch {
            val fullDay = dayMapping[_selectedDay.value] ?: "Monday"
            val entity = when (exercise) {
                is WeightExercise -> WorkoutEntity(
                    id = exercise.id,
                    dayOfWeek = fullDay,
                    exerciseName = exercise.name,
                    sets = exercise.sets,
                    reps = exercise.reps,
                    weight = exercise.weight,
                    weightUnit = exercise.weightUnit,
                    notes = exercise.notes,
                    type = "WEIGHT"
                )
                is RestExercise -> WorkoutEntity(
                    id = exercise.id,
                    dayOfWeek = fullDay,
                    exerciseName = exercise.name,
                    type = "REST"
                )
            }
            // insertWorkout uses OnConflictStrategy.REPLACE, updating the existing row in place.
            workoutDao.insertWorkout(entity)
        }
    }

    private fun WorkoutEntity.toDomain(): Exercise {
        return when (type) {
            "REST" -> RestExercise(id = id)
            else -> WeightExercise(
                id = id,
                name = exerciseName,
                sets = sets,
                reps = reps,
                weight = weight,
                notes = notes,
                weightUnit = weightUnit
            )
        }
    }
}
