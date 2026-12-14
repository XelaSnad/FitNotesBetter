package com.fitnotesbetter.core.analysis

import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate
import kotlin.math.roundToInt

/** Pure calculations over logged sets. No Android dependency, so they are unit tested on the JVM. */
object WorkoutAnalysis {

    /** Estimated one-rep max with the Epley formula. A single rep is its own 1RM. */
    fun estimatedOneRepMax(weight: Double, reps: Int): Double =
        if (reps <= 1) weight else weight * (1.0 + reps / 30.0)

    /** The heaviest set for an exercise, with its date and estimated 1RM. */
    data class PersonalRecord(
        val exerciseId: Long,
        val weight: Double,
        val reps: Int,
        val date: LocalDate,
        val estimatedOneRepMax: Double,
    )

    /**
     * Best set per exercise: highest weight, ties broken by more reps, then by the earliest date.
     * Only completed sets count when [completedOnly] is true.
     */
    fun personalRecords(sets: List<LoggedSet>, completedOnly: Boolean = false): Map<Long, PersonalRecord> {
        val candidates = if (completedOnly) sets.filter { it.isComplete } else sets
        return candidates
            .groupBy { it.exerciseId }
            .mapValues { (exerciseId, list) ->
                val best = list.sortedWith(
                    compareByDescending<LoggedSet> { it.weight }
                        .thenByDescending { it.reps }
                        .thenBy { it.date },
                ).first()
                PersonalRecord(
                    exerciseId = exerciseId,
                    weight = best.weight,
                    reps = best.reps,
                    date = best.date,
                    estimatedOneRepMax = estimatedOneRepMax(best.weight, best.reps),
                )
            }
    }

    /** Sum of weight x reps per category, for sets within [from]..[to] inclusive. */
    fun volumeByCategory(log: WorkoutLog, from: LocalDate, to: LocalDate): Map<Long, Double> {
        val categoryOf = log.exercises.associate { it.id to it.categoryId }
        return log.sets
            .filter { !it.date.isBefore(from) && !it.date.isAfter(to) }
            .groupBy { categoryOf[it.exerciseId] ?: -1L }
            .mapValues { (_, list) -> list.sumOf { it.weight * it.reps } }
    }

    /** Sets grouped by date, newest date first. Within a day, sets keep their logged order. */
    fun workoutsByDate(log: WorkoutLog): List<Pair<LocalDate, List<LoggedSet>>> =
        log.sets
            .sortedBy { it.id }
            .groupBy { it.date }
            .toList()
            .sortedByDescending { it.first }

    /** Rounds a weight for display in its unit, to one decimal place at most. */
    fun formatWeight(weight: Double): String {
        val rounded = (weight * 10).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toLong().toString() else rounded.toString()
    }
}
