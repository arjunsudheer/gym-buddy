package com.arjunsudheer.gymbuddy.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * [ViewModelProvider.Factory] that constructs [SettingsViewModel] with a [SettingsRepository].
 */
class SettingsViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    /**
     * Creates an instance of [modelClass] if it is assignable from [SettingsViewModel].
     *
     * @throws IllegalArgumentException if [modelClass] is not supported by this factory.
     */
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            val repository = SettingsRepository(context)
            // Safe because isAssignableFrom verified the requested type above.
            @Suppress("UNCHECKED_CAST")
            return SettingsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
