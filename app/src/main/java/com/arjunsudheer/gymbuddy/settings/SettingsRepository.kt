package com.arjunsudheer.gymbuddy.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.arjunsudheer.gymbuddy.workouts.models.DistanceUnits
import com.arjunsudheer.gymbuddy.workouts.models.WeightUnits
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Top-level delegate ensures a single DataStore instance exists per process for "settings".
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Persistence layer for user preferences backed by Jetpack Preferences DataStore.
 */
class SettingsRepository(context: Context) {

    private val appContext = context.applicationContext

    companion object {
        private val WEIGHT_UNIT = stringPreferencesKey("weight_unit")
        private val DISTANCE_UNIT = stringPreferencesKey("distance_unit")
    }

    /** Emits the persisted default weight unit, defaulting to [WeightUnits.DEFAULT] when unset. */
    val weightUnit: Flow<String> = appContext.dataStore.data
        .map { preferences ->
            preferences[WEIGHT_UNIT] ?: WeightUnits.DEFAULT
        }

    /** Emits the persisted default distance unit, defaulting to [DistanceUnits.DEFAULT] when unset. */
    val distanceUnit: Flow<String> = appContext.dataStore.data
        .map { preferences ->
            preferences[DISTANCE_UNIT] ?: DistanceUnits.DEFAULT
        }

    /**
     * Persists [unit] as the user's default weight unit.
     *
     * @param unit Unit label to save (e.g., `"lbs"` or `"kg"`).
     */
    suspend fun setWeightUnit(unit: String) {
        appContext.dataStore.edit { preferences ->
            preferences[WEIGHT_UNIT] = unit
        }
    }

    /**
     * Persists [unit] as the user's default distance unit.
     *
     * @param unit Unit label to save (e.g., `"mi"`, `"km"`, or `"m"`).
     */
    suspend fun setDistanceUnit(unit: String) {
        appContext.dataStore.edit { preferences ->
            preferences[DISTANCE_UNIT] = unit
        }
    }
}
