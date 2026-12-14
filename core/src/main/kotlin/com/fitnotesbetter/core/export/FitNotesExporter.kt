package com.fitnotesbetter.core.export

import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import kotlin.math.roundToLong

/**
 * Writes a workout log as a FitNotes-style SQLite database, so the data can go back into FitNotes.
 * Write-only SQL goes through [SqlTarget], so the same code runs on the JVM and on Android.
 *
 * Unverified assumptions, based on the sample backup:
 * - metric_weight is a whole number in the unit given by settings.metric. Fractional weights are rounded
 *   and counted in [Result.roundedSets].
 * - training_log.unit uses 2 for kg and 3 for lb, matching the MeasurementUnit ids.
 */
object FitNotesExporter {

    /** Minimal write interface. Implement it over a SQLite connection. */
    interface SqlTarget {
        fun execute(sql: String, args: List<Any?> = emptyList())
        fun setUserVersion(version: Int)
    }

    data class Result(val roundedSets: Int)

    /** The schema version the sample backup was written with. */
    const val SCHEMA_VERSION = 22

    private val schema = listOf(
        "CREATE TABLE android_metadata (locale TEXT)",
        "INSERT INTO android_metadata VALUES ('en_US')",
        "CREATE TABLE Category(_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, colour INTEGER NOT NULL DEFAULT 0, sort_order INTEGER NOT NULL DEFAULT 0)",
        "CREATE TABLE exercise(_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, category_id INTEGER NOT NULL, exercise_type_id INTEGER NOT NULL DEFAULT 0, notes TEXT, weight_increment INTEGER, default_graph_id INTEGER, default_rest_time INTEGER, weight_unit_id INTEGER NOT NULL DEFAULT 0, is_favourite INTEGER NOT NULL DEFAULT 0)",
        "CREATE TABLE training_log (_id INTEGER PRIMARY KEY AUTOINCREMENT, exercise_id INTEGER NOT NULL, date DATE NOT NULL, metric_weight INTEGER NOT NULL, reps INTEGER NOT NULL, unit INTEGER NOT NULL DEFAULT 0, routine_section_exercise_set_id INTEGER NOT NULL DEFAULT 0, timer_auto_start INTEGER NOT NULL DEFAULT 0, is_personal_record INTEGER NOT NULL DEFAULT 0, is_personal_record_first INTEGER NOT NULL DEFAULT 0, is_complete INTEGER NOT NULL DEFAULT 0, is_pending_update INTEGER NOT NULL DEFAULT 0, distance INTEGER NOT NULL DEFAULT 0, duration_seconds INTEGER NOT NULL DEFAULT 0)",
        "CREATE TABLE Routine(_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, notes TEXT)",
        "CREATE TABLE RoutineSection(_id INTEGER PRIMARY KEY AUTOINCREMENT, routine_id INTEGER NOT NULL, name TEXT NOT NULL, sort_order INTEGER NOT NULL DEFAULT '0')",
        "CREATE TABLE RoutineSectionExercise(_id INTEGER PRIMARY KEY AUTOINCREMENT, routine_section_id INTEGER NOT NULL, exercise_id INTEGER NOT NULL, sort_order INTEGER NOT NULL DEFAULT 0, populate_sets_type INTEGER NOT NULL DEFAULT 0)",
        "CREATE TABLE RoutineSectionExerciseSet(_id INTEGER PRIMARY KEY AUTOINCREMENT, routine_section_exercise_id INTEGER NOT NULL, metric_weight INTEGER NOT NULL, reps INTEGER NOT NULL, sort_order INTEGER NOT NULL DEFAULT 0, distance INTEGER NOT NULL DEFAULT 0, duration_seconds INTEGER NOT NULL DEFAULT 0, unit INTEGER NOT NULL DEFAULT 0)",
        "CREATE TABLE WorkoutComment (_id INTEGER PRIMARY KEY AUTOINCREMENT, date TEXT NOT NULL, comment TEXT NOT NULL)",
        "CREATE TABLE BodyWeight (_id INTEGER PRIMARY KEY AUTOINCREMENT, date TEXT NOT NULL, body_weight_metric REAL NOT NULL, body_fat REAL NOT NULL, comments TEXT)",
        "CREATE TABLE MeasurementUnit (_id INTEGER PRIMARY KEY AUTOINCREMENT, type INTEGER NOT NULL DEFAULT 0, long_name TEXT NOT NULL, short_name TEXT NOT NULL)",
        "CREATE TABLE Measurement (_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, unit_id INTEGER NOT NULL DEFAULT 0, goal_type INTEGER NOT NULL DEFAULT 0, goal_value REAL NOT NULL DEFAULT 0, custom INTEGER NOT NULL DEFAULT 0, enabled INTEGER NOT NULL DEFAULT 0, sort_order INTEGER NOT NULL DEFAULT 0)",
        "CREATE TABLE MeasurementRecord (_id INTEGER PRIMARY KEY AUTOINCREMENT, measurement_id INTEGER NOT NULL, date TEXT NOT NULL, time TEXT NOT NULL, value REAL NOT NULL, comment TEXT)",
        "CREATE TABLE Barbell (_id INTEGER PRIMARY KEY AUTOINCREMENT, weight REAL NOT NULL, unit INTEGER NOT NULL DEFAULT 0, exercise_id INTEGER NOT NULL DEFAULT 0)",
        "CREATE TABLE Plate (_id INTEGER PRIMARY KEY AUTOINCREMENT, weight REAL NOT NULL, unit INTEGER NOT NULL DEFAULT 0, count INTEGER NOT NULL DEFAULT 0, enabled INTEGER NOT NULL DEFAULT 0, colour INTEGER NOT NULL DEFAULT 0, width_ratio REAL NOT NULL DEFAULT 1, height_ratio REAL NOT NULL DEFAULT 1)",
        "CREATE TABLE Goal (_id INTEGER PRIMARY KEY AUTOINCREMENT, type_id INTEGER NOT NULL, exercise_id INTEGER NOT NULL, metric_weight INTEGER NOT NULL, reps INTEGER NOT NULL, unit INTEGER NOT NULL, title TEXT, target_date TEXT, sort_order INTEGER NOT NULL DEFAULT 0, distance INTEGER NOT NULL DEFAULT 0, duration_seconds INTEGER NOT NULL DEFAULT 0, start_date TEXT)",
        "CREATE TABLE settings (_id INTEGER PRIMARY KEY AUTOINCREMENT, metric INTEGER NOT NULL DEFAULT 0, first_day_of_week INTEGER NOT NULL DEFAULT 0, selected_navigation_item_id INTEGER NOT NULL DEFAULT 0, weight_increment INTEGER NOT NULL DEFAULT 0)",
    )

