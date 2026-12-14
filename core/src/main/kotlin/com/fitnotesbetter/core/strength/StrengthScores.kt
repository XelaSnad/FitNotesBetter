package com.fitnotesbetter.core.strength

import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.equipment.Equipment
import com.fitnotesbetter.core.model.BodyWeightEntry
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit

/**
 * Strength for one exercise: the best estimated one-rep max (Epley, in kg), and that as a multiple of body weight
 * when a body weight is known. [bodyWeightRatio] is null when there is no body weight entry.
 *
 * This is our own definition. FitNotes' exact strength score formula is not in the app strings we have checked.
 */
data class StrengthScore(
    val exerciseId: Long,
    val bestOneRmKg: Double,
    val bodyWeightRatio: Double?,
)

object StrengthScores {

    /**
     * One score per exercise that has a completed-or-logged set with weight above zero. Uses the latest body weight
     * entry on or before the set date, falling back to the latest entry overall when no earlier one exists.
     * Sets are compared in kg.
     */
    fun forExercises(sets: List<LoggedSet>, bodyWeights: List<BodyWeightEntry>): List<StrengthScore> {
        val sorted = bodyWeights.sortedBy { it.date }
        return sets
            .filter { it.weight > 0 && it.reps > 0 }
            .groupBy { it.exerciseId }
            .map { (exerciseId, exerciseSets) ->
                val best = exerciseSets.maxBy { oneRmKg(it) }
                val bodyKg = bodyWeightKgOn(best.date, sorted)
                val oneRm = oneRmKg(best)
                StrengthScore(exerciseId, oneRm, bodyKg?.let { oneRm / it })
            }
            .sortedByDescending { it.bestOneRmKg }
    }

    private fun oneRmKg(set: LoggedSet): Double =
        WorkoutAnalysis.estimatedOneRepMax(Equipment.toKg(set.weight, set.unit), set.reps)

    /** Body weight in kg from the latest entry on or before [date], or the earliest entry if none is before it. */
    private fun bodyWeightKgOn(date: java.time.LocalDate, sortedEntries: List<BodyWeightEntry>): Double? {
        if (sortedEntries.isEmpty()) return null
        val entry = sortedEntries.lastOrNull { !it.date.isAfter(date) } ?: sortedEntries.first()
        return entry.weight
    }
}
