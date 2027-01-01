package com.fitnotesbetter.core.store

import com.fitnotesbetter.core.model.BodyWeightEntry
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.measure.MeasurementRecord
import com.fitnotesbetter.core.measure.MeasurementType
import com.fitnotesbetter.core.measure.MeasurementUnit
import com.fitnotesbetter.core.model.WorkoutLog
import com.fitnotesbetter.core.routine.Routine
import com.fitnotesbetter.core.routine.RoutineExercise
import com.fitnotesbetter.core.routine.RoutineSection
import java.time.LocalDate

/**
 * Storage for workout data. The app implements it on Room. Calls may block, so run them off the main thread.
 * Ids are assigned by the store and are never reused.
 */
interface WorkoutStore {
    fun snapshot(): WorkoutLog
    fun addCategory(name: String, colourArgb: Int = 0): Category
    fun addExercise(name: String, categoryId: Long, notes: String? = null, type: com.fitnotesbetter.core.model.ExerciseType = com.fitnotesbetter.core.model.ExerciseType.WEIGHT_AND_REPS, weightUnit: WeightUnit? = null): Exercise

    /** Sets the unit an exercise is logged in. Null uses the app's weight unit. */
    fun setExerciseWeightUnit(id: Long, unit: WeightUnit?)
    /** Renames, moves or annotates an exercise. Fails for unknown ids or categories. */
    /** [type] null keeps the exercise's current type. */
    fun updateExercise(id: Long, name: String, categoryId: Long, notes: String?, type: com.fitnotesbetter.core.model.ExerciseType? = null)
    /** Sets an exercise's notes and favourite flag without touching its name or category. */
    fun setExerciseDetails(id: Long, notes: String?, isFavourite: Boolean)
    /** Deletes an exercise and all of its sets. */
    fun deleteExercise(id: Long)
    fun addSet(
        exerciseId: Long, date: LocalDate, weight: Double, unit: WeightUnit, reps: Int,
        distance: Double = 0.0, durationSeconds: Int = 0,
    ): LoggedSet

    /** Marks a set as done or not done. Unknown ids are ignored. */
    fun setComplete(setId: Long, complete: Boolean)

    /** Changes the reps and weight of one logged set, keeping its unit. Unknown ids are ignored. */
    fun updateSet(setId: Long, weight: Double, reps: Int)

    /** Deletes one logged set. Unknown ids are ignored. */
    fun deleteSet(setId: Long)

    /** Adds a goal for [exerciseId]. Throws if the exercise is unknown. */
    fun addGoal(exerciseId: Long, weight: Double, reps: Int, unit: WeightUnit, title: String?, startDate: LocalDate?): com.fitnotesbetter.core.goal.Goal

    /**
     * Changes the target weight, reps and title of a goal, keeping its exercise, unit, dates and order.
     * Throws if the goal is unknown or the target is not valid.
     */
    fun updateGoal(id: Long, weight: Double, reps: Int, title: String?): com.fitnotesbetter.core.goal.Goal

    /** Removes a goal. Unknown ids are ignored. */
    fun deleteGoal(id: Long)

    fun addBarbell(weight: Double, unit: WeightUnit): com.fitnotesbetter.core.equipment.Barbell
    fun deleteBarbell(id: Long)
    fun addPlate(weight: Double, unit: WeightUnit, count: Int): com.fitnotesbetter.core.equipment.Plate
    fun setPlateEnabled(id: Long, enabled: Boolean)
    fun deletePlate(id: Long)
    fun addBodyWeight(date: LocalDate, weight: Double, bodyFatPercent: Double, comment: String?): BodyWeightEntry
    fun addRoutine(name: String, notes: String? = null): Routine
    fun addRoutineSection(routineId: Long, name: String): RoutineSection
    fun addRoutineExercise(sectionId: Long, exerciseId: Long, targetSets: Int, targetReps: Int): RoutineExercise
    fun deleteRoutine(id: Long)
    fun addMeasurementType(name: String, unit: MeasurementUnit): MeasurementType
    fun addMeasurementRecord(typeId: Long, date: LocalDate, value: Double): MeasurementRecord
    /** Replaces every category, exercise, set, body weight and routine. Used after a backup import. */
    fun replaceAll(log: WorkoutLog)
}

/** Keeps everything in memory. Used by tests and as the reference behaviour for the Room store. */
class InMemoryWorkoutStore(initial: WorkoutLog = WorkoutLog(emptyList(), emptyList(), emptyList())) : WorkoutStore {
    private var categories = initial.categories.toMutableList()
    private var exercises = initial.exercises.toMutableList()
    private var sets = initial.sets.toMutableList()
    private var bodyWeights = initial.bodyWeights.toMutableList()
    private var routines = initial.routines.toMutableList()
    private var measurementTypes = initial.measurementTypes.toMutableList()
    private var measurementRecords = initial.measurementRecords.toMutableList()
    private var barbells = initial.barbells.toMutableList()
    private var plates = initial.plates.toMutableList()
    private var goals = initial.goals.toMutableList()

