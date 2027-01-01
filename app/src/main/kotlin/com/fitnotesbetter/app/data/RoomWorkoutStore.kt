package com.fitnotesbetter.app.data

import com.fitnotesbetter.app.data.db.BarbellEntity
import com.fitnotesbetter.app.data.db.GoalEntity
import com.fitnotesbetter.core.goal.Goal
import com.fitnotesbetter.app.data.db.BodyWeightEntity
import com.fitnotesbetter.app.data.db.PlateEntity
import com.fitnotesbetter.core.equipment.Barbell
import com.fitnotesbetter.core.equipment.Plate
import com.fitnotesbetter.app.data.db.CategoryEntity
import com.fitnotesbetter.app.data.db.MeasurementRecordEntity
import com.fitnotesbetter.app.data.db.MeasurementTypeEntity
import com.fitnotesbetter.app.data.db.RoutineEntity
import com.fitnotesbetter.app.data.db.RoutineExerciseEntity
import com.fitnotesbetter.app.data.db.RoutineSectionEntity
import com.fitnotesbetter.app.data.db.ExerciseEntity
import com.fitnotesbetter.app.data.db.SetEntity
import com.fitnotesbetter.app.data.db.WorkoutDao
import com.fitnotesbetter.core.model.BodyWeightEntry
import com.fitnotesbetter.core.measure.MeasurementRecord
import com.fitnotesbetter.core.measure.MeasurementType
import com.fitnotesbetter.core.measure.MeasurementUnit
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import com.fitnotesbetter.core.routine.Routine
import com.fitnotesbetter.core.routine.RoutineExercise
import com.fitnotesbetter.core.routine.RoutineSection
import com.fitnotesbetter.core.store.WorkoutStore
import java.time.LocalDate

/**
 * Room-backed [WorkoutStore]. It writes through to disk and keeps no cache, so every call hits the database.
 * Callers must run these off the main thread.
 */
class RoomWorkoutStore(private val dao: WorkoutDao) : WorkoutStore {

    override fun snapshot(): WorkoutLog = WorkoutLog(
        categories = dao.categories().map { Category(it.id, it.name, it.colourArgb, it.sortOrder) },
        exercises = dao.exercises().map {
            Exercise(it.id, it.name, it.categoryId, it.notes, it.isFavourite, typeOf(it.type), it.weightUnit?.let { u -> WeightUnit.fromSymbol(u) })
        },
        sets = dao.sets().map {
            LoggedSet(
                it.id, it.exerciseId, LocalDate.parse(it.date), it.weight,
                WeightUnit.fromSymbol(it.unit) ?: WeightUnit.KG, it.reps, it.isComplete, it.isPersonalRecord,
                it.distance, it.durationSeconds,
            )
        },
        bodyWeights = dao.bodyWeights().map {
            BodyWeightEntry(it.id, LocalDate.parse(it.date), it.weight, it.bodyFatPercent, it.comment)
        },
        routines = buildRoutines(),
        measurementTypes = dao.measurementTypes().map { MeasurementType(it.id, it.name, MeasurementUnit.fromSymbol(it.unit) ?: MeasurementUnit.CM) },
        measurementRecords = dao.measurementRecords().map { MeasurementRecord(it.id, it.typeId, LocalDate.parse(it.date), it.value) },
        barbells = dao.barbells().map { Barbell(it.id, it.weight, WeightUnit.fromSymbol(it.unit) ?: WeightUnit.KG, it.exerciseId) },
        goals = dao.goals().map {
            Goal(
                it.id, it.exerciseId, it.typeId, it.weight, it.reps, WeightUnit.fromSymbol(it.unit) ?: WeightUnit.KG,
                it.title, it.startDate?.let { d -> LocalDate.parse(d) }, it.targetDate?.let { d -> LocalDate.parse(d) }, it.sortOrder,
            )
        },
        plates = dao.plates().map {
            Plate(it.id, it.weight, WeightUnit.fromSymbol(it.unit) ?: WeightUnit.KG, it.count, it.enabled, it.colourArgb, it.widthRatio, it.heightRatio)
        },
    )

