package com.fitnotesbetter.core.goal

import com.fitnotesbetter.core.equipment.Equipment
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import java.time.LocalDate

/**
 * A weight-for-reps target for one exercise, as in FitNotes' Goal table. [typeId] is kept as stored: the
 * FitNotes goal type codes are not documented, so only the weight and reps are used for progress.
 */
data class Goal(
    val id: Long,
    val exerciseId: Long,
    val typeId: Long,
    val weight: Double,
    val reps: Int,
    val unit: WeightUnit,
    val title: String? = null,
    val startDate: LocalDate? = null,
    val targetDate: LocalDate? = null,
    val sortOrder: Int = 0,
)

sealed interface GoalProgress {
    /** Reached by a set on [date], counting only sets logged on or after the goal's start date. */
    data class Achieved(val date: LocalDate) : GoalProgress

    /** Not reached yet. [fraction] is the closest set to the target, between 0 and 1. */
    data class InProgress(val fraction: Double) : GoalProgress
}

object Goals {

    /**
     * Progress for [goal] from the sets logged for its exercise. A set reaches the goal when its weight is at
     * least the target and its reps are at least the target reps. Weights are compared in the goal's unit.
     */
    fun progress(goal: Goal, sets: List<LoggedSet>): GoalProgress {
        val relevant = sets.filter { set ->
            set.exerciseId == goal.exerciseId && (goal.startDate == null || !set.date.isBefore(goal.startDate))
        }
        val reached = relevant
            .filter { it.reps >= goal.reps && weightIn(it, goal.unit) + 1e-9 >= goal.weight }
            .minByOrNull { it.date }
        if (reached != null) return GoalProgress.Achieved(reached.date)

        val best = relevant
            .filter { it.reps >= goal.reps }
            .maxOfOrNull { weightIn(it, goal.unit) }
            ?: 0.0
        val fraction = if (goal.weight <= 0.0) 0.0 else (best / goal.weight).coerceIn(0.0, 1.0)
        return GoalProgress.InProgress(fraction)
    }

    private fun weightIn(set: LoggedSet, unit: WeightUnit): Double =
        if (set.unit == unit) set.weight else {
            val kg = Equipment.toKg(set.weight, set.unit)
            if (unit == WeightUnit.KG) kg else kg / 0.45359237
        }
}
