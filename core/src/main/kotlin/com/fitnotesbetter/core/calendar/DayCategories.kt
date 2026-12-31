package com.fitnotesbetter.core.calendar

import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate

/** Which muscle group a day was mostly about, for colouring the calendar. */
object DayCategories {

    /**
     * For every date with sets, the id of the category with the most sets logged that day. A tie goes to the
     * category that was logged first. Sets whose exercise is unknown count under id 0.
     */
    fun dominantByDate(log: WorkoutLog): Map<LocalDate, Long> {
        val categoryOf = log.exercises.associate { it.id to it.categoryId }
        return log.sets.groupBy { it.date }.mapValues { (_, sets) ->
            // groupingBy keeps first-logged order and maxByOrNull keeps the first of equal counts.
            sets.groupingBy { categoryOf[it.exerciseId] ?: 0L }.eachCount().maxByOrNull { it.value }!!.key
        }
    }
}
