package com.fitnotesbetter.core.model

/**
 * How an exercise is logged. [code] is the exercise_type_id FitNotes stores. The ids and the fields of each type
 * come from the FitNotes APK's ExerciseType enum (each constant's id and its ExerciseField list). Codes 0 and 1
 * are also confirmed from a real backup: 0 is weight and reps, and 1 is distance and time, used for cycling and
 * rowing. Code 3 is weight and time, which is what the backup's planks use, so planks can take an optional weight.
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
    WEIGHT_AND_DISTANCE(2, "Weight and distance", usesWeight = true, usesReps = false, usesDistance = true, usesTime = false),
    WEIGHT_AND_TIME(3, "Weight and time", usesWeight = true, usesReps = false, usesDistance = false, usesTime = true),
    REPS_AND_DISTANCE(4, "Reps and distance", usesWeight = false, usesReps = true, usesDistance = true, usesTime = false),
    REPS_AND_TIME(5, "Reps and time", usesWeight = false, usesReps = true, usesDistance = false, usesTime = true),
    WEIGHT(6, "Weight", usesWeight = true, usesReps = false, usesDistance = false, usesTime = false),
    REPS(7, "Reps", usesWeight = false, usesReps = true, usesDistance = false, usesTime = false),
    DISTANCE(8, "Distance", usesWeight = false, usesReps = false, usesDistance = true, usesTime = false),
    TIME(9, "Time only", usesWeight = false, usesReps = false, usesDistance = false, usesTime = true);

    /** A weight field that may stay blank, for example the optional weight on a plank. */
    val weightOptional: Boolean get() = this == WEIGHT_AND_TIME || this == WEIGHT_AND_DISTANCE

    companion object {
        /** The type for a FitNotes exercise_type_id, or null when the code is unknown. */
        fun fromCode(code: Long): ExerciseType? = entries.firstOrNull { it.code == code }
    }
}
