package com.fitnotesbetter.core

import com.fitnotesbetter.core.backup.FitNotesBackupReader
import com.fitnotesbetter.core.backup.SqliteFileSource
import com.fitnotesbetter.core.measure.MeasurementUnit
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class RoutinesAndMeasurementsImportTest {

    private val backup by lazy {
        val file = TestDatabases.createSqlite()
        TestDatabases.addRoutinesAndMeasurements(file)
        SqliteFileSource.open(file).use { FitNotesBackupReader.read(it) }
    }

    @Test
    fun importsRoutineWithTargetsFromSetRows() {
        val routine = backup.routines.single()
        assertEquals("Push Day", routine.name)
        val exercise = routine.sections.single().exercises.single()
        assertEquals(1L, exercise.exerciseId)
        assertEquals(3, exercise.targetSets)
        assertEquals(8, exercise.targetReps)
    }

    @Test
    fun importsCmMeasurementsAndSkipsBodyweightUnit() {
        assertEquals(listOf("Neck"), backup.measurementTypes.map { it.name })
        assertEquals(MeasurementUnit.CM, backup.measurementTypes.single().unit)
        assertEquals(38.5, backup.measurementRecords.single().value)
        assertEquals(LocalDate.of(2026, 12, 1), backup.measurementRecords.single().date)
    }

    @Test
    fun routinesAndMeasurementsAreNoLongerReportedAsSkipped() {
        assertEquals(false, backup.skippedTables.containsKey("Routine"))
        assertEquals(false, backup.skippedTables.containsKey("MeasurementRecord"))
    }
}
