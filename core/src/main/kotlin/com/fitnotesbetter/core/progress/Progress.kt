package com.fitnotesbetter.core.progress

import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.model.LoggedSet
import java.time.DayOfWeek
import java.time.LocalDate

/** One point on a progress graph. */
data class SeriesPoint(val date: LocalDate, val value: Double)

/** Progress over time and rep-max calculations for one exercise. No Android dependency. */
object Progress {

    /** Heaviest weight lifted each day for [exerciseId], oldest first. */
    fun maxWeightByDate(sets: List<LoggedSet>, exerciseId: Long): List<SeriesPoint> =
        sets.filter { it.exerciseId == exerciseId }
            .groupBy { it.date }
            .map { (date, list) -> SeriesPoint(date, list.maxOf { it.weight }) }
            .sortedBy { it.date }

    /** Best estimated one-rep max each day for [exerciseId], oldest first. */
    fun estimatedOneRmByDate(sets: List<LoggedSet>, exerciseId: Long): List<SeriesPoint> =
        sets.filter { it.exerciseId == exerciseId }
            .groupBy { it.date }
            .map { (date, list) ->
                SeriesPoint(date, list.maxOf { WorkoutAnalysis.estimatedOneRepMax(it.weight, it.reps) })
            }
            .sortedBy { it.date }

    /**
     * Weekly volume (weight x reps) for the exercises in [categoryId], over the [weeks] weeks ending with the week
     * containing [today]. Weeks start on Monday. Weeks with no sets count as 0. Oldest first.
     */
    fun weeklyVolumeForCategory(
        log: com.fitnotesbetter.core.model.WorkoutLog,
        categoryId: Long,
        today: LocalDate,
        weeks: Int,
    ): List<SeriesPoint> {
        require(weeks >= 1) { "weeks must be at least 1" }
        val exerciseIds = log.exercises.filter { it.categoryId == categoryId }.map { it.id }.toSet()
        val thisWeek = today.with(DayOfWeek.MONDAY).let { if (it.isAfter(today)) it.minusWeeks(1) else it }
        val firstWeek = thisWeek.minusWeeks(weeks.toLong() - 1)
        val volumeByWeek = log.sets
            .filter { it.exerciseId in exerciseIds }
            .groupBy { it.date.with(DayOfWeek.MONDAY) }
            .mapValues { (_, list) -> list.sumOf { it.weight * it.reps } }
        return (0 until weeks).map { i ->
            val start = firstWeek.plusWeeks(i.toLong())
            SeriesPoint(start, volumeByWeek[start] ?: 0.0)
        }
    }

    /**
     * Rep-max grid: for each rep count in [repCounts], the heaviest weight lifted for at least that many reps.
     * Missing entries mean no set reached that many reps.
     */
    fun repMaxGrid(sets: List<LoggedSet>, exerciseId: Long, repCounts: List<Int>): Map<Int, Double> {
        val relevant = sets.filter { it.exerciseId == exerciseId }
        return repCounts.mapNotNull { target ->
            relevant.filter { it.reps >= target }.maxOfOrNull { it.weight }?.let { target to it }
        }.toMap()
    }
}
