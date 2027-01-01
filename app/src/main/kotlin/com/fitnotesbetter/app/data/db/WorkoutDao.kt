package com.fitnotesbetter.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder, id")
    fun categories(): List<CategoryEntity>

    @Query("SELECT * FROM exercises ORDER BY name COLLATE NOCASE")
    fun exercises(): List<ExerciseEntity>

    @Query("SELECT * FROM sets ORDER BY id")
    fun sets(): List<SetEntity>

    @Query("SELECT * FROM body_weights ORDER BY date, id")
    fun bodyWeights(): List<BodyWeightEntity>

    @Query("UPDATE exercises SET name = :name, categoryId = :categoryId, notes = :notes WHERE id = :id")
    fun updateExercise(id: Long, name: String, categoryId: Long, notes: String?)

    @Query("UPDATE exercises SET notes = :notes, isFavourite = :isFavourite WHERE id = :id")
    fun updateExerciseDetails(id: Long, notes: String?, isFavourite: Boolean)

    @Query("DELETE FROM sets WHERE exerciseId = :exerciseId")
    fun deleteSetsForExercise(exerciseId: Long)

    @Query("DELETE FROM exercises WHERE id = :id")
    fun deleteExercise(id: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertBodyWeight(entity: BodyWeightEntity)

    @Query("DELETE FROM body_weights")
    fun deleteBodyWeights()

    @Query("SELECT * FROM routines ORDER BY id")
    fun routines(): List<RoutineEntity>

    @Query("SELECT * FROM routine_sections ORDER BY id")
    fun routineSections(): List<RoutineSectionEntity>

    @Query("SELECT * FROM routine_exercises ORDER BY id")
    fun routineExercises(): List<RoutineExerciseEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertRoutine(entity: RoutineEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertRoutineSection(entity: RoutineSectionEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertRoutineExercise(entity: RoutineExerciseEntity)

    @Query("DELETE FROM routine_exercises WHERE sectionId IN (SELECT id FROM routine_sections WHERE routineId = :routineId)")
    fun deleteRoutineExercisesFor(routineId: Long)

    @Query("DELETE FROM routine_sections WHERE routineId = :routineId")
    fun deleteRoutineSectionsFor(routineId: Long)

    @Query("DELETE FROM routines WHERE id = :routineId")
    fun deleteRoutineRow(routineId: Long)

    @Query("DELETE FROM routine_exercises")
    fun deleteAllRoutineExercises()

    @Query("DELETE FROM routine_sections")
    fun deleteAllRoutineSections()

    @Query("DELETE FROM routines")
    fun deleteAllRoutines()

    @Query("SELECT * FROM measurement_types ORDER BY id")
    fun measurementTypes(): List<MeasurementTypeEntity>

    @Query("SELECT * FROM measurement_records ORDER BY id")
    fun measurementRecords(): List<MeasurementRecordEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertMeasurementType(entity: MeasurementTypeEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertMeasurementRecord(entity: MeasurementRecordEntity)

    @Query("DELETE FROM measurement_records")
    fun deleteAllMeasurementRecords()

    @Query("DELETE FROM measurement_types")
    fun deleteAllMeasurementTypes()

    @Query("SELECT * FROM barbells ORDER BY id")
    fun barbells(): List<BarbellEntity>

    @Query("SELECT * FROM plates ORDER BY id")
    fun plates(): List<PlateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertBarbell(entity: BarbellEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertPlate(entity: PlateEntity)

    @Query("DELETE FROM barbells")
    fun deleteAllBarbells()

    @Query("DELETE FROM plates")
    fun deleteAllPlates()

    @Query("SELECT * FROM goals ORDER BY sortOrder, id")
    fun goals(): List<GoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertGoal(entity: GoalEntity)

    @Query("DELETE FROM barbells WHERE id = :id")
    fun deleteBarbell(id: Long)

    @Query("DELETE FROM plates WHERE id = :id")
    fun deletePlate(id: Long)

    @Query("UPDATE plates SET enabled = :enabled WHERE id = :id")
    fun updatePlateEnabled(id: Long, enabled: Boolean)

    @Query("DELETE FROM goals WHERE id = :id")
    fun deleteGoal(id: Long)

    @Query("DELETE FROM goals")
    fun deleteAllGoals()

    @Transaction
    fun deleteRoutineCascade(routineId: Long) {
        deleteRoutineExercisesFor(routineId)
        deleteRoutineSectionsFor(routineId)
        deleteRoutineRow(routineId)
    }

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertCategory(entity: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertExercise(entity: ExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertSet(entity: SetEntity)

    @Query("UPDATE exercises SET weightUnit = :unit WHERE id = :id")
    fun updateExerciseWeightUnit(id: Long, unit: String?)

    @Query("UPDATE exercises SET type = :type WHERE id = :id")
    fun updateExerciseType(id: Long, type: String)

    @Query("DELETE FROM sets WHERE id = :id")
    fun deleteSet(id: Long)

    @Query("UPDATE sets SET isComplete = :complete WHERE id = :id")
    fun updateSetComplete(id: Long, complete: Boolean)

    @Query("UPDATE sets SET weight = :weight, reps = :reps WHERE id = :id")
    fun updateSetValues(id: Long, weight: Double, reps: Int)

    @Query("DELETE FROM sets")
    fun deleteSets()

    @Query("DELETE FROM exercises")
    fun deleteExercises()

    @Query("DELETE FROM categories")
    fun deleteCategories()

    @Transaction
    fun deleteExerciseWithSets(id: Long) {
        deleteSetsForExercise(id)
        deleteExercise(id)
    }

    @Transaction
    fun replaceAll(
        categories: List<CategoryEntity>,
        exercises: List<ExerciseEntity>,
        sets: List<SetEntity>,
        bodyWeights: List<BodyWeightEntity>,
        routines: List<RoutineEntity>,
        routineSections: List<RoutineSectionEntity>,
        routineExercises: List<RoutineExerciseEntity>,
        measurementTypes: List<MeasurementTypeEntity>,
        measurementRecords: List<MeasurementRecordEntity>,
        barbells: List<BarbellEntity>,
        plates: List<PlateEntity>,
        goals: List<GoalEntity>,
    ) {
        deleteAllGoals(); goals.forEach { insertGoal(it) }
        deleteAllBarbells(); barbells.forEach { insertBarbell(it) }
        deleteAllPlates(); plates.forEach { insertPlate(it) }
        deleteAllMeasurementRecords(); deleteAllMeasurementTypes()
        measurementTypes.forEach { insertMeasurementType(it) }
        measurementRecords.forEach { insertMeasurementRecord(it) }
        deleteSets(); deleteExercises(); deleteCategories(); deleteBodyWeights()
        deleteAllRoutineExercises(); deleteAllRoutineSections(); deleteAllRoutines()
        routines.forEach { insertRoutine(it) }
        routineSections.forEach { insertRoutineSection(it) }
        routineExercises.forEach { insertRoutineExercise(it) }
        categories.forEach { insertCategory(it) }
        exercises.forEach { insertExercise(it) }
        sets.forEach { insertSet(it) }
        bodyWeights.forEach { insertBodyWeight(it) }
    }
}
