package com.fitnotesbetter.core.workout

import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate
import kotlin.math.roundToLong

/** An earlier set that can be copied into the next one. [weight] is already in the unit it was asked for. */
data class PastSet(val weight: Double, val reps: Int)

/** The sets of one exercise on one day, in the order they were logged. */
data class PastDay(val date: LocalDate, val sets: List<PastSet>)

/**
 * Earlier sets of the exercise called [exerciseName] (ignoring case and surrounding spaces), newest day first,
 * with weights converted to [unit]. Sets without reps, such as timed ones, are left out.
 */
fun WorkoutLog.setHistory(exerciseName: String, unit: WeightUnit): List<PastDay> {
    val name = exerciseName.trim()
    val exercise = exercises.firstOrNull { it.name.trim().equals(name, ignoreCase = true) } ?: return emptyList()
    return sets.filter { it.exerciseId == exercise.id && it.reps > 0 }
        .sortedBy { it.id }
        .groupBy { it.date }
        .toList()
        .sortedByDescending { it.first }
        .map { (date, daySets) ->
            PastDay(date, daySets.map { PastSet(convert(it.weight, it.unit, unit), it.reps) })
        }
}

private fun convert(weight: Double, from: WeightUnit, to: WeightUnit): Double {
    if (from == to) return weight
    val converted = if (from == WeightUnit.LB) weight * KG_PER_LB else weight / KG_PER_LB
    return (converted * 10).roundToLong() / 10.0
}
