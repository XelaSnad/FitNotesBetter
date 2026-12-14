package com.fitnotesbetter.core.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CalendarMonthTest {

    @Test
    fun gridStartsOnTheFirstWeekdayAndIsWholeWeeks() {
        val month = YearMonth.of(2026, 12)
        for (start in DayOfWeek.entries) {
            val cells = CalendarMonth.build(month, emptySet(), start)
            assertEquals(0, cells.size % 7)
            val firstReal = cells.indexOfFirst { it.date != null }
            assertEquals(month.atDay(1), cells[firstReal].date)
            assertEquals(month.atDay(1).dayOfWeek, cells[firstReal].date!!.dayOfWeek)
            // The first real day sits in the column of its weekday, counted from [start].
            assertEquals((month.atDay(1).dayOfWeek.value - start.value + 7) % 7, firstReal % 7)
            assertEquals(31, cells.count { it.date != null })
        }
    }

    @Test
    fun marksDaysWithWorkouts() {
        val workouts = setOf(LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 14))
        val cells = CalendarMonth.build(YearMonth.of(2026, 12), workouts)
        assertEquals(setOf(3, 14), cells.filter { it.hasWorkout }.map { it.date!!.dayOfMonth }.toSet())
        assertTrue(cells.none { it.date == null && it.hasWorkout })
    }
}
