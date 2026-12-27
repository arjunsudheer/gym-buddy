package com.arjunsudheer.gymbuddy.workouts.models

import java.util.Calendar

/**
 * Canonical weekday metadata mapping short UI keys, full database keys, and [Calendar] constants.
 */
enum class WeekDay(
    val shortName: String,
    val fullName: String,
    val calendarDay: Int
) {
    SUNDAY("Sun", "Sunday", Calendar.SUNDAY),
    MONDAY("Mon", "Monday", Calendar.MONDAY),
    TUESDAY("Tue", "Tuesday", Calendar.TUESDAY),
    WEDNESDAY("Wed", "Wednesday", Calendar.WEDNESDAY),
    THURSDAY("Thu", "Thursday", Calendar.THURSDAY),
    FRIDAY("Fri", "Friday", Calendar.FRIDAY),
    SATURDAY("Sat", "Saturday", Calendar.SATURDAY);

    companion object {
        /**
         * Looks up a [WeekDay] by its short UI label (e.g., `"Mon"`), or returns `null` if unknown.
         */
        fun fromShortName(shortName: String): WeekDay? = entries.firstOrNull { it.shortName == shortName }

        /**
         * Looks up a [WeekDay] by its [Calendar.DAY_OF_WEEK] value.
         */
        fun fromCalendarDay(calendarDay: Int): WeekDay =
            requireNotNull(entries.firstOrNull { it.calendarDay == calendarDay }) {
                "Unsupported Calendar.DAY_OF_WEEK value: $calendarDay"
            }
    }
}
