package com.fitnotesbetter.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val colourArgb: Int,
    val sortOrder: Int,
)

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val categoryId: Long,
    val notes: String?,
    val isFavourite: Boolean,
    /** ExerciseType.name, for example "WEIGHT_AND_REPS". */
    val type: String = "WEIGHT_AND_REPS",
    /** "kg", "lb", or null to use the app's unit. */
    val weightUnit: String? = null,
)

/** Dates are stored as ISO yyyy-MM-dd text, the same as FitNotes. Units are "kg" or "lb". */
@Entity(tableName = "sets")
data class SetEntity(
    @PrimaryKey val id: Long,
    val exerciseId: Long,
    val date: String,
    val weight: Double,
    val unit: String,
    val reps: Int,
    val isComplete: Boolean,
    val isPersonalRecord: Boolean,
    val distance: Double = 0.0,
    val durationSeconds: Int = 0,
)

@Entity(tableName = "body_weights")
data class BodyWeightEntity(
    @PrimaryKey val id: Long,
    val date: String,
    val weight: Double,
    val bodyFatPercent: Double,
    val comment: String?,
)

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val notes: String?,
)

@Entity(tableName = "routine_sections")
data class RoutineSectionEntity(
    @PrimaryKey val id: Long,
    val routineId: Long,
    val name: String,
)

@Entity(tableName = "routine_exercises")
data class RoutineExerciseEntity(
    @PrimaryKey val id: Long,
    val sectionId: Long,
    val exerciseId: Long,
    val targetSets: Int,
    val targetReps: Int,
)

@Entity(tableName = "measurement_types")
data class MeasurementTypeEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val unit: String,
)

@Entity(tableName = "measurement_records")
data class MeasurementRecordEntity(
    @PrimaryKey val id: Long,
    val typeId: Long,
    val date: String,
    val value: Double,
)

@Entity(tableName = "barbells")
data class BarbellEntity(
    @PrimaryKey val id: Long,
    val weight: Double,
    val unit: String,
    val exerciseId: Long,
)

@Entity(tableName = "plates")
data class PlateEntity(
    @PrimaryKey val id: Long,
    val weight: Double,
    val unit: String,
    val count: Int,
    val enabled: Boolean,
    val colourArgb: Int,
    val widthRatio: Double,
    val heightRatio: Double,
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: Long,
    val exerciseId: Long,
    val typeId: Long,
    val weight: Double,
    val reps: Int,
    val unit: String,
    val title: String?,
    val startDate: String?,
    val targetDate: String?,
    val sortOrder: Int,
)
