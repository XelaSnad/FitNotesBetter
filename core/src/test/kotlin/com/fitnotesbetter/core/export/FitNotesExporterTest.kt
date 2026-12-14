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
    fun countsFractionalWeightsThatAreRounded() {
        val file = Files.createTempFile("fn-export", ".fitnotes").toFile().apply { delete(); deleteOnExit() }
        val withHalf = log.copy(sets = listOf(LoggedSet(1, 1, LocalDate.of(2026, 8, 5), 82.5, WeightUnit.KG, 8, true, false)))
        val result = JdbcTarget(file).use { FitNotesExporter.export(withHalf, WeightUnit.KG, it) }
        assertEquals(1, result.roundedSets)
    }
}
