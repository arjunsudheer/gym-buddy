package com.arjunsudheer.gymbuddy.workouts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arjunsudheer.gymbuddy.workouts.models.Exercise
import com.arjunsudheer.gymbuddy.workouts.models.RestExercise
import com.arjunsudheer.gymbuddy.workouts.models.WeekDay
import com.arjunsudheer.gymbuddy.workouts.models.WeightExercise
import com.arjunsudheer.gymbuddy.workouts.models.WeightUnits
import java.util.Calendar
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
    private val workoutDao: WorkoutDao
) : ViewModel() {

    /** Short weekday keys shown in the day selector, ordered Sunday through Saturday. */
    val daysOfWeek: List<String> = WeekDay.entries.map { it.shortName }

    private val _selectedDay = MutableStateFlow(
        WeekDay.fromCalendarDay(Calendar.getInstance().get(Calendar.DAY_OF_WEEK)).shortName
    )
    val selectedDay: StateFlow<String> = _selectedDay

    private val _workoutsByDay = MutableStateFlow<Map<String, List<WorkoutEntity>>>(emptyMap())

    /** Domain exercises for the currently selected day. */
    val workoutsForSelectedDay: StateFlow<List<Exercise>> = combine(
        _selectedDay,
        _workoutsByDay
    ) { selected, allWorkouts ->
        val fullDay = requireFullDayName(selected)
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
            val fullDays = WeekDay.entries.map { it.fullName }
            val flows = fullDays.map { day -> workoutDao.getWorkoutsForDay(day) }
            combine(flows) { lists ->
                fullDays.zip(lists).toMap()
            }.collect { combinedMap ->
                _workoutsByDay.value = combinedMap
            }
        }
    }

    /**
     * Selects the active weekday tab using its short key (e.g., `"Mon"`).
     *
     * @throws IllegalArgumentException if [day] is not one of [daysOfWeek].
     */
    fun selectDay(day: String) {
        requireFullDayName(day)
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
        weightUnit: String = WeightUnits.DEFAULT,
        notes: String = ""
    ) {
        viewModelScope.launch {
            val fullDay = requireFullDayName(_selectedDay.value)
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
        val fullDay = requireFullDayName(_selectedDay.value)
        // Read directly from _workoutsByDay so behavior does not depend on whether the lazy
        // workoutsForSelectedDay StateFlow currently has an active collector.
        if (_workoutsByDay.value[fullDay].orEmpty().isNotEmpty()) {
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
            val fullDay = requireFullDayName(_selectedDay.value)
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
            val fullDay = requireFullDayName(_selectedDay.value)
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
    fun updateWorkout(exercise: WeightExercise) {
        viewModelScope.launch {
            val fullDay = requireFullDayName(_selectedDay.value)
            // insertWorkout uses OnConflictStrategy.REPLACE, updating the existing row in place.
            workoutDao.insertWorkout(
                WorkoutEntity(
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
            )
        }
    }

    private fun requireFullDayName(shortDay: String): String =
        requireNotNull(WeekDay.fromShortName(shortDay)) {
            "Unknown weekday key: '$shortDay'"
        }.fullName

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
