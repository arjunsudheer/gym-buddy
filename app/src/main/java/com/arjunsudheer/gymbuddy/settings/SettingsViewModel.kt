package com.arjunsudheer.gymbuddy.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arjunsudheer.gymbuddy.workouts.models.WeightUnits
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel exposing app-wide user settings and actions to persist updates.
 */
class SettingsViewModel(
    private val repository: SettingsRepository
) : ViewModel() {

    /**
     * Current default weight unit (`"lbs"` or `"kg"`).
     *
     * Uses a 5-second stop timeout so brief lifecycle restarts (e.g., configuration changes)
     * do not cancel and restart the upstream DataStore flow.
     */
    val weightUnit: StateFlow<String> = repository.weightUnit
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = WeightUnits.DEFAULT
        )

    /**
     * Updates the persisted default weight unit asynchronously.
     *
     * @param unit Unit label to store (e.g., `"lbs"` or `"kg"`).
     */
    fun setWeightUnit(unit: String) {
        viewModelScope.launch {
            repository.setWeightUnit(unit)
        }
    }
}
