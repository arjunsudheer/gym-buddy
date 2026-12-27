package com.arjunsudheer.gymbuddy.workouts.models

import java.util.Calendar
import java.util.Locale

/**
 * Computes canonical Sunday-anchored week keys (`"yyyy-MM-dd"`) for weekly completion resets.
 */
object WeekKey {
    /**
     * Returns the Sunday date (`"yyyy-MM-dd"`) of the calendar week containing [calendar],
     * matching the Sunday–Saturday week used by the top day selector.
     */
    fun currentWeekStart(calendar: Calendar = Calendar.getInstance()): String {
        val weekStart = (calendar.clone() as Calendar).apply {
            val sundayOffset = get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
            add(Calendar.DAY_OF_YEAR, -sundayOffset)
        }
        val year = weekStart.get(Calendar.YEAR)
        val month = weekStart.get(Calendar.MONTH) + 1
        val day = weekStart.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }
}
