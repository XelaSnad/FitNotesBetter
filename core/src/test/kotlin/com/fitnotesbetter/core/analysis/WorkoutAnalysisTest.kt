package com.fitnotesbetter.core.analysis

import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WorkoutAnalysisTest {

    private fun set(id: Long, exercise: Long, date: String, weight: Double, reps: Int, complete: Boolean = true) =
        LoggedSet(id, exercise, LocalDate.parse(date), weight, WeightUnit.KG, reps, complete, false)

    private val log = WorkoutLog(
        categories = listOf(Category(1, "Chest", 0, 0), Category(2, "Legs", 0, 1)),
        exercises = listOf(Exercise(1, "Bench", 1, null, false), Exercise(2, "Squat", 2, null, false)),
        sets = listOf(
            set(1, 1, "2026-08-01", 80.0, 8),
            set(2, 1, "2026-08-01", 90.0, 3),
            set(3, 1, "2026-08-08", 90.0, 5),
            set(4, 2, "2026-08-08", 100.0, 5, complete = false),
            set(5, 2, "2026-08-15", 60.0, 10),
        ),
    )

    @Test
    fun epleyEstimateAndSingleRep() {
        assertEquals(100.0, WorkoutAnalysis.estimatedOneRepMax(100.0, 1))
        assertEquals(100.0 * (1 + 10 / 30.0), WorkoutAnalysis.estimatedOneRepMax(100.0, 10), 1e-9)
    }

    @Test
    fun personalRecordPrefersHeavierThenMoreRepsThenEarlierDate() {
        val prs = WorkoutAnalysis.personalRecords(log.sets)
        // 90 kg appears on 08-01 (3 reps) and 08-08 (5 reps): more reps wins.
        assertEquals(90.0, prs.getValue(1).weight)
        assertEquals(5, prs.getValue(1).reps)
        assertEquals(LocalDate.parse("2026-08-08"), prs.getValue(1).date)
    }

    @Test
    fun completedOnlyIgnoresIncompleteSets() {
        assertEquals(100.0, WorkoutAnalysis.personalRecords(log.sets).getValue(2).weight)
        assertEquals(60.0, WorkoutAnalysis.personalRecords(log.sets, completedOnly = true).getValue(2).weight)
    }

    @Test
    fun volumeByCategoryFiltersDates() {
        val all = WorkoutAnalysis.volumeByCategory(log, LocalDate.parse("2026-01-01"), LocalDate.parse("2026-12-31"))
        assertEquals(80 * 8 + 90 * 3 + 90 * 5.0, all.getValue(1))
        assertEquals(100 * 5 + 60 * 10.0, all.getValue(2))

        val august8 = WorkoutAnalysis.volumeByCategory(log, LocalDate.parse("2026-08-08"), LocalDate.parse("2026-08-08"))
        assertEquals(setOf(1L, 2L), august8.keys)
        assertEquals(90 * 5.0, august8.getValue(1))
    }

    @Test
    fun workoutsGroupedNewestFirstAndInLoggedOrder() {
        val days = WorkoutAnalysis.workoutsByDate(log)
        assertEquals(listOf("2026-08-15", "2026-08-08", "2026-08-01"), days.map { it.first.toString() })
        assertEquals(listOf(1L, 2L), days.last().second.map { it.id })
    }

    @Test
    fun formatWeightDropsTrailingZeros() {
        assertEquals("80", WorkoutAnalysis.formatWeight(80.0))
        assertEquals("82.5", WorkoutAnalysis.formatWeight(82.5))
        assertTrue(WorkoutAnalysis.formatWeight(81.25) == "81.3")
    }
}
