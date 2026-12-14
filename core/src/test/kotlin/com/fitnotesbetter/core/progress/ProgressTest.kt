package com.fitnotesbetter.core.progress

import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class ProgressTest {

    private fun set(id: Long, exercise: Long, date: String, weight: Double, reps: Int) =
        LoggedSet(id, exercise, LocalDate.parse(date), weight, WeightUnit.KG, reps, true, false)

    private val sets = listOf(
        set(1, 1, "2026-08-08", 80.0, 5),
        set(2, 1, "2026-08-01", 75.0, 8),
        set(3, 1, "2026-08-08", 85.0, 2),
        set(4, 2, "2026-08-08", 200.0, 1),
    )

    @Test
    fun maxWeightSeriesIsPerDayAndOldestFirst() {
        val series = Progress.maxWeightByDate(sets, 1)
        assertEquals(listOf("2026-08-01", "2026-08-08"), series.map { it.date.toString() })
        assertEquals(listOf(75.0, 85.0), series.map { it.value })
    }

    @Test
    fun oneRmSeriesUsesBestEstimatePerDay() {
        val series = Progress.estimatedOneRmByDate(sets, 1)
        assertEquals(75.0 * (1 + 8 / 30.0), series[0].value, 1e-9)
        assertEquals(80.0 * (1 + 5 / 30.0), series[1].value, 1e-9) // 80x5 (~93.3) beats 85x2 (~90.7)
    }

    @Test
    fun repMaxGridFindsHeaviestForAtLeastThatManyReps() {
        val grid = Progress.repMaxGrid(sets, 1, listOf(1, 3, 5, 8, 10))
        assertEquals(85.0, grid[1])
        assertEquals(80.0, grid[3]) // 85x2 does not count for 3 reps
        assertEquals(80.0, grid[5])
        assertEquals(75.0, grid[8])
        assertEquals(null, grid[10])
    }
}

class WeeklyVolumeTest {
    @Test
    fun groupsVolumeByMondayWeekAndFillsEmptyWeeks() {
        val log = com.fitnotesbetter.core.model.WorkoutLog(
            categories = listOf(com.fitnotesbetter.core.model.Category(1, "Chest", 0, 0)),
            exercises = listOf(com.fitnotesbetter.core.model.Exercise(1, "Bench", 1, null, false)),
            sets = listOf(
                LoggedSet(1, 1, LocalDate.parse("2026-12-07"), 80.0, WeightUnit.KG, 10, true, false), // Monday
                LoggedSet(2, 1, LocalDate.parse("2026-12-13"), 50.0, WeightUnit.KG, 10, true, false), // Sunday, same week
                LoggedSet(3, 1, LocalDate.parse("2026-12-14"), 60.0, WeightUnit.KG, 5, true, false), // next week
            ),
        )
        val series = Progress.weeklyVolumeForCategory(log, 1, LocalDate.parse("2026-12-16"), weeks = 3)
        // Weeks start 2026-11-23, 11-30, 12-07, but only the last three ending this week: 11-30, 12-07, 12-14
        assertEquals(listOf("2026-11-30", "2026-12-07", "2026-12-14"), series.map { it.date.toString() })
        assertEquals(listOf(0.0, 1300.0, 300.0), series.map { it.value })
    }
}
