package com.fitnotesbetter.core.goal

import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GoalsTest {

    private fun set(id: Long, exercise: Long, date: String, weight: Double, unit: WeightUnit, reps: Int) =
        LoggedSet(id, exercise, LocalDate.parse(date), weight, unit, reps, isComplete = true, isPersonalRecord = false)

    private val goal = Goal(1, exerciseId = 1, typeId = 0, weight = 100.0, reps = 5, unit = WeightUnit.KG)

    @Test
    fun achievedOnTheFirstQualifyingSet() {
        val sets = listOf(
            set(1, 1, "2026-10-01", 100.0, WeightUnit.KG, 4),
            set(2, 1, "2026-11-01", 100.0, WeightUnit.KG, 5),
            set(3, 1, "2026-12-01", 105.0, WeightUnit.KG, 5),
        )
        assertEquals(GoalProgress.Achieved(LocalDate.parse("2026-11-01")), Goals.progress(goal, sets))
    }

    @Test
    fun ignoresSetsBeforeTheStartDateAndOtherExercises() {
        val g = goal.copy(startDate = LocalDate.parse("2026-11-15"))
        val sets = listOf(
            set(1, 1, "2026-11-01", 120.0, WeightUnit.KG, 5),
            set(2, 2, "2026-12-01", 120.0, WeightUnit.KG, 5),
        )
        assertEquals(GoalProgress.InProgress(0.0), Goals.progress(g, sets))
    }

    @Test
    fun convertsPoundsToTheGoalUnit() {
        val sets = listOf(set(1, 1, "2026-12-01", 225.0, WeightUnit.LB, 5))
        // 225 lb is about 102.06 kg, so it reaches a 100 kg goal.
        assertTrue(Goals.progress(goal, sets) is GoalProgress.Achieved)
    }

    @Test
    fun reportsClosestFractionWhenNotReached() {
        val sets = listOf(
            set(1, 1, "2026-12-01", 80.0, WeightUnit.KG, 5),
            set(2, 1, "2026-12-02", 90.0, WeightUnit.KG, 3),
        )
        val progress = Goals.progress(goal, sets) as GoalProgress.InProgress
        assertEquals(0.8, progress.fraction, 1e-9)
    }
}
