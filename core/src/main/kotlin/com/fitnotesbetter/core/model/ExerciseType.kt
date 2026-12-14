package com.fitnotesbetter.core.model

/**
 * How an exercise is logged. [code] is the exercise_type_id FitNotes stores. Codes 0, 1 and 3 are confirmed from a
 * real backup: 0 is the default (weight and reps), 1 covers cardio such as cycling and rowing, and 3 covers planks.
 * Code 2 is used by FitNotes but not seen in the backup, so it is not mapped here.
 */
enum class ExerciseType(
    val code: Long,
    /** Name shown in the app. */
    val label: String,
    val usesWeight: Boolean,
    val usesReps: Boolean,
    val usesDistance: Boolean,
    val usesTime: Boolean,
) {
    WEIGHT_AND_REPS(0, "Weight and reps", usesWeight = true, usesReps = true, usesDistance = false, usesTime = false),
    DISTANCE_AND_TIME(1, "Distance and time", usesWeight = false, usesReps = false, usesDistance = true, usesTime = true),
    TIME(3, "Time only", usesWeight = false, usesReps = false, usesDistance = false, usesTime = true);

    companion object {
        /** The type for a FitNotes code, or null when the code is not mapped yet. */
        fun fromCode(code: Long): ExerciseType? = entries.firstOrNull { it.code == code }
    }
}
