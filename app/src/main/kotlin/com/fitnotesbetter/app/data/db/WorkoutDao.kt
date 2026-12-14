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
    fun replaceAll(categories: List<CategoryEntity>, exercises: List<ExerciseEntity>, sets: List<SetEntity>) {
        deleteSets(); deleteExercises(); deleteCategories()
        categories.forEach { insertCategory(it) }
        exercises.forEach { insertExercise(it) }
        sets.forEach { insertSet(it) }
    }
}
