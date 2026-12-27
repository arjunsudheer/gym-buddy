package com.arjunsudheer.gymbuddy.timers

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * [ViewModelProvider.Factory] that constructs [TimersViewModel] with [AndroidTimerHapticFeedback].
 */
class TimersViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TimersViewModel::class.java)) {
            val hapticFeedback = AndroidTimerHapticFeedback(appContext)
            @Suppress("UNCHECKED_CAST")
            return TimersViewModel(hapticFeedback) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
