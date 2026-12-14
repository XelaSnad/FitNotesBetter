package com.fitnotesbetter.core

import com.fitnotesbetter.core.backup.FitNotesBackupReader
import com.fitnotesbetter.core.backup.SqliteFileSource
import com.fitnotesbetter.core.model.WeightUnit
import java.io.File
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FitNotesBackupReaderTest {

    private fun read(file: File) = SqliteFileSource.open(file).use { FitNotesBackupReader.read(it) }

    @Test
    fun readsPlainSqliteBackup() {
        val backup = read(TestDatabases.createSqlite())

        assertEquals(WeightUnit.KG, backup.weightUnit)
        assertEquals(listOf("Shoulders", "Chest"), backup.categories.map { it.name })
        assertEquals("Bench, \"Flat\"", backup.exercises[1].name)
        assertEquals("Pause a beat", backup.exercises[1].notes)
        assertTrue(backup.exercises[0].isFavourite)

        assertEquals(3, backup.sets.size)
        val first = backup.sets[0]
        assertEquals(LocalDate.of(2026, 8, 5), first.date)
        assertEquals(50.0, first.weight)
        assertEquals(8, first.reps)
        assertEquals(WeightUnit.KG, first.unit)
        assertTrue(first.isPersonalRecord)
        assertTrue(first.isComplete)
        assertTrue(!backup.sets[2].isComplete)

        assertEquals(1, backup.workoutComments.size)
        assertEquals("Felt strong", backup.workoutComments[0].text)
        assertEquals(81.4, backup.bodyWeights[0].weight)
        assertNull(backup.bodyWeights[0].comment)
    }

    @Test
    fun reportsTablesWithRowsThatAreNotImportedYet() {
        // Barbell and Plate are imported now. Goal and the graph favourites are still skipped.
        val backup = read(TestDatabases.createSqlite())
        assertEquals(emptyMap(), backup.skippedTables)
    }

    @Test
    fun readsGzipWrappedBackup() {
        val plain = read(TestDatabases.createSqlite())
        val gz = read(TestDatabases.gzipped(TestDatabases.createSqlite()))
        assertEquals(plain.sets, gz.sets)
        assertEquals(plain.exercises, gz.exercises)
    }

    @Test
    fun missingLaterColumnsUseSchemaDefaults() {
        val backup = read(TestDatabases.createSqlite(withLaterColumns = false))
        assertEquals(2, backup.sets.size)
        assertEquals(WeightUnit.KG, backup.sets[0].unit)
        assertTrue(!backup.sets[0].isComplete)
        assertTrue(!backup.sets[0].isPersonalRecord)
    }

    @Test
    fun rejectsFilesThatAreNotFitNotesBackups() {
        val file = File.createTempFile("not-backup", ".fitnotes").apply {
            writeText("hello, this is plain text")
            deleteOnExit()
        }
        assertFailsWith<IllegalArgumentException> { SqliteFileSource.open(file) }
    }
}
