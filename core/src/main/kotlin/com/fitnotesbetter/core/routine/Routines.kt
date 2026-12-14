package com.fitnotesbetter.core.routine

import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WorkoutLog

/** A routine is a named plan made of sections, each holding exercises with target sets and reps. */
data class Routine(val id: Long, val name: String, val notes: String?, val sections: List<RoutineSection>)

data class RoutineSection(val id: Long, val name: String, val exercises: List<RoutineExercise>)

data class RoutineExercise(val id: Long, val exerciseId: Long, val targetSets: Int, val targetReps: Int)

/** One exercise in a workout started from a routine, with the weight to suggest from the last session. */
data class PlannedExercise(
    val sectionName: String,
    val exerciseId: Long,
    val targetSets: Int,
    val targetReps: Int,
    val suggestedWeight: Double?,
)

/** Turns a routine into a plan for today. No Android dependency. */
object RoutinePlanner {

    /** Most recent weight logged for [exerciseId], or null if it was never logged. */
    fun lastWeight(sets: List<LoggedSet>, exerciseId: Long): Double? =
        sets.filter { it.exerciseId == exerciseId }
            .sortedWith(compareByDescending<LoggedSet> { it.date }.thenByDescending { it.id })
            .firstOrNull()?.weight

    /** Every exercise of [routine] in section order, with its last weight as the suggestion. */
    fun plan(routine: Routine, log: WorkoutLog): List<PlannedExercise> =
        routine.sections.flatMap { section ->
            section.exercises.map { re ->
                PlannedExercise(
                    sectionName = section.name,
                    exerciseId = re.exerciseId,
                    targetSets = re.targetSets,
                    targetReps = re.targetReps,
                    suggestedWeight = lastWeight(log.sets, re.exerciseId),
                )
            }
        }
}