    private fun buildRoutines(): List<Routine> {
        val exercisesBySection = dao.routineExercises().groupBy { it.sectionId }
        val sectionsByRoutine = dao.routineSections().groupBy { it.routineId }
        return dao.routines().map { r ->
            Routine(
                id = r.id,
                name = r.name,
                notes = r.notes,
                sections = (sectionsByRoutine[r.id] ?: emptyList()).map { sec ->
                    RoutineSection(
                        id = sec.id,
                        name = sec.name,
                        exercises = (exercisesBySection[sec.id] ?: emptyList()).map { ex ->
                            RoutineExercise(ex.id, ex.exerciseId, ex.targetSets, ex.targetReps)
                        },
                    )
                },
            )
        }
    }

    override fun addRoutine(name: String, notes: String?): Routine {
        require(name.isNotBlank()) { "Routine name is empty" }
        val routine = Routine(nextId(dao.routines().map { it.id }), name.trim(), notes, emptyList())
        dao.insertRoutine(RoutineEntity(routine.id, routine.name, notes))
        return routine
    }

    override fun addRoutineSection(routineId: Long, name: String): RoutineSection {
        require(dao.routines().any { it.id == routineId }) { "Unknown routine $routineId" }
        val section = RoutineSection(nextId(dao.routineSections().map { it.id }), name.trim(), emptyList())
        dao.insertRoutineSection(RoutineSectionEntity(section.id, routineId, section.name))
        return section
    }

    override fun addRoutineExercise(sectionId: Long, exerciseId: Long, targetSets: Int, targetReps: Int): RoutineExercise {
        require(dao.routineSections().any { it.id == sectionId }) { "Unknown section $sectionId" }
        require(dao.exercises().any { it.id == exerciseId }) { "Unknown exercise $exerciseId" }
        require(targetSets >= 1 && targetReps >= 1) { "Sets and reps must be at least 1" }
        val item = RoutineExercise(nextId(dao.routineExercises().map { it.id }), exerciseId, targetSets, targetReps)
        dao.insertRoutineExercise(RoutineExerciseEntity(item.id, sectionId, exerciseId, targetSets, targetReps))
        return item
    }

    override fun deleteRoutine(id: Long) = dao.deleteRoutineCascade(id)

    override fun addMeasurementType(name: String, unit: MeasurementUnit): MeasurementType {
        require(name.isNotBlank()) { "Measurement name is empty" }
        val type = MeasurementType(nextId(dao.measurementTypes().map { it.id }), name.trim(), unit)
        dao.insertMeasurementType(MeasurementTypeEntity(type.id, type.name, unit.symbol))
        return type
    }

    override fun addMeasurementRecord(typeId: Long, date: LocalDate, value: Double): MeasurementRecord {
        require(dao.measurementTypes().any { it.id == typeId }) { "Unknown measurement $typeId" }
        require(value > 0) { "Value must be above 0" }
        val record = MeasurementRecord(nextId(dao.measurementRecords().map { it.id }), typeId, date, value)
        dao.insertMeasurementRecord(MeasurementRecordEntity(record.id, typeId, date.toString(), value))
        return record
    }

    override fun updateExercise(id: Long, name: String, categoryId: Long, notes: String?, type: com.fitnotesbetter.core.model.ExerciseType?) {
        require(dao.categories().any { it.id == categoryId }) { "Unknown category $categoryId" }
        require(dao.exercises().any { it.id == id }) { "Unknown exercise $id" }
        dao.updateExercise(id, name.trim(), categoryId, notes)
        if (type != null) dao.updateExerciseType(id, type.name)
    }