    private val measurementUnitIds = mapOf("kg" to 2L, "lb" to 3L, "cm" to 4L, "in" to 5L, "%" to 6L)

    /** FitNotes stores equipment units as 0 for kg and 1 for lb. */
    private fun unitCode(unit: WeightUnit): Long = if (unit == WeightUnit.LB) 1L else 0L

    fun export(log: WorkoutLog, weightUnit: WeightUnit, target: SqlTarget): Result {
        schema.forEach { target.execute(it) }
        target.setUserVersion(SCHEMA_VERSION)

        target.execute("INSERT INTO settings(_id, metric, first_day_of_week, selected_navigation_item_id, weight_increment) VALUES (1, ?, 1, -1, 0)",
            listOf(if (weightUnit == WeightUnit.KG) 1 else 0))

        log.categories.forEach {
            target.execute("INSERT INTO Category(_id, name, colour, sort_order) VALUES (?, ?, ?, ?)", listOf(it.id, it.name, it.colourArgb, it.sortOrder))
        }
        log.exercises.forEach {
            target.execute(
                "INSERT INTO exercise(_id, name, category_id, notes, is_favourite, exercise_type_id) VALUES (?, ?, ?, ?, ?, ?)",
                listOf(it.id, it.name, it.categoryId, it.notes, if (it.isFavourite) 1 else 0, it.type.code),
            )
        }

        var rounded = 0
        log.sets.forEach { set ->
            val whole = set.weight.roundToLong()
            if (whole.toDouble() != set.weight) rounded++
            target.execute(
                "INSERT INTO training_log(_id, exercise_id, date, metric_weight, reps, unit, is_personal_record, is_complete, distance, duration_seconds) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                listOf(set.id, set.exerciseId, set.date.toString(), whole, set.reps, if (set.unit == WeightUnit.KG) 2 else 3,
                    if (set.isPersonalRecord) 1 else 0, if (set.isComplete) 1 else 0, Math.round(set.distance), set.durationSeconds),
            )
        }

