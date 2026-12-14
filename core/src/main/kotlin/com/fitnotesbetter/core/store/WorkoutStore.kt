package com.fitnotesbetter.core.store

import com.fitnotesbetter.core.model.BodyWeightEntry
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate

/**
 * Storage for workout data. The app implements it on Room. Calls may block, so run them off the main thread.
 * Ids are assigned by the store and are never reused.
 */
interface WorkoutStore {
    fun snapshot(): WorkoutLog
    fun addCategory(name: String, colourArgb: Int = 0): Category
    fun addExercise(name: String, categoryId: Long, notes: String? = null): Exercise
    /** Renames, moves or annotates an exercise. Fails for unknown ids or categories. */
    fun updateExercise(id: Long, name: String, categoryId: Long, notes: String?)
    /** Deletes an exercise and all of its sets. */
    fun deleteExercise(id: Long)
    fun addSet(exerciseId: Long, date: LocalDate, weight: Double, unit: WeightUnit, reps: Int): LoggedSet
    fun addBodyWeight(date: LocalDate, weight: Double, bodyFatPercent: Double, comment: String?): BodyWeightEntry
    /** Replaces every category, exercise, set and body weight. Used after a backup import. */
    fun replaceAll(log: WorkoutLog)
}

/** Keeps everything in memory. Used by tests and as the reference behaviour for the Room store. */
class InMemoryWorkoutStore(initial: WorkoutLog = WorkoutLog(emptyList(), emptyList(), emptyList())) : WorkoutStore {
    private var categories = initial.categories.toMutableList()
    private var exercises = initial.exercises.toMutableList()
    private var sets = initial.sets.toMutableList()
    private var bodyWeights = initial.bodyWeights.toMutableList()

    override fun snapshot(): WorkoutLog = WorkoutLog(categories.toList(), exercises.toList(), sets.toList(), bodyWeights.toList())

    override fun addCategory(name: String, colourArgb: Int): Category {
        val category = Category(nextId(categories.map { it.id }), name.trim(), colourArgb, categories.size)
        categories += category
        return category
    }

    override fun addExercise(name: String, categoryId: Long, notes: String?): Exercise {
        require(categories.any { it.id == categoryId }) { "Unknown category $categoryId" }
        val exercise = Exercise(nextId(exercises.map { it.id }), name.trim(), categoryId, notes, isFavourite = false)
        exercises += exercise
        return exercise
    }

    override fun updateExercise(id: Long, name: String, categoryId: Long, notes: String?) {
        require(categories.any { it.id == categoryId }) { "Unknown category $categoryId" }
        val index = exercises.indexOfFirst { it.id == id }
        require(index >= 0) { "Unknown exercise $id" }
        exercises[index] = exercises[index].copy(name = name.trim(), categoryId = categoryId, notes = notes)
    }

    override fun deleteExercise(id: Long) {
        exercises.removeAll { it.id == id }
        sets.removeAll { it.exerciseId == id }
    }

    override fun addSet(exerciseId: Long, date: LocalDate, weight: Double, unit: WeightUnit, reps: Int): LoggedSet {
        require(exercises.any { it.id == exerciseId }) { "Unknown exercise $exerciseId" }
        require(weight >= 0 && reps >= 1) { "Weight must be >= 0 and reps >= 1" }
        val set = LoggedSet(nextId(sets.map { it.id }), exerciseId, date, weight, unit, reps, isComplete = true, isPersonalRecord = false)
        sets += set
        return set
    }

    override fun addBodyWeight(date: LocalDate, weight: Double, bodyFatPercent: Double, comment: String?): BodyWeightEntry {
        require(weight > 0 && bodyFatPercent in 0.0..100.0) { "Weight must be above 0 and body fat 0 to 100" }
        val entry = BodyWeightEntry(nextId(bodyWeights.map { it.id }), date, weight, bodyFatPercent, comment)
        bodyWeights += entry
        return entry
    }

    override fun replaceAll(log: WorkoutLog) {
        categories = log.categories.toMutableList()
        exercises = log.exercises.toMutableList()
        sets = log.sets.toMutableList()
        bodyWeights = log.bodyWeights.toMutableList()
    }

    private fun nextId(existing: List<Long>): Long = (existing.maxOrNull() ?: 0L) + 1L
}
