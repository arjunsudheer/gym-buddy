package com.arjunsudheer.gymbuddy.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Top-level delegate ensures a single DataStore instance exists per process for "settings".
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Persistence layer for user preferences backed by Jetpack Preferences DataStore.
 */
class SettingsRepository(private val context: Context) {

    companion object {
        /** Preference key storing the default weight unit (`"lbs"` or `"kg"`). */
        val WEIGHT_UNIT = stringPreferencesKey("weight_unit")
    }

    /** Emits the persisted default weight unit, defaulting to `"lbs"` when unset. */
    val weightUnit: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[WEIGHT_UNIT] ?: "lbs"
        }

    /**
     * Persists [unit] as the user's default weight unit.
     *
     * @param unit Unit label to save (e.g., `"lbs"` or `"kg"`).
     */
    suspend fun setWeightUnit(unit: String) {
        context.dataStore.edit { preferences ->
            preferences[WEIGHT_UNIT] = unit
        }
    }
}
