package com.fitnotesbetter.core.csv

import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate

/**
 * CSV format for workout sets, one row per set. Exercises and categories are written by name so
 * the file stays readable and can be imported into another app. Columns:
 *
 *   date,category,exercise,weight,unit,reps
 *
 * - date: ISO yyyy-MM-dd
 * - weight: decimal number, in the unit given by [unit] (kg or lb)
 * - reps: non-negative integer
 *
 * Fields follow RFC 4180. Commas, quotes and newlines are quoted, and quotes are doubled.
 */
object WorkoutCsv {

    val HEADER = listOf("date", "category", "exercise", "weight", "unit", "reps")

    data class ImportResult(
        val log: WorkoutLog,
        /** Problems found, each with its line number. Rows that have a problem are skipped. */
        val errors: List<String>,
    )

    fun write(log: WorkoutLog): String {
        val categoryName = log.categories.associate { it.id to it.name }
        val exercise = log.exercises.associateBy { it.id }
        val out = StringBuilder()
        out.appendRow(HEADER)
        log.sets
            .sortedWith(compareBy<LoggedSet> { it.date }.thenBy { it.id })
            .forEach { set ->
                val ex = exercise[set.exerciseId]
                out.appendRow(
                    listOf(
                        set.date.toString(),
                        categoryName[ex?.categoryId].orEmpty(),
                        ex?.name.orEmpty(),
                        formatWeight(set.weight),
                        set.unit.symbol,
                        set.reps.toString(),
                    ),
                )
            }
        return out.toString()
    }

    /**
     * Parses [text] into a [WorkoutLog]. Categories and exercises that do not exist yet are created.
     * Ids are assigned in order of first appearance, starting at 1.
     */
    fun read(text: String): ImportResult {
        val rows = parse(text)
        val errors = mutableListOf<String>()
        if (rows.isEmpty()) return ImportResult(WorkoutLog(emptyList(), emptyList(), emptyList()), listOf("File is empty"))

        val header = rows.first().map { it.trim().lowercase() }
        if (header != HEADER) {
            return ImportResult(
                WorkoutLog(emptyList(), emptyList(), emptyList()),
                listOf("Header must be ${HEADER.joinToString(",")}, found ${header.joinToString(",")}"),
            )
        }

        val categories = mutableListOf<Category>()
        val categoryIds = mutableMapOf<String, Long>()
        val exercises = mutableListOf<Exercise>()
        val exerciseIds = mutableMapOf<Pair<Long, String>, Long>()
        val sets = mutableListOf<LoggedSet>()

        rows.drop(1).forEachIndexed { index, cols ->
            val lineNo = index + 2
            if (cols.all { it.isBlank() }) return@forEachIndexed
            if (cols.size != HEADER.size) {
                errors += "Line $lineNo: expected ${HEADER.size} columns, found ${cols.size}"
                return@forEachIndexed
            }
            val date = runCatching { LocalDate.parse(cols[0].trim()) }.getOrNull()
            val categoryName = cols[1].trim()
            val exerciseName = cols[2].trim()
            val weight = cols[3].trim().toDoubleOrNull()
            val unit = WeightUnit.fromSymbol(cols[4])
            val reps = cols[5].trim().toIntOrNull()
            when {
                date == null -> errors += "Line $lineNo: invalid date '${cols[0]}'"
                exerciseName.isEmpty() -> errors += "Line $lineNo: exercise name is empty"
                weight == null || weight < 0 -> errors += "Line $lineNo: invalid weight '${cols[3]}'"
                unit == null -> errors += "Line $lineNo: unit must be kg or lb, found '${cols[4]}'"
                reps == null || reps < 0 -> errors += "Line $lineNo: invalid reps '${cols[5]}'"
                else -> {
                    val categoryId = categoryIds.getOrPut(categoryName) {
                        val id = categories.size + 1L
                        categories += Category(id, categoryName, colourArgb = 0, sortOrder = categories.size)
                        id
                    }
                    val exerciseId = exerciseIds.getOrPut(categoryId to exerciseName) {
                        val id = exercises.size + 1L
                        exercises += Exercise(id, exerciseName, categoryId, notes = null, isFavourite = false)
                        id
                    }
                    sets += LoggedSet(
                        id = sets.size + 1L,
                        exerciseId = exerciseId,
                        date = date,
                        weight = weight,
                        unit = unit,
                        reps = reps,
                        isComplete = true,
                        isPersonalRecord = false,
                    )
                }
            }
        }
        return ImportResult(WorkoutLog(categories, exercises, sets), errors)
    }

