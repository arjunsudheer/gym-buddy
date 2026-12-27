package com.arjunsudheer.gymbuddy.workouts

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * [ViewModelProvider.Factory] that constructs [WorkoutsViewModel] backed by [WorkoutsDB].
 */
class WorkoutsViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    /**
     * Creates an instance of [modelClass] if it is assignable from [WorkoutsViewModel].
     *
     * @throws IllegalArgumentException if [modelClass] is not supported by this factory.
     */
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WorkoutsViewModel::class.java)) {
            val db = WorkoutsDB.getDatabase(context)
            // Safe because isAssignableFrom verified the requested type above.
            @Suppress("UNCHECKED_CAST")
            return WorkoutsViewModel(db.workoutDao()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
