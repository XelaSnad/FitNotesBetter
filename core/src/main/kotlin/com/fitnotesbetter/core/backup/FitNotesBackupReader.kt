package com.fitnotesbetter.core.backup

import com.fitnotesbetter.core.model.Backup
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
    )

    /** SQLite and Android bookkeeping tables. They never hold user data. */
    private val internalTables = setOf("android_metadata", "sqlite_sequence")

    /** Every FitNotes table we know of. Used to report what was not imported. */
    private val knownTables = importedTables + setOf(
        "android_metadata", "sqlite_sequence", "Routine", "RoutineSection",
        "RoutineSectionExercise", "RoutineSectionExerciseSet", "Comment", "WorkoutGroup",
        "WorkoutGroupExercise", "WorkoutTime", "ExerciseGraphFavourite", "Goal", "Barbell",
        "Plate", "MeasurementUnit", "Measurement", "MeasurementRecord", "RepMaxGridFavourite",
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
        )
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
