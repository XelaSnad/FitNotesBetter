package com.fitnotesbetter.core.goal

import com.fitnotesbetter.core.entry.SetInput

/** Why a goal can't be saved. Null means that field is fine. */
data class GoalInputErrors(val exercise: String?, val weight: String?, val reps: String?)

/** Validates the text typed into the goal form. Weight must be above zero and reps at least 1. */
object GoalInput {

    const val MAX_TITLE = 80

    fun validateWeightAndReps(weightText: String, repsText: String): Triple<Double?, Int?, GoalInputErrors?> {
        val (valid, errors) = SetInput.validate(weightText, repsText)
        val weightError = when {
            valid == null && errors?.weight != null -> errors.weight
            valid != null && valid.weight <= 0.0 -> "Goal weight must be above 0"
            else -> null
        }
        val repsError = errors?.reps
        if (valid != null && weightError == null) {
            return Triple(valid.weight, valid.reps, null)
        }
        return Triple(null, null, GoalInputErrors(null, weightError ?: errors?.weight, repsError))
    }

    /** The exercise whose name matches [text] ignoring case, or null. Names are compared trimmed. */
    fun findExerciseId(text: String, exerciseNames: Map<Long, String>): Long? {
        val wanted = text.trim()
        if (wanted.isEmpty()) return null
        return exerciseNames.entries.firstOrNull { it.value.equals(wanted, ignoreCase = true) }?.key
    }
}