        log.bodyWeights.forEach {
            target.execute(
                "INSERT INTO BodyWeight(_id, date, body_weight_metric, body_fat, comments) VALUES (?, ?, ?, ?, ?)",
                listOf(it.id, it.date.toString(), it.weight, it.bodyFatPercent, it.comment),
            )
        }

        log.routines.forEach { routine ->
            target.execute("INSERT INTO Routine(_id, name, notes) VALUES (?, ?, ?)", listOf(routine.id, routine.name, routine.notes))
            routine.sections.forEachIndexed { si, section ->
                target.execute("INSERT INTO RoutineSection(_id, routine_id, name, sort_order) VALUES (?, ?, ?, ?)",
                    listOf(section.id, routine.id, section.name, si))
                section.exercises.forEachIndexed { ei, ex ->
                    target.execute("INSERT INTO RoutineSectionExercise(_id, routine_section_id, exercise_id, sort_order) VALUES (?, ?, ?, ?)",
                        listOf(ex.id, section.id, ex.exerciseId, ei))
                    repeat(ex.targetSets) { k ->
                        target.execute("INSERT INTO RoutineSectionExerciseSet(routine_section_exercise_id, metric_weight, reps, sort_order) VALUES (?, 0, ?, ?)",
                            listOf(ex.id, ex.targetReps, k))
                    }
                }
            }
        }

        measurementUnitIds.forEach { (symbol, id) ->
            target.execute("INSERT INTO MeasurementUnit(_id, type, long_name, short_name) VALUES (?, 0, ?, ?)", listOf(id, symbol, symbol))
        }
        log.measurementTypes.forEach {
            target.execute("INSERT INTO Measurement(_id, name, unit_id, custom, enabled) VALUES (?, ?, ?, 1, 1)",
                listOf(it.id, it.name, measurementUnitIds[it.unit.symbol]))
        }
        log.measurementRecords.forEach {
            target.execute("INSERT INTO MeasurementRecord(_id, measurement_id, date, time, value) VALUES (?, ?, ?, '00:00', ?)",
                listOf(it.id, it.typeId, it.date.toString(), it.value))
        }

        log.barbells.forEach {
            target.execute("INSERT INTO Barbell(_id, weight, unit, exercise_id) VALUES (?, ?, ?, ?)",
                listOf(it.id, it.weight, unitCode(it.unit), it.exerciseId))
        }
        log.plates.forEach {
            target.execute(
                "INSERT INTO Plate(_id, weight, unit, count, enabled, colour, width_ratio, height_ratio) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                listOf(it.id, it.weight, unitCode(it.unit), it.count, if (it.enabled) 1 else 0, it.colourArgb,
                    it.widthRatio, it.heightRatio),
            )
        }

        log.goals.forEach {
            target.execute(
                "INSERT INTO Goal(_id, type_id, exercise_id, metric_weight, reps, unit, title, target_date, sort_order, start_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                listOf(it.id, it.typeId, it.exerciseId, Math.round(it.weight), it.reps, unitCode(it.unit), it.title,
                    it.targetDate?.toString(), it.sortOrder, it.startDate?.toString()),
            )
        }

        return Result(rounded)
    }
}