    override fun setExerciseDetails(id: Long, notes: String?, isFavourite: Boolean) {
        require(dao.exercises().any { it.id == id }) { "Unknown exercise $id" }
        dao.updateExerciseDetails(id, notes?.trim()?.takeIf { it.isNotEmpty() }, isFavourite)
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

    override fun addExercise(name: String, categoryId: Long, notes: String?, type: com.fitnotesbetter.core.model.ExerciseType, weightUnit: WeightUnit?): Exercise {
        require(dao.categories().any { it.id == categoryId }) { "Unknown category $categoryId" }
        val exercise = Exercise(nextId(dao.exercises().map { it.id }), name.trim(), categoryId, notes, isFavourite = false, type = type, weightUnit = weightUnit)
        dao.insertExercise(ExerciseEntity(exercise.id, exercise.name, exercise.categoryId, exercise.notes, exercise.isFavourite, type.name, weightUnit?.symbol))
        return exercise
    }

    override fun addGoal(exerciseId: Long, weight: Double, reps: Int, unit: WeightUnit, title: String?, startDate: LocalDate?): com.fitnotesbetter.core.goal.Goal {
        require(dao.exercises().any { it.id == exerciseId }) { "Unknown exercise $exerciseId" }
        require(weight > 0 && reps >= 1) { "Goal needs a weight above 0 and at least 1 rep" }
        val existing = dao.goals()
        val goal = com.fitnotesbetter.core.goal.Goal(
            id = nextId(existing.map { it.id }), exerciseId = exerciseId, typeId = 0, weight = weight, reps = reps,
            unit = unit, title = title?.trim()?.takeIf { it.isNotEmpty() }, startDate = startDate,
            sortOrder = existing.size,
        )
        dao.insertGoal(GoalEntity(goal.id, goal.exerciseId, goal.typeId, goal.weight, goal.reps, unit.symbol, goal.title,
            goal.startDate?.toString(), null, goal.sortOrder))
        return goal
    }

    override fun updateGoal(id: Long, weight: Double, reps: Int, title: String?): com.fitnotesbetter.core.goal.Goal {
        require(weight > 0 && reps >= 1) { "Goal needs a weight above 0 and at least 1 rep" }
        val current = dao.goals().firstOrNull { it.id == id } ?: throw IllegalArgumentException("Unknown goal $id")
        val cleanTitle = title?.trim()?.takeIf { it.isNotEmpty() }
        dao.insertGoal(current.copy(weight = weight, reps = reps, title = cleanTitle))
        return com.fitnotesbetter.core.goal.Goal(
            id = current.id, exerciseId = current.exerciseId, typeId = current.typeId, weight = weight, reps = reps,
            unit = WeightUnit.fromSymbol(current.unit) ?: WeightUnit.KG, title = cleanTitle,
            startDate = current.startDate?.let { LocalDate.parse(it) }, sortOrder = current.sortOrder,
        )
    }

    override fun deleteGoal(id: Long) {
        dao.deleteGoal(id)
    }

    override fun addBarbell(weight: Double, unit: WeightUnit): com.fitnotesbetter.core.equipment.Barbell {
        require(weight > 0) { "Bar weight must be above 0" }
        val bar = com.fitnotesbetter.core.equipment.Barbell(nextId(dao.barbells().map { it.id }), weight, unit)
        dao.insertBarbell(BarbellEntity(bar.id, bar.weight, unit.symbol, bar.exerciseId))
        return bar
    }

    override fun deleteBarbell(id: Long) {
        dao.deleteBarbell(id)
    }

    override fun addPlate(weight: Double, unit: WeightUnit, count: Int): com.fitnotesbetter.core.equipment.Plate {
        require(weight > 0 && count >= 0) { "Plate needs a weight above 0 and a count of 0 or more" }
        val existing = dao.plates()
        val plate = com.fitnotesbetter.core.equipment.Plate(nextId(existing.map { it.id }), weight, unit, count, enabled = true)
        dao.insertPlate(PlateEntity(plate.id, weight, unit.symbol, count, enabled = true, colourArgb = 0, widthRatio = 1.0, heightRatio = 1.0))
        return plate
    }

    override fun setPlateEnabled(id: Long, enabled: Boolean) {
        dao.updatePlateEnabled(id, enabled)
    }

    override fun deletePlate(id: Long) {
        dao.deletePlate(id)
    }

    override fun setExerciseWeightUnit(id: Long, unit: WeightUnit?) {
        require(dao.exercises().any { it.id == id }) { "Unknown exercise $id" }
        dao.updateExerciseWeightUnit(id, unit?.symbol)
    }

    override fun deleteSet(setId: Long) {
        dao.deleteSet(setId)
    }

    override fun setComplete(setId: Long, complete: Boolean) {
        dao.updateSetComplete(setId, complete)
    }

    override fun updateSet(setId: Long, weight: Double, reps: Int) {
        require(weight >= 0 && reps >= 0) { "Values must not be negative" }
        dao.updateSetValues(setId, weight, reps)
    }

    override fun addSet(
        exerciseId: Long, date: LocalDate, weight: Double, unit: WeightUnit, reps: Int,
        distance: Double, durationSeconds: Int,
    ): LoggedSet {
        require(dao.exercises().any { it.id == exerciseId }) { "Unknown exercise $exerciseId" }
        require(weight >= 0 && reps >= 0 && distance >= 0 && durationSeconds >= 0) { "Values must not be negative" }
        require(reps >= 1 || distance > 0 || durationSeconds > 0) { "A set needs reps, a distance or a duration" }
        val set = LoggedSet(nextId(dao.sets().map { it.id }), exerciseId, date, weight, unit, reps, isComplete = true, isPersonalRecord = false, distance = distance, durationSeconds = durationSeconds)
        dao.insertSet(SetEntity(set.id, exerciseId, date.toString(), weight, unit.symbol, reps, isComplete = true, isPersonalRecord = false, distance = distance, durationSeconds = durationSeconds))
        return set
    }

    override fun replaceAll(log: WorkoutLog) {
        dao.replaceAll(
            log.categories.map { CategoryEntity(it.id, it.name, it.colourArgb, it.sortOrder) },
            log.exercises.map { ExerciseEntity(it.id, it.name, it.categoryId, it.notes, it.isFavourite, it.type.name, it.weightUnit?.symbol) },
            log.sets.map {
                SetEntity(it.id, it.exerciseId, it.date.toString(), it.weight, it.unit.symbol, it.reps, it.isComplete, it.isPersonalRecord, it.distance, it.durationSeconds)
            },
            log.bodyWeights.map { BodyWeightEntity(it.id, it.date.toString(), it.weight, it.bodyFatPercent, it.comment) },
            log.routines.map { RoutineEntity(it.id, it.name, it.notes) },
            log.routines.flatMap { r -> r.sections.map { RoutineSectionEntity(it.id, r.id, it.name) } },
            log.routines.flatMap { r -> r.sections.flatMap { s -> s.exercises.map { RoutineExerciseEntity(it.id, s.id, it.exerciseId, it.targetSets, it.targetReps) } } },
            log.measurementTypes.map { MeasurementTypeEntity(it.id, it.name, it.unit.symbol) },
            log.measurementRecords.map { MeasurementRecordEntity(it.id, it.typeId, it.date.toString(), it.value) },
            log.barbells.map { BarbellEntity(it.id, it.weight, it.unit.symbol, it.exerciseId) },
            log.plates.map { PlateEntity(it.id, it.weight, it.unit.symbol, it.count, it.enabled, it.colourArgb, it.widthRatio, it.heightRatio) },
            log.goals.map {
                GoalEntity(it.id, it.exerciseId, it.typeId, it.weight, it.reps, it.unit.symbol, it.title,
                    it.startDate?.toString(), it.targetDate?.toString(), it.sortOrder)
            },
        )
    }

    private fun nextId(existing: List<Long>): Long = (existing.maxOrNull() ?: 0L) + 1L

    private fun typeOf(name: String): com.fitnotesbetter.core.model.ExerciseType =
        runCatching { com.fitnotesbetter.core.model.ExerciseType.valueOf(name) }
            .getOrDefault(com.fitnotesbetter.core.model.ExerciseType.WEIGHT_AND_REPS)
}
