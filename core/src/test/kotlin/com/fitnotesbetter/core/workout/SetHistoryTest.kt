package com.fitnotesbetter.core.workout

import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class SetHistoryTest {
    private val monday = LocalDate.of(2026, 1, 5)
    private val friday = LocalDate.of(2026, 1, 9)

    private fun set(id: Long, date: LocalDate, weight: Double, reps: Int, unit: WeightUnit = WeightUnit.KG, exercise: Long = 1) =
        LoggedSet(id, exercise, date, weight, unit, reps, isComplete = false, isPersonalRecord = false)

    private val log = WorkoutLog(
        categories = emptyList(),
        exercises = listOf(Exercise(1, "Squat", 1, null, false), Exercise(2, "Bench", 1, null, false)),
        sets = listOf(
            set(2, monday, 100.0, 5),
            set(1, monday, 90.0, 8),
            set(3, friday, 225.0, 3, WeightUnit.LB),
            set(4, friday, 60.0, 8, exercise = 2),
            set(5, friday, 0.0, 0),
        ),
    )

    @Test
    fun newestDayFirstWithSetsInLoggedOrderAndConvertedWeights() {
        assertEquals(
            listOf(
                PastDay(friday, listOf(PastSet(102.1, 3))),
                PastDay(monday, listOf(PastSet(90.0, 8), PastSet(100.0, 5))),
            ),
            log.setHistory(" squat ", WeightUnit.KG),
        )
    }

    @Test
    fun unknownExerciseHasNoHistory() {
        assertEquals(emptyList(), log.setHistory("Deadlift", WeightUnit.KG))
    }
}
