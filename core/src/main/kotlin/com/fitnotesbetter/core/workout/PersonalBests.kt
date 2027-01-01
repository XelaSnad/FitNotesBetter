package com.fitnotesbetter.core.workout

import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog

enum class PersonalBestKind(val label: String) {
    HEAVIEST_WEIGHT("Heaviest weight"),
    ESTIMATED_ONE_REP_MAX("Estimated 1RM"),
    BEST_SET_VOLUME("Best set volume"),
}

/** A set from earlier workouts, matched to session exercises by name. Weight is in kg. */
data class PriorSet(val exerciseName: String, val weightKg: Double, val reps: Int)

/** A record set in this session. [previousKg] is the old best. All values are in kg. */
data class PersonalBest(
    val exerciseName: String,
    val kind: PersonalBestKind,
    val valueKg: Double,
    val previousKg: Double,
)

object PersonalBests {

    private const val EPSILON = 1e-9

    /**
     * Records this session beat, per exercise and kind: heaviest weight, estimated 1RM (Epley) and best
     * single-set volume. An exercise with no earlier sets has nothing to beat, so it reports nothing.
     * Sets without weight or reps are ignored. Exercise names are matched ignoring case and spaces.
     */
    fun detect(workout: ActiveWorkout, history: List<PriorSet>): List<PersonalBest> {
        val priorByName = history
            .filter { it.weightKg > 0 && it.reps > 0 }
            .groupBy { it.exerciseName.trim().lowercase() }
        val result = mutableListOf<PersonalBest>()
        for (exercise in workout.exercises) {
            val prior = priorByName[exercise.name.trim().lowercase()] ?: continue
            val today = exercise.sets.filter { it.done && it.weightKg > 0 && it.reps > 0 }
            if (today.isEmpty()) continue
            PersonalBestKind.entries.forEach { kind ->
                val before = prior.maxOf { value(kind, it.weightKg, it.reps) }
                val now = today.maxOf { value(kind, it.weightKg, it.reps) }
                if (now > before + EPSILON) result += PersonalBest(exercise.name, kind, now, before)
            }
        }
        return result
    }

    private fun value(kind: PersonalBestKind, weightKg: Double, reps: Int): Double = when (kind) {
        PersonalBestKind.HEAVIEST_WEIGHT -> weightKg
        PersonalBestKind.ESTIMATED_ONE_REP_MAX -> WorkoutAnalysis.estimatedOneRepMax(weightKg, reps)
        PersonalBestKind.BEST_SET_VOLUME -> weightKg * reps
    }
}

/** Completed sets from the stored log as [PriorSet]s, with pounds converted to kg. */
fun WorkoutLog.toPriorSets(): List<PriorSet> {
    val names = exercises.associate { it.id to it.name }
    return sets.filter { it.isComplete }.mapNotNull { s ->
        val name = names[s.exerciseId] ?: return@mapNotNull null
        val kg = if (s.unit == WeightUnit.KG) s.weight else s.weight * KG_PER_LB
        PriorSet(name, kg, s.reps)
    }
}
