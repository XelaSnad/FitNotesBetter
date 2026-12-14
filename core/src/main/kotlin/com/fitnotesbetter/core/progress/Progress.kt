package com.fitnotesbetter.core.progress

import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.model.LoggedSet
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
