package com.fitnotesbetter.core.entry

import com.fitnotesbetter.core.model.ExerciseType

/** A set for any exercise type. Fields the type doesn't log are 0. */
data class TypedSet(val weight: Double, val reps: Int, val distance: Double, val durationSeconds: Int)

/** Why a set can't be saved, one message per field. Null means that field is fine or not used. */
data class TypedSetErrors(val weight: String?, val reps: String?, val distance: String?, val duration: String?)

/**
 * Validates set entry for each [ExerciseType]. Only the fields the type uses are checked. A duration can be typed
 * as m:ss, h:mm:ss, or a plain number of minutes.
 */
object TypedSetInput {

    fun validate(
        type: ExerciseType,
        weightText: String,
        repsText: String,
        distanceText: String,
        durationText: String,
    ): Pair<TypedSet?, TypedSetErrors?> {
        var weightError: String? = null
        var repsError: String? = null
        var distanceError: String? = null
        var durationError: String? = null
        var weight = 0.0
        var reps = 0
        var distance = 0.0
        var duration = 0

        if (type.usesWeight && type.weightOptional && weightText.isBlank()) {
            // A weighted plank or carry can be logged without any added weight.
        } else if (type.usesWeight) {
            val (valid, errors) = SetInput.validate(weightText, if (type.usesReps) repsText else "1")
            if (valid == null) {
                weightError = errors?.weight
                if (type.usesReps) repsError = errors?.reps
            } else {
                weight = valid.weight
                reps = valid.reps
            }
        } else if (type.usesReps) {
            val parsed = repsText.trim().toIntOrNull()
            repsError = when {
                repsText.isBlank() -> "Enter reps"
                parsed == null -> "Reps must be a whole number"
                parsed < 1 -> "Reps must be at least 1"
                parsed > SetInput.MAX_REPS -> "Reps must be at most ${SetInput.MAX_REPS}"
                else -> null
            }
            reps = parsed ?: 0
        }

        if (type.usesDistance && distanceText.isNotBlank()) {
            val parsed = distanceText.trim().replace(',', '.').toDoubleOrNull()
            distanceError = when {
                parsed == null || parsed.isNaN() || parsed.isInfinite() -> "Distance must be a number"
                parsed < 0 -> "Distance can't be negative"
                else -> null
            }
            distance = parsed ?: 0.0
        }

        if (type.usesTime) {
            val parsed = if (durationText.isBlank()) null else parseDuration(durationText)
            duration = parsed ?: 0
            durationError = when {
                // A distance-and-time set may leave the time blank when a distance is given (checked below).
                type == ExerciseType.DISTANCE_AND_TIME && durationText.isBlank() -> null
                durationText.isBlank() -> "Enter a time"
                parsed == null -> "Time must be m:ss, h:mm:ss or minutes"
                parsed <= 0 -> "Time must be more than 0"
                else -> null
            }
        }

        // A distance-and-time set needs a distance or a time.
        if (type == ExerciseType.DISTANCE_AND_TIME && distance <= 0 && duration <= 0 && durationError == null) {
            distanceError = distanceError ?: "Enter a distance or a time"
        }

        val noErrors = listOf(weightError, repsError, distanceError, durationError).all { it == null }
        return if (noErrors) {
            TypedSet(weight, reps, distance, duration) to null
        } else {
            null to TypedSetErrors(weightError, repsError, distanceError, durationError)
        }
    }

    /**
     * Seconds from "m:ss", "h:mm:ss", or a plain number of minutes (decimals allowed, so 1.5 is 90 seconds).
     * Returns null when the text is not one of these.
     */
    fun parseDuration(text: String): Int? {
        val t = text.trim()
        if (t.isEmpty()) return null
        if (':' in t) {
            val parts = t.split(':')
            if (parts.size !in 2..3) return null
            val numbers = parts.map { it.trim().toIntOrNull() ?: return null }
            if (numbers.any { it < 0 }) return null
            return if (numbers.size == 2) {
                if (numbers[1] >= 60) return null
                numbers[0] * 60 + numbers[1]
            } else {
                if (numbers[1] >= 60 || numbers[2] >= 60) return null
                numbers[0] * 3600 + numbers[1] * 60 + numbers[2]
            }
        }
        val minutes = t.replace(',', '.').toDoubleOrNull() ?: return null
        if (minutes.isNaN() || minutes.isInfinite() || minutes < 0) return null
        return Math.round(minutes * 60).toInt()
    }
}
