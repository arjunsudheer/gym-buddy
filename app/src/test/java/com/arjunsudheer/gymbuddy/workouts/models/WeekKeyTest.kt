package com.arjunsudheer.gymbuddy.workouts.models

import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class WeekKeyTest {

    private fun calendarOf(year: Int, monthOneBased: Int, day: Int): Calendar =
        Calendar.getInstance().apply {
            clear()
            set(year, monthOneBased - 1, day, 12, 0, 0)
        }

    @Test
    fun `same week Sunday through Saturday return the same Sunday key`() {
        val sunday = WeekKey.currentWeekStart(calendarOf(2026, 12, 20))
        val monday = WeekKey.currentWeekStart(calendarOf(2026, 12, 21))
        val wednesday = WeekKey.currentWeekStart(calendarOf(2026, 12, 23))
        val saturday = WeekKey.currentWeekStart(calendarOf(2026, 12, 26))

        assertEquals("2026-12-20", sunday)
        assertEquals(sunday, monday)
        assertEquals(sunday, wednesday)
        assertEquals(sunday, saturday)
    }

    @Test
    fun `following Sunday produces a new week key`() {
        val saturday = WeekKey.currentWeekStart(calendarOf(2026, 12, 26))
        val nextSunday = WeekKey.currentWeekStart(calendarOf(2026, 12, 27))

        assertEquals("2026-12-20", saturday)
        assertEquals("2026-12-27", nextSunday)
        assertNotEquals(saturday, nextSunday)
    }

    @Test
    fun `week key stays anchored across year boundary`() {
        assertEquals("2026-12-27", WeekKey.currentWeekStart(calendarOf(2026, 12, 31)))
        assertEquals("2026-12-27", WeekKey.currentWeekStart(calendarOf(2027, 1, 1)))
        assertEquals("2026-12-27", WeekKey.currentWeekStart(calendarOf(2027, 1, 2)))
        assertEquals("2027-01-03", WeekKey.currentWeekStart(calendarOf(2027, 1, 3)))
    }
}
