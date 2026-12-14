package com.fitnotesbetter.core.progress

import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class GraphSeriesTest {

    private val today = LocalDate.of(2026, 12, 14)

    private fun set(id: Long, date: String, weight: Double, unit: WeightUnit, reps: Int, exercise: Long = 1) =
        LoggedSet(id, exercise, LocalDate.parse(date), weight, unit, reps, isComplete = true, isPersonalRecord = false)

    private val sets = listOf(
        set(1, "2026-06-01", 100.0, WeightUnit.KG, 5),   // older than 6 months
        set(2, "2026-11-01", 80.0, WeightUnit.KG, 5),
        set(3, "2026-11-01", 90.0, WeightUnit.KG, 3),
        set(4, "2026-12-10", 225.0, WeightUnit.LB, 2),   // 102.06 kg
        set(5, "2026-12-10", 50.0, WeightUnit.KG, 10, exercise = 2),
    )

    @Test
    fun volumePerDayInKg() {
        val series = GraphSeries.build(sets, 1, GraphType.VOLUME, TimePeriod.ALL, today)
        assertEquals(LocalDate.parse("2026-06-01"), series.first().date)
        assertEquals(670.0, series[1].value, 0.001)               // 80x5 + 90x3
        assertEquals(102.06 * 2, series[2].value, 0.01)           // 225 lb x 2
    }

    @Test
    fun periodsCutOldSets() {
        val month = GraphSeries.build(sets, 1, GraphType.MAX_WEIGHT, TimePeriod.MONTH, today)
        assertEquals(listOf(LocalDate.parse("2026-12-10")), month.map { it.date })
        val sixMonths = GraphSeries.build(sets, 1, GraphType.MAX_WEIGHT, TimePeriod.SIX_MONTHS, today)
        assertEquals(listOf(LocalDate.parse("2026-11-01"), LocalDate.parse("2026-12-10")), sixMonths.map { it.date })
    }

    @Test
    fun onlyTheChosenExerciseIsIncluded() {
        val series = GraphSeries.build(sets, 2, GraphType.MAX_WEIGHT, TimePeriod.ALL, today)
        assertEquals(listOf(50.0), series.map { it.value })
    }

    @Test
    fun estimatedOneRmUsesKg() {
        val series = GraphSeries.build(sets, 1, GraphType.ESTIMATED_1RM, TimePeriod.MONTH, today)
        // 90 kg x 3 gives 99 kg; 225 lb x 2 gives about 109 kg, which is the largest on that day.
        assertEquals(102.06 * (1 + 2 / 30.0), series.last().value, 0.01)
    }
}