    /**
     * Adds the rows of [imported] to [existing]. Categories and exercises are matched by name, so an exercise that
     * already exists is reused and new ones get new ids. Sets are appended with new ids. Nothing else in [existing]
     * changes. Sets whose exercise is missing from [imported] are skipped.
     */
    fun merge(existing: WorkoutLog, imported: WorkoutLog): WorkoutLog {
        val categories = existing.categories.toMutableList()
        val categoryIdByName = existing.categories.associate { it.name to it.id }.toMutableMap()
        val existingCategoryName = existing.categories.associate { it.id to it.name }
        val exercises = existing.exercises.toMutableList()
        val exerciseIdByKey = existing.exercises
            .associate { (existingCategoryName[it.categoryId].orEmpty() to it.name) to it.id }
            .toMutableMap()
        val importedCategoryName = imported.categories.associate { it.id to it.name }

        val mergedExerciseId = mutableMapOf<Long, Long>()
        imported.exercises.forEach { ex ->
            val categoryName = importedCategoryName[ex.categoryId].orEmpty()
            val key = categoryName to ex.name
            val id = exerciseIdByKey.getOrPut(key) {
                val categoryId = categoryIdByName.getOrPut(categoryName) {
                    val newId = (categories.maxOfOrNull { it.id } ?: 0L) + 1L
                    categories += Category(newId, categoryName, colourArgb = 0, sortOrder = categories.size)
                    newId
                }
                val newId = (exercises.maxOfOrNull { it.id } ?: 0L) + 1L
                exercises += Exercise(newId, ex.name, categoryId, notes = ex.notes, isFavourite = ex.isFavourite)
                newId
            }
            mergedExerciseId[ex.id] = id
        }

        var nextSetId = (existing.sets.maxOfOrNull { it.id } ?: 0L) + 1L
        val sets = existing.sets.toMutableList()
        imported.sets.forEach { set ->
            val exerciseId = mergedExerciseId[set.exerciseId] ?: return@forEach
            sets += set.copy(id = nextSetId++, exerciseId = exerciseId)
        }
        return existing.copy(categories = categories, exercises = exercises, sets = sets)
    }

    private fun formatWeight(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()

    internal fun StringBuilder.appendRow(fields: List<String>) {
        fields.forEachIndexed { i, field ->
            if (i > 0) append(',')
            append(escape(field))
        }
        append('\n')
    }

    internal fun escape(field: String): String =
        if (field.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + field.replace("\"", "\"\"") + "\""
        } else {
            field
        }

    /** RFC 4180 parser. Accepts LF or CRLF line endings and quoted fields with embedded newlines. */
    internal fun parse(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        var fieldStarted = false
        while (i < text.length) {
            val c = text[i]
            when {
                inQuotes -> when {
                    c == '"' && i + 1 < text.length && text[i + 1] == '"' -> { field.append('"'); i++ }
                    c == '"' -> inQuotes = false
                    else -> field.append(c)
                }
                c == '"' -> { inQuotes = true; fieldStarted = true }
                c == ',' -> { row += field.toString(); field.setLength(0); fieldStarted = false }
                c == '\r' -> { /* handled with the following \n */ }
                c == '\n' -> {
                    row += field.toString(); field.setLength(0)
                    rows += row; row = mutableListOf(); fieldStarted = false
                }
                else -> { field.append(c); fieldStarted = true }
            }
            i++
        }
        if (inQuotes) throw IllegalArgumentException("Unterminated quoted field at end of file")
        if (fieldStarted || row.isNotEmpty()) {
            row += field.toString()
            rows += row
        }
        return rows
    }
}
