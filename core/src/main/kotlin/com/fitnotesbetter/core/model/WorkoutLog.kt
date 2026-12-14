package com.fitnotesbetter.core.model

/**
 * The workout data the app stores and exchanges with CSV. Ids are local to this object.
 * Sets refer to exercises by id, and exercises refer to categories by id.
 */
data class WorkoutLog(
    val categories: List<Category>,
    val exercises: List<Exercise>,
    val sets: List<LoggedSet>,
    val bodyWeights: List<BodyWeightEntry> = emptyList(),
    val routines: List<com.fitnotesbetter.core.routine.Routine> = emptyList(),
    val measurementTypes: List<com.fitnotesbetter.core.measure.MeasurementType> = emptyList(),
    val measurementRecords: List<com.fitnotesbetter.core.measure.MeasurementRecord> = emptyList(),
    val barbells: List<com.fitnotesbetter.core.equipment.Barbell> = emptyList(),
    val plates: List<com.fitnotesbetter.core.equipment.Plate> = emptyList(),
    val goals: List<com.fitnotesbetter.core.goal.Goal> = emptyList(),
)

/** Keeps the workout part of a backup. Body weight and comments are not part of the log. */
fun Backup.toWorkoutLog(): WorkoutLog = WorkoutLog(
    categories, exercises, sets, bodyWeights, routines, measurementTypes, measurementRecords, barbells, plates, goals,
)
