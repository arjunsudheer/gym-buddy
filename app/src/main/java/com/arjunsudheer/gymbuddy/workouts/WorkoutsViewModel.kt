package com.arjunsudheer.gymbuddy.workouts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arjunsudheer.gymbuddy.workouts.models.CardioExercise
import com.arjunsudheer.gymbuddy.workouts.models.Exercise
import com.arjunsudheer.gymbuddy.workouts.models.FlexibilityExercise
import com.arjunsudheer.gymbuddy.workouts.models.MindBodyExercise
import com.arjunsudheer.gymbuddy.workouts.models.OtherExercise
import com.arjunsudheer.gymbuddy.workouts.models.RestExercise
import com.arjunsudheer.gymbuddy.workouts.models.StrengthExercise
import com.arjunsudheer.gymbuddy.workouts.models.WeekDay
import com.arjunsudheer.gymbuddy.workouts.models.WeekKey
import com.arjunsudheer.gymbuddy.workouts.models.WeightUnits
import com.arjunsudheer.gymbuddy.workouts.models.WorkoutType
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
    private val workoutDao: WorkoutDao,
    private val weekStartProvider: () -> String = { WeekKey.currentWeekStart() }
) : ViewModel() {

    /** Short weekday keys shown in the day selector, ordered Sunday through Saturday. */
    val daysOfWeek: List<String> = WeekDay.entries.map { it.shortName }

    private val _selectedDay = MutableStateFlow(
        WeekDay.fromCalendarDay(Calendar.getInstance().get(Calendar.DAY_OF_WEEK)).shortName
    )
    val selectedDay: StateFlow<String> = _selectedDay

    private val _workoutsByDay = MutableStateFlow<Map<String, List<WorkoutEntity>>>(emptyMap())

    private val _currentWeekStart = MutableStateFlow(weekStartProvider())

    /** Domain exercises for the currently selected day. */
    val workoutsForSelectedDay: StateFlow<List<Exercise>> = combine(
        _selectedDay,
        _workoutsByDay,
        _currentWeekStart
    ) { selected, allWorkouts, weekStart ->
        val fullDay = requireFullDayName(selected)
        allWorkouts[fullDay]?.map { it.toDomain(weekStart) } ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _workoutToEdit = MutableStateFlow<Exercise?>(null)
    val workoutToEdit: StateFlow<Exercise?> = _workoutToEdit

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
     * Sets the editable [Exercise] currently being edited, or `null` to close edit mode.
     *
     * [RestExercise] entries are ignored because rest days have no editable fields.
     */
    fun setWorkoutToEdit(workout: Exercise?) {
        _workoutToEdit.value = workout?.takeUnless { it is RestExercise }
    }

    /**
     * Controls whether the add-workout modal is displayed.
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
     * Inserts a new [Exercise] or updates an existing row (when `exercise.id > 0`) on the
     * currently selected day, closing the add/edit modal.
     */
    fun saveExercise(exercise: Exercise) {
        if (exercise is RestExercise) {
            onAddRestDayRequested()
            showAddModal(false)
            return
        }
        viewModelScope.launch {
            val fullDay = requireFullDayName(_selectedDay.value)
            val completedWeekStart = existingCompletedWeekStart(fullDay, exercise.id)
            workoutDao.insertWorkout(exercise.toEntity(fullDay, completedWeekStart))
            showAddModal(false)
            setWorkoutToEdit(null)
        }
    }

    /**
     * Re-evaluates the active repeat week key so cards reset after Sunday midnight rolls over.
     */
    fun refreshCurrentWeek() {
        _currentWeekStart.value = weekStartProvider()
    }

    /**
     * Toggles [exercise]'s completion status for the current Sunday–Saturday week.
     *
     * [RestExercise] entries are ignored because rest days cannot be marked complete.
     */
    fun toggleWorkoutCompletion(exercise: Exercise) {
        if (exercise is RestExercise) return
        viewModelScope.launch {
            val fullDay = requireFullDayName(_selectedDay.value)
            val weekStart = weekStartProvider()
            _currentWeekStart.value = weekStart

            val existing = _workoutsByDay.value[fullDay]?.firstOrNull { it.id == exercise.id }
            val currentlyCompleted = if (existing != null) {
                existing.completedWeekStart == weekStart
            } else {
                exercise.isCompleted
            }
            val newCompletedWeekStart = if (currentlyCompleted) null else weekStart
            workoutDao.updateWorkoutCompletion(
                id = exercise.id,
                completedWeekStart = newCompletedWeekStart
            )
        }
    }

    /**
     * Persists a new [StrengthExercise] on the selected day and closes the add modal.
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
        saveExercise(
            StrengthExercise(
                id = 0,
                name = exerciseName,
                weight = (weight.toIntOrNull() ?: 0).coerceAtLeast(0),
                weightUnit = weightUnit,
                sets = (sets.toIntOrNull() ?: 0).coerceAtLeast(0),
                reps = (reps.toIntOrNull() ?: 0).coerceAtLeast(0),
                notes = notes
            )
        )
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
                    type = WorkoutType.REST.dbKey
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
    fun updateWorkout(exercise: Exercise) {
        if (exercise is RestExercise) return
        viewModelScope.launch {
            val fullDay = requireFullDayName(_selectedDay.value)
            val completedWeekStart = existingCompletedWeekStart(fullDay, exercise.id)
            // insertWorkout uses OnConflictStrategy.REPLACE, updating the existing row in place.
            workoutDao.insertWorkout(exercise.toEntity(fullDay, completedWeekStart))
        }
    }

    private fun existingCompletedWeekStart(fullDay: String, id: Int): String? {
        if (id <= 0) return null
        return _workoutsByDay.value[fullDay]?.firstOrNull { it.id == id }?.completedWeekStart
    }

    private fun requireFullDayName(shortDay: String): String =
        requireNotNull(WeekDay.fromShortName(shortDay)) {
            "Unknown weekday key: '$shortDay'"
        }.fullName

    private fun Exercise.toEntity(fullDay: String, completedWeekStart: String? = null): WorkoutEntity = when (this) {
        is StrengthExercise -> WorkoutEntity(
            id = id,
            dayOfWeek = fullDay,
            exerciseName = name,
            sets = sets.coerceAtLeast(0),
            reps = reps.coerceAtLeast(0),
            weight = weight.coerceAtLeast(0),
            weightUnit = weightUnit,
            notes = notes,
            type = WorkoutType.STRENGTH.dbKey,
            completedWeekStart = completedWeekStart
        )
        is CardioExercise -> WorkoutEntity(
            id = id,
            dayOfWeek = fullDay,
            exerciseName = name,
            durationMinutes = durationMinutes.coerceAtLeast(0),
            distance = distance.takeIf { it.isFinite() }?.coerceAtLeast(0.0) ?: 0.0,
            distanceUnit = distanceUnit,
            notes = notes,
            type = WorkoutType.CARDIO.dbKey,
            completedWeekStart = completedWeekStart
        )
        is FlexibilityExercise -> WorkoutEntity(
            id = id,
            dayOfWeek = fullDay,
            exerciseName = name,
            durationMinutes = durationMinutes.coerceAtLeast(0),
            targetArea = targetArea,
            notes = notes,
            type = WorkoutType.FLEXIBILITY.dbKey,
            completedWeekStart = completedWeekStart
        )
        is MindBodyExercise -> WorkoutEntity(
            id = id,
            dayOfWeek = fullDay,
            exerciseName = name,
            durationMinutes = durationMinutes.coerceAtLeast(0),
            notes = notes,
            type = WorkoutType.MIND_BODY.dbKey,
            completedWeekStart = completedWeekStart
        )
        is OtherExercise -> WorkoutEntity(
            id = id,
            dayOfWeek = fullDay,
            exerciseName = name,
            notes = notes,
            type = WorkoutType.OTHER.dbKey,
            completedWeekStart = completedWeekStart
        )
        is RestExercise -> WorkoutEntity(
            id = id,
            dayOfWeek = fullDay,
            exerciseName = name,
            type = WorkoutType.REST.dbKey
        )
    }

    private fun WorkoutEntity.toDomain(currentWeekStart: String): Exercise {
        val completedThisWeek = completedWeekStart != null && completedWeekStart == currentWeekStart
        return when (WorkoutType.fromDbKey(type)) {
            WorkoutType.REST -> RestExercise(id = id)
            WorkoutType.CARDIO -> CardioExercise(
                id = id,
                name = exerciseName,
                durationMinutes = durationMinutes,
                distance = distance,
                distanceUnit = distanceUnit,
                notes = notes,
                isCompleted = completedThisWeek
            )
            WorkoutType.FLEXIBILITY -> FlexibilityExercise(
                id = id,
                name = exerciseName,
                durationMinutes = durationMinutes,
                targetArea = targetArea,
                notes = notes,
                isCompleted = completedThisWeek
            )
            WorkoutType.MIND_BODY -> MindBodyExercise(
                id = id,
                name = exerciseName,
                durationMinutes = durationMinutes,
                notes = notes,
                isCompleted = completedThisWeek
            )
            WorkoutType.OTHER -> OtherExercise(
                id = id,
                name = exerciseName,
                notes = notes,
                isCompleted = completedThisWeek
            )
            WorkoutType.STRENGTH -> StrengthExercise(
                id = id,
                name = exerciseName,
                sets = sets,
                reps = reps,
                weight = weight,
                notes = notes,
                weightUnit = weightUnit,
                isCompleted = completedThisWeek
            )
        }
    }
}
