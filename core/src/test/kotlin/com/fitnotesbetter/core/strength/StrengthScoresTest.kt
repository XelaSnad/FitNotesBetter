package com.fitnotesbetter.core.strength

import com.fitnotesbetter.core.model.BodyWeightEntry
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StrengthScoresTest {

    private fun set(id: Long, exercise: Long, date: String, weight: Double, unit: WeightUnit, reps: Int) =
        LoggedSet(id, exercise, LocalDate.parse(date), weight, unit, reps, isComplete = true, isPersonalRecord = false)

    @Test
    fun picksBestOneRmPerExerciseAndDividesByBodyWeight() {
        val sets = listOf(
            set(1, 1, "2026-12-01", 80.0, WeightUnit.KG, 5),   // 93.33 kg
            set(2, 1, "2026-12-02", 85.0, WeightUnit.KG, 2),   // 90.67 kg
            set(3, 2, "2026-12-02", 100.0, WeightUnit.KG, 1),  // 100 kg
        )
        val bodies = listOf(BodyWeightEntry(1, LocalDate.parse("2026-11-01"), 80.0, 0.0, null))
        val scores = StrengthScores.forExercises(sets, bodies)
        assertEquals(listOf(2L, 1L), scores.map { it.exerciseId })
        assertEquals(93.33, scores[1].bestOneRmKg, 0.01)
        assertEquals(1.1667, scores[1].bodyWeightRatio!!, 0.001)
    }

    @Test
    fun noBodyWeightMeansNoRatio() {
        val scores = StrengthScores.forExercises(listOf(set(1, 1, "2026-12-01", 100.0, WeightUnit.KG, 1)), emptyList())
        assertNull(scores.single().bodyWeightRatio)
    }

    @Test
    fun convertsPoundsAndIgnoresEmptySets() {
        val sets = listOf(
            set(1, 1, "2026-12-01", 225.0, WeightUnit.LB, 1),
            set(2, 1, "2026-12-01", 0.0, WeightUnit.KG, 5),
        )
        val score = StrengthScores.forExercises(sets, emptyList()).single()
        assertEquals(102.06, score.bestOneRmKg, 0.01)
    }
}
