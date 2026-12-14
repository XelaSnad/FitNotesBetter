package com.fitnotesbetter.core.backup

import com.fitnotesbetter.core.equipment.Barbell
import com.fitnotesbetter.core.equipment.Plate
import com.fitnotesbetter.core.measure.MeasurementRecord
import com.fitnotesbetter.core.measure.MeasurementType
import com.fitnotesbetter.core.measure.MeasurementUnit
import com.fitnotesbetter.core.model.Backup
import com.fitnotesbetter.core.routine.Routine
import com.fitnotesbetter.core.routine.RoutineExercise
import com.fitnotesbetter.core.routine.RoutineSection
import com.fitnotesbetter.core.model.BodyWeightEntry
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutComment
import java.time.LocalDate

/**
 * Maps FitNotes tables to the domain model. Columns added in later FitNotes versions are
 * optional: when one is missing, the column's default from the FitNotes schema is used.
 */
object FitNotesBackupReader {

    /** Tables this version imports. Any other table with rows is reported in [Backup.skippedTables]. */
    private val importedTables = setOf(
        "Category", "exercise", "training_log", "BodyWeight", "WorkoutComment", "settings",
        "Routine", "RoutineSection", "RoutineSectionExercise", "RoutineSectionExerciseSet",
        "Measurement", "MeasurementRecord", "MeasurementUnit", "Barbell", "Plate", "Goal",
    )

    /** SQLite and Android bookkeeping tables. They never hold user data. */
    private val internalTables = setOf("android_metadata", "sqlite_sequence")

    /** Every FitNotes table we know of. Used to report what was not imported. */
    private val knownTables = importedTables + setOf(
        "android_metadata", "sqlite_sequence", "Comment", "WorkoutGroup",
        "WorkoutGroupExercise", "WorkoutTime", "ExerciseGraphFavourite", "RepMaxGridFavourite",
    )

    fun read(source: TableSource): Backup {
        val settings = source.rows("settings").firstOrNull()
        val weightUnit = if (settings == null || settings.long("metric", 1L) == 1L) WeightUnit.KG else WeightUnit.LB

        val categories = source.rows("Category").map { row ->
            Category(
                id = row.long("_id"),
                name = row.string("name") ?: "",
                colourArgb = row.long("colour", 0L).toInt(),
                sortOrder = row.long("sort_order", 0L).toInt(),
            )
        }

        val exercises = source.rows("exercise").map { row ->
            Exercise(
                id = row.long("_id"),
                name = row.string("name") ?: "",
                categoryId = row.long("category_id"),
                notes = row.string("notes")?.takeIf { it.isNotBlank() },
                isFavourite = row.long("is_favourite", 0L) != 0L,
                type = com.fitnotesbetter.core.model.ExerciseType.fromCode(row.long("exercise_type_id", 0L))
                    ?: com.fitnotesbetter.core.model.ExerciseType.WEIGHT_AND_REPS,
            )
        }

        val sets = source.rows("training_log").map { row ->
            LoggedSet(
                id = row.long("_id"),
                exerciseId = row.long("exercise_id"),
                date = parseDate(row.string("date")),
                weight = row.long("metric_weight", 0L).toDouble(),
                unit = unitFromCode(row.long("unit", 0L)) ?: weightUnit,
                reps = row.long("reps", 0L).toInt(),
                isComplete = row.long("is_complete", 0L) != 0L,
                isPersonalRecord = row.long("is_personal_record", 0L) != 0L,
                distance = row.double("distance", 0.0),
                durationSeconds = row.long("duration_seconds", 0L).toInt(),
            )
        }

        val bodyWeights = source.rows("BodyWeight").map { row ->
            BodyWeightEntry(
                id = row.long("_id"),
                date = parseDate(row.string("date")),
                weight = row.double("body_weight_metric", 0.0),
                bodyFatPercent = row.double("body_fat", 0.0),
                comment = row.string("comments")?.takeIf { it.isNotBlank() },
            )
        }

        val workoutComments = source.rows("WorkoutComment").map { row ->
            WorkoutComment(
                id = row.long("_id"),
                date = parseDate(row.string("date")),
                text = row.string("comment") ?: "",
            )
        }

        val measurementUnits = source.rows("MeasurementUnit").associate { row ->
            row.long("_id") to row.string("short_name").orEmpty()
        }
        val measurementTypes = source.rows("Measurement").mapNotNull { row ->
            val unit = measurementUnits[row.long("unit_id", 0L)]?.let { MeasurementUnit.fromSymbol(it) }
            // Skip units we can't represent yet (kg, lb are body weight, handled elsewhere).
            unit?.let { MeasurementType(row.long("_id"), row.string("name") ?: "", it) }
        }
        val typeIds = measurementTypes.map { it.id }.toSet()
        val measurementRecords = source.rows("MeasurementRecord").mapNotNull { row ->
            val typeId = row.long("measurement_id")
            if (typeId !in typeIds) return@mapNotNull null
            MeasurementRecord(
                id = row.long("_id"),
                typeId = typeId,
                date = parseDate(row.string("date")),
                value = row.double("value", 0.0),
            )
        }

        val barbells = source.rows("Barbell").map { row ->
            Barbell(
                id = row.long("_id"),
                weight = row.double("weight", 0.0),
                unit = if (row.long("unit", 0L) == 1L) WeightUnit.LB else WeightUnit.KG,
                exerciseId = row.long("exercise_id", 0L),
            )
        }
        val plates = source.rows("Plate").map { row ->
            Plate(
                id = row.long("_id"),
                weight = row.double("weight", 0.0),
                unit = if (row.long("unit", 0L) == 1L) WeightUnit.LB else WeightUnit.KG,
                count = row.long("count", 0L).toInt(),
                enabled = row.long("enabled", 0L) != 0L,
                colourArgb = row.long("colour", 0L).toInt(),
                widthRatio = row.double("width_ratio", 1.0),
                heightRatio = row.double("height_ratio", 1.0),
            )
        }

        val goals = source.rows("Goal").map { row ->
            com.fitnotesbetter.core.goal.Goal(
                id = row.long("_id"),
                exerciseId = row.long("exercise_id"),
                typeId = row.long("type_id", 0L),
                weight = row.long("metric_weight", 0L).toDouble(),
                reps = row.long("reps", 0L).toInt(),
                unit = unitFromCode(row.long("unit", 0L)) ?: weightUnit,
                title = row.string("title")?.takeIf { it.isNotBlank() },
                startDate = row.string("start_date")?.takeIf { it.isNotBlank() }?.let { parseDate(it) },
                targetDate = row.string("target_date")?.takeIf { it.isNotBlank() }?.let { parseDate(it) },
                sortOrder = row.long("sort_order", 0L).toInt(),
            )
        }

        val skipped = knownTables
            .filter { it !in importedTables && it !in internalTables }
            .associateWith { source.rows(it).size }
            .filterValues { it > 0 }
            .toSortedMap()

        return Backup(
            weightUnit = weightUnit,
            categories = categories,
            exercises = exercises,
            sets = sets,
            bodyWeights = bodyWeights,
            workoutComments = workoutComments,
            skippedTables = skipped,
            routines = readRoutines(source),
            measurementTypes = measurementTypes,
            measurementRecords = measurementRecords,
            barbells = barbells,
            plates = plates,
            goals = goals,
        )
    }