    override fun snapshot(): WorkoutLog =
        WorkoutLog(
            categories.toList(), exercises.toList(), sets.toList(), bodyWeights.toList(), routines.toList(),
            measurementTypes.toList(), measurementRecords.toList(), barbells.toList(), plates.toList(), goals.toList(),
        )

    override fun addRoutine(name: String, notes: String?): Routine {
        require(name.isNotBlank()) { "Routine name is empty" }
        val routine = Routine(nextId(routines.map { it.id }), name.trim(), notes, emptyList())
        routines += routine
        return routine
    }

    override fun addRoutineSection(routineId: Long, name: String): RoutineSection {
        val index = routines.indexOfFirst { it.id == routineId }
        require(index >= 0) { "Unknown routine $routineId" }
        val routine = routines[index]
        val section = RoutineSection(nextId(routines.flatMap { r -> r.sections.map { it.id } }), name.trim(), emptyList())
        routines[index] = routine.copy(sections = routine.sections + section)
        return section
    }

    override fun addRoutineExercise(sectionId: Long, exerciseId: Long, targetSets: Int, targetReps: Int): RoutineExercise {
        require(exercises.any { it.id == exerciseId }) { "Unknown exercise $exerciseId" }
        require(targetSets >= 1 && targetReps >= 1) { "Sets and reps must be at least 1" }
        for ((ri, routine) in routines.withIndex()) {
            val si = routine.sections.indexOfFirst { it.id == sectionId }
            if (si >= 0) {
                val section = routine.sections[si]
                val item = RoutineExercise(
                    nextId(routines.flatMap { r -> r.sections.flatMap { s -> s.exercises.map { it.id } } }),
                    exerciseId, targetSets, targetReps,
                )
                val newSection = section.copy(exercises = section.exercises + item)
                routines[ri] = routine.copy(sections = routine.sections.toMutableList().also { it[si] = newSection })
                return item
            }
        }
        throw IllegalArgumentException("Unknown section $sectionId")
    }

    override fun addMeasurementType(name: String, unit: MeasurementUnit): MeasurementType {
        require(name.isNotBlank()) { "Measurement name is empty" }
        val type = MeasurementType(nextId(measurementTypes.map { it.id }), name.trim(), unit)
        measurementTypes += type
        return type
    }

    override fun addMeasurementRecord(typeId: Long, date: LocalDate, value: Double): MeasurementRecord {
        require(measurementTypes.any { it.id == typeId }) { "Unknown measurement $typeId" }
        require(value > 0) { "Value must be above 0" }
        val record = MeasurementRecord(nextId(measurementRecords.map { it.id }), typeId, date, value)
        measurementRecords += record
        return record
    }

    override fun deleteRoutine(id: Long) {
        routines.removeAll { it.id == id }
    }

    override fun addCategory(name: String, colourArgb: Int): Category {
        val category = Category(nextId(categories.map { it.id }), name.trim(), colourArgb, categories.size)
        categories += category
        return category
    }

    override fun setExerciseWeightUnit(id: Long, unit: WeightUnit?) {
        val index = exercises.indexOfFirst { it.id == id }
        require(index >= 0) { "Unknown exercise $id" }
        exercises[index] = exercises[index].copy(weightUnit = unit)
    }

    override fun addExercise(name: String, categoryId: Long, notes: String?, type: com.fitnotesbetter.core.model.ExerciseType, weightUnit: WeightUnit?): Exercise {
        require(categories.any { it.id == categoryId }) { "Unknown category $categoryId" }
        val exercise = Exercise(nextId(exercises.map { it.id }), name.trim(), categoryId, notes, isFavourite = false, type = type, weightUnit = weightUnit)
        exercises += exercise
        return exercise
    }

    override fun updateExercise(id: Long, name: String, categoryId: Long, notes: String?, type: com.fitnotesbetter.core.model.ExerciseType?) {
        require(categories.any { it.id == categoryId }) { "Unknown category $categoryId" }
        val index = exercises.indexOfFirst { it.id == id }
        require(index >= 0) { "Unknown exercise $id" }
        exercises[index] = exercises[index].copy(name = name.trim(), categoryId = categoryId, notes = notes, type = type ?: exercises[index].type)
    }

