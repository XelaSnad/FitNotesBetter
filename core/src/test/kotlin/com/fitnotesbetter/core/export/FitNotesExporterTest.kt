package com.fitnotesbetter.core.export

import com.fitnotesbetter.core.backup.FitNotesBackupReader
import com.fitnotesbetter.core.backup.SqliteFileSource
import com.fitnotesbetter.core.measure.MeasurementRecord
import com.fitnotesbetter.core.measure.MeasurementType
import com.fitnotesbetter.core.measure.MeasurementUnit
import com.fitnotesbetter.core.model.BodyWeightEntry
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import com.fitnotesbetter.core.routine.Routine
import com.fitnotesbetter.core.routine.RoutineExercise
import com.fitnotesbetter.core.routine.RoutineSection
import java.io.File
import java.nio.file.Files
import java.sql.DriverManager
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class FitNotesExporterTest {

    /** JVM SQL target for tests. Production on Android uses SQLiteDatabase. */
    private class JdbcTarget(file: File) : FitNotesExporter.SqlTarget, AutoCloseable {
        private val conn = DriverManager.getConnection("jdbc:sqlite:${file.absolutePath}")
        override fun execute(sql: String, args: List<Any?>) {
            conn.prepareStatement(sql).use { ps ->
                args.forEachIndexed { i, v -> ps.setObject(i + 1, v) }
                ps.executeUpdate()
            }
        }
        override fun setUserVersion(version: Int) {
            conn.createStatement().use { it.execute("PRAGMA user_version = $version") }
        }
        override fun close() = conn.close()
    }

    private val log = WorkoutLog(
        categories = listOf(Category(1, "Chest", -4179669, 0)),
        exercises = listOf(Exercise(1, "Bench, \"Flat\"", 1, "Pause", true)),
        sets = listOf(
            LoggedSet(1, 1, LocalDate.of(2026, 8, 5), 80.0, WeightUnit.KG, 8, true, true),
            LoggedSet(2, 1, LocalDate.of(2026, 8, 5), 135.0, WeightUnit.LB, 5, false, false),
        ),
        bodyWeights = listOf(BodyWeightEntry(1, LocalDate.of(2026, 8, 6), 81.0, 14.5, "AM")),
        routines = listOf(Routine(1, "Push", "Heavy", listOf(RoutineSection(1, "Main", listOf(RoutineExercise(1, 1, 3, 8)))))),
        measurementTypes = listOf(MeasurementType(1, "Waist", MeasurementUnit.CM)),
        measurementRecords = listOf(MeasurementRecord(1, 1, LocalDate.of(2026, 12, 1), 84.5)),
    )

    @Test
    fun exportedFileReadsBackThroughTheImporter() {
        val file = Files.createTempFile("fn-export", ".fitnotes").toFile().apply { delete(); deleteOnExit() }
        val result = JdbcTarget(file).use { FitNotesExporter.export(log, WeightUnit.KG, it) }
        assertEquals(0, result.roundedSets)

        val back = SqliteFileSource.open(file).use { FitNotesBackupReader.read(it) }
        assertEquals(WeightUnit.KG, back.weightUnit)
        assertEquals(listOf("Chest"), back.categories.map { it.name })
        assertEquals("Bench, \"Flat\"", back.exercises.single().name)
        assertEquals("Pause", back.exercises.single().notes)
        assertEquals(listOf(80.0, 135.0), back.sets.map { it.weight })
        assertEquals(listOf(WeightUnit.KG, WeightUnit.LB), back.sets.map { it.unit })
        assertEquals(81.0, back.bodyWeights.single().weight)
        assertEquals("Push", back.routines.single().name)
        assertEquals(3, back.routines.single().sections.single().exercises.single().targetSets)
        assertEquals(listOf("Waist"), back.measurementTypes.map { it.name })
        assertEquals(84.5, back.measurementRecords.single().value)
    }

    @Test
    fun barbellsAndPlatesReadBackThroughTheImporter() {
        val equipment = log.copy(
            barbells = listOf(
                com.fitnotesbetter.core.equipment.Barbell(1, 20.0, WeightUnit.KG),
                com.fitnotesbetter.core.equipment.Barbell(2, 45.0, WeightUnit.LB, exerciseId = 1),
            ),
            plates = listOf(
                com.fitnotesbetter.core.equipment.Plate(1, 20.0, WeightUnit.KG, 20, true, -14057287, 1.0, 1.0),
                com.fitnotesbetter.core.equipment.Plate(2, 1.25, WeightUnit.KG, 20, false, -8418163, 0.25, 0.25),
                com.fitnotesbetter.core.equipment.Plate(3, 45.0, WeightUnit.LB, 20, true, -14057287, 1.0, 1.0),
            ),
        )
        val file = Files.createTempFile("fn-equipment", ".fitnotes").toFile().apply { delete(); deleteOnExit() }
        JdbcTarget(file).use { FitNotesExporter.export(equipment, WeightUnit.KG, it) }

        val back = SqliteFileSource.open(file).use { FitNotesBackupReader.read(it) }
        assertEquals(listOf(20.0, 45.0), back.barbells.map { it.weight })
        assertEquals(listOf(WeightUnit.KG, WeightUnit.LB), back.barbells.map { it.unit })
        assertEquals(1L, back.barbells[1].exerciseId)
        assertEquals(listOf(true, false, true), back.plates.map { it.enabled })
        assertEquals(listOf(WeightUnit.KG, WeightUnit.KG, WeightUnit.LB), back.plates.map { it.unit })
        assertEquals(20, back.plates.first().count)
        assertEquals(-14057287, back.plates.first().colourArgb)
        assertEquals(0.25, back.plates[1].widthRatio)
        assertEquals(0, back.skippedTables.keys.count { it == "Barbell" || it == "Plate" })
    }

    @Test
    fun goalsReadBackThroughTheImporter() {
        val withGoal = log.copy(goals = listOf(
            com.fitnotesbetter.core.goal.Goal(1, exerciseId = 1, typeId = 0, weight = 100.0, reps = 5,
                unit = WeightUnit.KG, title = "Bench 100", startDate = LocalDate.of(2026, 9, 1), targetDate = LocalDate.of(2027, 1, 1), sortOrder = 2),
        ))
        val file = Files.createTempFile("fn-goal", ".fitnotes").toFile().apply { delete(); deleteOnExit() }
        JdbcTarget(file).use { FitNotesExporter.export(withGoal, WeightUnit.KG, it) }

        val back = SqliteFileSource.open(file).use { FitNotesBackupReader.read(it) }
        val goal = back.goals.single()
        assertEquals(100.0, goal.weight)
        assertEquals(5, goal.reps)
        assertEquals(WeightUnit.KG, goal.unit)
        assertEquals("Bench 100", goal.title)
        assertEquals(LocalDate.of(2026, 9, 1), goal.startDate)
        assertEquals(LocalDate.of(2027, 1, 1), goal.targetDate)
        assertEquals(2, goal.sortOrder)
    }

    @Test
    fun exerciseTypesAndCardioFieldsReadBack() {
        val typed = WorkoutLog(
            categories = listOf(Category(1, "Cardio", 0, 0)),
            exercises = listOf(
                Exercise(1, "Cycling", 1, null, false, com.fitnotesbetter.core.model.ExerciseType.DISTANCE_AND_TIME),
                Exercise(2, "Plank", 1, null, false, com.fitnotesbetter.core.model.ExerciseType.TIME),
            ),
            sets = listOf(
                LoggedSet(1, 1, LocalDate.of(2026, 12, 1), 0.0, WeightUnit.KG, 0, true, false, distance = 5000.0, durationSeconds = 1200),
                LoggedSet(2, 2, LocalDate.of(2026, 12, 1), 0.0, WeightUnit.KG, 0, true, false, durationSeconds = 60),
            ),
        )
        val file = Files.createTempFile("fn-types", ".fitnotes").toFile().apply { delete(); deleteOnExit() }
        JdbcTarget(file).use { FitNotesExporter.export(typed, WeightUnit.KG, it) }

        val back = SqliteFileSource.open(file).use { FitNotesBackupReader.read(it) }
        assertEquals(
            listOf(com.fitnotesbetter.core.model.ExerciseType.DISTANCE_AND_TIME, com.fitnotesbetter.core.model.ExerciseType.TIME),
            back.exercises.map { it.type },
        )
        assertEquals(listOf(5000.0, 0.0), back.sets.map { it.distance })
        assertEquals(listOf(1200, 60), back.sets.map { it.durationSeconds })
    }

    @Test
    fun countsFractionalWeightsThatAreRounded() {
        val file = Files.createTempFile("fn-export", ".fitnotes").toFile().apply { delete(); deleteOnExit() }
        val withHalf = log.copy(sets = listOf(LoggedSet(1, 1, LocalDate.of(2026, 8, 5), 82.5, WeightUnit.KG, 8, true, false)))
        val result = JdbcTarget(file).use { FitNotesExporter.export(withHalf, WeightUnit.KG, it) }
        assertEquals(1, result.roundedSets)
    }
}