    /**
     * Routines from the Routine, RoutineSection, RoutineSectionExercise and RoutineSectionExerciseSet tables.
     * Target sets is the number of set rows; target reps is the reps of the first set.
     */
    private fun readRoutines(source: TableSource): List<Routine> {
        val setsByRoutineExercise = source.rows("RoutineSectionExerciseSet")
            .groupBy { it.long("routine_section_exercise_id") }
        val exercisesBySection = source.rows("RoutineSectionExercise")
            .sortedWith(compareBy({ it.long("sort_order", 0L) }, { it.long("_id") }))
            .groupBy { it.long("routine_section_id") }
        val sectionsByRoutine = source.rows("RoutineSection")
            .sortedWith(compareBy({ it.long("sort_order", 0L) }, { it.long("_id") }))
            .groupBy { it.long("routine_id") }

        return source.rows("Routine").map { routine ->
            val id = routine.long("_id")
            Routine(
                id = id,
                name = routine.string("name") ?: "",
                notes = routine.string("notes")?.takeIf { it.isNotBlank() },
                sections = (sectionsByRoutine[id] ?: emptyList()).map { section ->
                    val sectionId = section.long("_id")
                    RoutineSection(
                        id = sectionId,
                        name = section.string("name") ?: "",
                        exercises = (exercisesBySection[sectionId] ?: emptyList()).map { ex ->
                            val sets = setsByRoutineExercise[ex.long("_id")] ?: emptyList()
                            RoutineExercise(
                                id = ex.long("_id"),
                                exerciseId = ex.long("exercise_id"),
                                targetSets = sets.size.coerceAtLeast(1),
                                targetReps = sets.firstOrNull()?.long("reps", 1L)?.toInt()?.coerceAtLeast(1) ?: 1,
                            )
                        },
                    )
                },
            )
        }
    }

    /**
     * training_log.unit. 0 means "follow the global setting", which is every row in the sample backup.
     * 2 and 3 match the MeasurementUnit ids for kg and lb. This mapping is inferred, not confirmed.
     */
    private fun unitFromCode(code: Long): WeightUnit? = when (code) {
        2L -> WeightUnit.KG
        3L -> WeightUnit.LB
        else -> null
    }

    /** FitNotes stores dates as ISO text (yyyy-MM-dd). Anything longer is cut to the date part. */
    private fun parseDate(value: String?): LocalDate =
        LocalDate.parse(requireNotNull(value) { "Missing date" }.take(10))

    private fun Map<String, Any?>.string(column: String): String? = this[column]?.toString()

    private fun Map<String, Any?>.long(column: String, default: Long? = null): Long {
        val value = this[column] ?: default ?: throw IllegalStateException("Missing column $column")
        return when (value) {
            is Number -> value.toLong()
            else -> value.toString().toLong()
        }
    }

    private fun Map<String, Any?>.double(column: String, default: Double): Double =
        (this[column] as? Number)?.toDouble() ?: default
}
