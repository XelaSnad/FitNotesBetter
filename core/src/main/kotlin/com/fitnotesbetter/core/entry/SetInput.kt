package com.fitnotesbetter.core.entry

/** A set the user typed in, after validation. Weight is in the unit the user picked. */
data class ValidSet(val weight: Double, val reps: Int)

/** Why a set can't be saved, one message per field. */
data class SetInputErrors(val weight: String?, val reps: String?)

/** Validates the text typed into the set entry form. No Android dependency. */
object SetInput {
    const val MAX_WEIGHT = 1000.0
    const val MAX_REPS = 1000

    /** Returns either the valid set, or the errors for each field. */
    fun validate(weightText: String, repsText: String): Pair<ValidSet?, SetInputErrors?> {
        val weight = weightText.trim().replace(',', '.').toDoubleOrNull()
        val reps = repsText.trim().toIntOrNull()

        val weightError = when {
            weightText.isBlank() -> "Enter a weight"
            weight == null || weight.isNaN() || weight.isInfinite() -> "Weight must be a number"
            weight < 0 -> "Weight can't be negative"
            weight > MAX_WEIGHT -> "Weight must be at most $MAX_WEIGHT"
            else -> null
        }
        val repsError = when {
            repsText.isBlank() -> "Enter reps"
            reps == null -> "Reps must be a whole number"
            reps < 1 -> "Reps must be at least 1"
            reps > MAX_REPS -> "Reps must be at most $MAX_REPS"
            else -> null
        }

        return if (weightError == null && repsError == null) {
            ValidSet(weight!!, reps!!) to null
        } else {
            null to SetInputErrors(weightError, repsError)
        }
    }
}
