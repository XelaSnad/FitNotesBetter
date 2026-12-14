package com.fitnotesbetter.app.data

import com.fitnotesbetter.app.data.db.BodyWeightEntity
import com.fitnotesbetter.app.data.db.CategoryEntity
import com.fitnotesbetter.app.data.db.ExerciseEntity
import com.fitnotesbetter.app.data.db.SetEntity
import com.fitnotesbetter.app.data.db.WorkoutDao
import com.fitnotesbetter.core.model.BodyWeightEntry
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import com.fitnotesbetter.core.store.WorkoutStore
import java.time.LocalDate

/**
 * Room-backed [WorkoutStore]. It writes through to disk and keeps no cache, so every call hits the database.
 * Callers must run these off the main thread.
 */
class RoomWorkoutStore(private val dao: WorkoutDao) : WorkoutStore {

    override fun snapshot(): WorkoutLog = WorkoutLog(
        categories = dao.categories().map { Category(it.id, it.name, it.colourArgb, it.sortOrder) },
        exercises = dao.exercises().map { Exercise(it.id, it.name, it.categoryId, it.notes, it.isFavourite) },
        sets = dao.sets().map {
            LoggedSet(
                it.id, it.exerciseId, LocalDate.parse(it.date), it.weight,
                WeightUnit.fromSymbol(it.unit) ?: WeightUnit.KG, it.reps, it.isComplete, it.isPersonalRecord,
            )
        },
        bodyWeights = dao.bodyWeights().map {
            BodyWeightEntry(it.id, LocalDate.parse(it.date), it.weight, it.bodyFatPercent, it.comment)
        },
    )

    override fun updateExercise(id: Long, name: String, categoryId: Long, notes: String?) {
        require(dao.categories().any { it.id == categoryId }) { "Unknown category $categoryId" }
        require(dao.exercises().any { it.id == id }) { "Unknown exercise $id" }
        dao.updateExercise(id, name.trim(), categoryId, notes)
    }

    override fun deleteExercise(id: Long) = dao.deleteExerciseWithSets(id)

    override fun addBodyWeight(date: LocalDate, weight: Double, bodyFatPercent: Double, comment: String?): BodyWeightEntry {
        require(weight > 0 && bodyFatPercent in 0.0..100.0) { "Weight must be above 0 and body fat 0 to 100" }
        val entry = BodyWeightEntry(nextId(dao.bodyWeights().map { it.id }), date, weight, bodyFatPercent, comment)
        dao.insertBodyWeight(BodyWeightEntity(entry.id, date.toString(), weight, bodyFatPercent, comment))
        return entry
    }

    override fun addCategory(name: String, colourArgb: Int): Category {
        val category = Category(nextId(dao.categories().map { it.id }), name.trim(), colourArgb, dao.categories().size)
        dao.insertCategory(CategoryEntity(category.id, category.name, category.colourArgb, category.sortOrder))
        return category
    }

    override fun addExercise(name: String, categoryId: Long, notes: String?): Exercise {
        require(dao.categories().any { it.id == categoryId }) { "Unknown category $categoryId" }
        val exercise = Exercise(nextId(dao.exercises().map { it.id }), name.trim(), categoryId, notes, isFavourite = false)
        dao.insertExercise(ExerciseEntity(exercise.id, exercise.name, exercise.categoryId, exercise.notes, exercise.isFavourite))
        return exercise
    }

    override fun addSet(exerciseId: Long, date: LocalDate, weight: Double, unit: WeightUnit, reps: Int): LoggedSet {
        require(dao.exercises().any { it.id == exerciseId }) { "Unknown exercise $exerciseId" }
        require(weight >= 0 && reps >= 1) { "Weight must be >= 0 and reps >= 1" }
        val set = LoggedSet(nextId(dao.sets().map { it.id }), exerciseId, date, weight, unit, reps, isComplete = true, isPersonalRecord = false)
        dao.insertSet(SetEntity(set.id, exerciseId, date.toString(), weight, unit.symbol, reps, isComplete = true, isPersonalRecord = false))
        return set
    }

    override fun replaceAll(log: WorkoutLog) {
        dao.replaceAll(
            log.categories.map { CategoryEntity(it.id, it.name, it.colourArgb, it.sortOrder) },
            log.exercises.map { ExerciseEntity(it.id, it.name, it.categoryId, it.notes, it.isFavourite) },
            log.sets.map {
                SetEntity(it.id, it.exerciseId, it.date.toString(), it.weight, it.unit.symbol, it.reps, it.isComplete, it.isPersonalRecord)
            },
            log.bodyWeights.map { BodyWeightEntity(it.id, it.date.toString(), it.weight, it.bodyFatPercent, it.comment) },
        )
    }

    private fun nextId(existing: List<Long>): Long = (existing.maxOrNull() ?: 0L) + 1L
}
