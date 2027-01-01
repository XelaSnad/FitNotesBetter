package com.fitnotesbetter.core.workout

/** One exercise's totals in a finished (or running) session. Weights are in kg. */
data class ExerciseSummary(
    val name: String,
    val sets: Int,
    val reps: Int,
    val volumeKg: Double,
    val topWeightKg: Double,
)

/** Totals for a session, from done sets only. Exercises with none (for example planned but not done) are left out. */
data class WorkoutSummary(
    val durationMillis: Long,
    val exercises: List<ExerciseSummary>,
    val totalSets: Int,
    val totalReps: Int,
    val totalVolumeKg: Double,
)

/** Summary of this session. [nowMillis] is used for the duration only while the workout is still running. */
fun ActiveWorkout.summary(nowMillis: Long = finishedAtMillis ?: startedAtMillis): WorkoutSummary {
    val done = exercises.map { ex -> ex.copy(sets = ex.sets.filter { it.done }) }.filter { it.sets.isNotEmpty() }.map { ex ->
        ExerciseSummary(
            name = ex.name,
            sets = ex.sets.size,
            reps = ex.sets.sumOf { it.reps },
            volumeKg = ex.sets.sumOf { it.volumeKg },
            topWeightKg = ex.sets.maxOf { it.weightKg },
        )
    }
    return WorkoutSummary(
        durationMillis = elapsedMillis(nowMillis),
        exercises = done,
        totalSets = done.sumOf { it.sets },
        totalReps = done.sumOf { it.reps },
        totalVolumeKg = done.sumOf { it.volumeKg },
    )
}
