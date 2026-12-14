package com.fitnotesbetter.core.calendar

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/** One square in the month grid. [date] is null for the blank squares before the 1st. */
data class CalendarCell(val date: LocalDate?, val hasWorkout: Boolean)

/** Builds month grids for the calendar screen. No Android dependency. */
object CalendarMonth {

    /**
     * Cells for [month], starting on [firstDayOfWeek], padded with blanks so the 1st falls under the right column.
     * The result is a multiple of 7 long.
     */
    fun build(month: YearMonth, workoutDates: Set<LocalDate>, firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY): List<CalendarCell> {
        val first = month.atDay(1)
        val leading = (first.dayOfWeek.value - firstDayOfWeek.value + 7) % 7
        val days = (1..month.lengthOfMonth()).map { day ->
            val date = month.atDay(day)
            CalendarCell(date, hasWorkout = date in workoutDates)
        }
        val blanks = List(leading) { CalendarCell(null, hasWorkout = false) }
        val trailing = (7 - (blanks.size + days.size) % 7) % 7
        return blanks + days + List(trailing) { CalendarCell(null, hasWorkout = false) }
    }
}
