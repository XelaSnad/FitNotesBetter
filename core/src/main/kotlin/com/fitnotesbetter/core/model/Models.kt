package com.fitnotesbetter.core.model

import java.time.LocalDate

enum class WeightUnit(val symbol: String) {
    KG("kg"),
    LB("lb");

    companion object {
        fun fromSymbol(value: String): WeightUnit? =
            entries.firstOrNull { it.symbol.equals(value.trim(), ignoreCase = true) }
    }
}

data class Category(
    val id: Long,
    val name: String,
    val colourArgb: Int,
    val sortOrder: Int,
)

data class Exercise(
    val id: Long,
    val name: String,
    val categoryId: Long,
    val notes: String?,
    val isFavourite: Boolean,
    val type: ExerciseType = ExerciseType.WEIGHT_AND_REPS,
    /** Unit this exercise is logged in. Null uses the app's weight unit. Backups' weight_unit_id is not read yet. */
    val weightUnit: WeightUnit? = null,
)

/** One logged set. Weight is in [unit]; FitNotes stores it as a bare integer per unit. */
data class LoggedSet(
    val id: Long,
    val exerciseId: Long,
    val date: LocalDate,
    val weight: Double,
    val unit: WeightUnit,
    val reps: Int,
    val isComplete: Boolean,
    val isPersonalRecord: Boolean,
    /** Distance as FitNotes stores it. The unit is not verified yet, so it is kept as is. */
    val distance: Double = 0.0,
    /** Duration in seconds. Zero for sets without a time. */
    val durationSeconds: Int = 0,
)

data class BodyWeightEntry(
    val id: Long,
    val date: LocalDate,
    val weight: Double,
    val bodyFatPercent: Double,
    val comment: String?,
)

data class WorkoutComment(
    val id: Long,
    val date: LocalDate,
    val text: String,
)

/**
 * Everything read from a FitNotes backup that this version understands.
 * [skippedTables] lists tables that hold rows but are not imported yet (name to row count).
 */
data class Backup(
    val weightUnit: WeightUnit,
    val categories: List<Category>,
    val exercises: List<Exercise>,
    val sets: List<LoggedSet>,
    val bodyWeights: List<BodyWeightEntry>,
    val workoutComments: List<WorkoutComment>,
    val skippedTables: Map<String, Int>,
    val routines: List<com.fitnotesbetter.core.routine.Routine> = emptyList(),
    val measurementTypes: List<com.fitnotesbetter.core.measure.MeasurementType> = emptyList(),
    val measurementRecords: List<com.fitnotesbetter.core.measure.MeasurementRecord> = emptyList(),
    val barbells: List<com.fitnotesbetter.core.equipment.Barbell> = emptyList(),
    val plates: List<com.fitnotesbetter.core.equipment.Plate> = emptyList(),
    val goals: List<com.fitnotesbetter.core.goal.Goal> = emptyList(),
)
