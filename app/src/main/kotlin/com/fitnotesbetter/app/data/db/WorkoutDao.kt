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

    @Query("DELETE FROM sets WHERE exerciseId = :exerciseId")
    fun deleteSetsForExercise(exerciseId: Long)

    @Query("DELETE FROM exercises WHERE id = :id")
    fun deleteExercise(id: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertBodyWeight(entity: BodyWeightEntity)

    @Query("DELETE FROM body_weights")
    fun deleteBodyWeights()

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertCategory(entity: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertExercise(entity: ExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    fun insertSet(entity: SetEntity)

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
    ) {
        deleteSets(); deleteExercises(); deleteCategories(); deleteBodyWeights()
        categories.forEach { insertCategory(it) }
        exercises.forEach { insertExercise(it) }
        sets.forEach { insertSet(it) }
        bodyWeights.forEach { insertBodyWeight(it) }
    }
}