    override fun setExerciseDetails(id: Long, notes: String?, isFavourite: Boolean) {
        val index = exercises.indexOfFirst { it.id == id }
        require(index >= 0) { "Unknown exercise $id" }
        exercises[index] = exercises[index].copy(notes = notes?.trim()?.takeIf { it.isNotEmpty() }, isFavourite = isFavourite)
    }

    override fun deleteExercise(id: Long) {
        exercises.removeAll { it.id == id }
        sets.removeAll { it.exerciseId == id }
    }

    override fun addGoal(exerciseId: Long, weight: Double, reps: Int, unit: WeightUnit, title: String?, startDate: LocalDate?): com.fitnotesbetter.core.goal.Goal {
        require(exercises.any { it.id == exerciseId }) { "Unknown exercise $exerciseId" }
        require(weight > 0 && reps >= 1) { "Goal needs a weight above 0 and at least 1 rep" }
        val goal = com.fitnotesbetter.core.goal.Goal(
            id = nextId(goals.map { it.id }), exerciseId = exerciseId, typeId = 0, weight = weight, reps = reps,
            unit = unit, title = title?.trim()?.takeIf { it.isNotEmpty() }, startDate = startDate,
            sortOrder = goals.size,
        )
        goals += goal
        return goal
    }

    override fun updateGoal(id: Long, weight: Double, reps: Int, title: String?): com.fitnotesbetter.core.goal.Goal {
        require(weight > 0 && reps >= 1) { "Goal needs a weight above 0 and at least 1 rep" }
        val index = goals.indexOfFirst { it.id == id }
        require(index >= 0) { "Unknown goal $id" }
        val updated = goals[index].copy(weight = weight, reps = reps, title = title?.trim()?.takeIf { it.isNotEmpty() })
        goals[index] = updated
        return updated
    }

    override fun deleteGoal(id: Long) {
        goals.removeAll { it.id == id }
    }

    override fun addBarbell(weight: Double, unit: WeightUnit): com.fitnotesbetter.core.equipment.Barbell {
        require(weight > 0) { "Bar weight must be above 0" }
        val bar = com.fitnotesbetter.core.equipment.Barbell(nextId(barbells.map { it.id }), weight, unit)
        barbells += bar
        return bar
    }

    override fun deleteBarbell(id: Long) {
        barbells.removeAll { it.id == id }
    }

    override fun addPlate(weight: Double, unit: WeightUnit, count: Int): com.fitnotesbetter.core.equipment.Plate {
        require(weight > 0 && count >= 0) { "Plate needs a weight above 0 and a count of 0 or more" }
        val plate = com.fitnotesbetter.core.equipment.Plate(nextId(plates.map { it.id }), weight, unit, count, enabled = true)
        plates += plate
        return plate
    }

    override fun setPlateEnabled(id: Long, enabled: Boolean) {
        plates = plates.map { if (it.id == id) it.copy(enabled = enabled) else it }.toMutableList()
    }

    override fun deletePlate(id: Long) {
        plates.removeAll { it.id == id }
    }

    override fun deleteSet(setId: Long) {
        sets = sets.filter { it.id != setId }.toMutableList()
    }

    override fun setComplete(setId: Long, complete: Boolean) {
        sets = sets.map { if (it.id == setId) it.copy(isComplete = complete) else it }.toMutableList()
    }

    override fun updateSet(setId: Long, weight: Double, reps: Int) {
        require(weight >= 0 && reps >= 0) { "Values must not be negative" }
        sets = sets.map { if (it.id == setId) it.copy(weight = weight, reps = reps) else it }.toMutableList()
    }

    override fun addSet(
        exerciseId: Long, date: LocalDate, weight: Double, unit: WeightUnit, reps: Int,
        distance: Double, durationSeconds: Int,
    ): LoggedSet {
        require(exercises.any { it.id == exerciseId }) { "Unknown exercise $exerciseId" }
        require(weight >= 0 && reps >= 0 && distance >= 0 && durationSeconds >= 0) { "Values must not be negative" }
        require(reps >= 1 || distance > 0 || durationSeconds > 0) { "A set needs reps, a distance or a duration" }
        val set = LoggedSet(nextId(sets.map { it.id }), exerciseId, date, weight, unit, reps, isComplete = true, isPersonalRecord = false, distance = distance, durationSeconds = durationSeconds)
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
        routines = log.routines.toMutableList()
        measurementTypes = log.measurementTypes.toMutableList()
        measurementRecords = log.measurementRecords.toMutableList()
        barbells = log.barbells.toMutableList()
        plates = log.plates.toMutableList()
        goals = log.goals.toMutableList()
    }

    private fun nextId(existing: List<Long>): Long = (existing.maxOrNull() ?: 0L) + 1L
}
