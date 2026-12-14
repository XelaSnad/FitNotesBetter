package com.fitnotesbetter.core

import com.fitnotesbetter.core.backup.FitNotesBackupReader
import com.fitnotesbetter.core.backup.SqliteFileSource
import com.fitnotesbetter.core.csv.WorkoutCsv
import com.fitnotesbetter.core.model.toWorkoutLog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WorkoutCsvTest {

    private val backupLog = SqliteFileSource.open(TestDatabases.createSqlite()).use {
        FitNotesBackupReader.read(it).toWorkoutLog()
    }

    @Test
    fun writesOneRowPerSetWithQuotedNames() {
        val csv = WorkoutCsv.write(backupLog)
        val lines = csv.trim().lines()
        assertEquals("date,category,exercise,weight,unit,reps", lines[0])
        assertEquals("2026-08-05,Shoulders,Overhead Press,50,kg,8", lines[1])
        assertEquals("2026-08-12,Chest,\"Bench, \"\"Flat\"\"\",135,kg,5", lines[3])
    }

    @Test
    fun roundTripsThroughCsv() {
        val result = WorkoutCsv.read(WorkoutCsv.write(backupLog))
        assertTrue(result.errors.isEmpty(), result.errors.toString())
        assertEquals(backupLog.sets.map { it.date to it.weight to it.reps }, result.log.sets.map { it.date to it.weight to it.reps })
        assertEquals(listOf("Overhead Press", "Bench, \"Flat\""), result.log.exercises.map { it.name })
        assertEquals(listOf("Shoulders", "Chest"), result.log.categories.map { it.name })
    }

    @Test
    fun reportsRowErrorsWithLineNumbersAndKeepsGoodRows() {
        val text = """
            date,category,exercise,weight,unit,reps
            2026-08-05,Legs,Squat,100,kg,5
            2026-13-01,Legs,Squat,100,kg,5
            2026-08-05,Legs,Squat,abc,kg,5
            2026-08-05,Legs,Squat,100,stone,5
            2026-08-05,Legs,Squat,100,kg,-1
            2026-08-05,Legs,Squat,100
        """.trimIndent()
        val result = WorkoutCsv.read(text)
        assertEquals(1, result.log.sets.size)
        assertEquals(5, result.errors.size)
        assertTrue(result.errors[0].startsWith("Line 3:"))
        assertTrue(result.errors[4].startsWith("Line 7:"))
    }

    @Test
    fun rejectsWrongHeader() {
        val result = WorkoutCsv.read("day,lift,kg\n2026-08-05,Squat,100\n")
        assertTrue(result.log.sets.isEmpty())
        assertTrue(result.errors.single().startsWith("Header must be"))
    }

    @Test
    fun handlesCrlfAndEmbeddedNewlines() {
        val text = "date,category,exercise,weight,unit,reps\r\n2026-08-05,Legs,\"Squat\nDeep\",100,kg,5\r\n"
        val result = WorkoutCsv.read(text)
        assertTrue(result.errors.isEmpty(), result.errors.toString())
        assertEquals("Squat\nDeep", result.log.exercises.single().name)
    }
}
