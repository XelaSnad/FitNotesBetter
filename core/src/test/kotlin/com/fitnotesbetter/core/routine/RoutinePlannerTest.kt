package com.fitnotesbetter.core.routine

import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RoutinePlannerTest {

    private fun set(id: Long, exercise: Long, date: String, weight: Double) =
        LoggedSet(id, exercise, LocalDate.parse(date), weight, WeightUnit.KG, 8, true, false)

    private val log = WorkoutLog(
        categories = emptyList(),
        exercises = emptyList(),
        sets = listOf(
            set(1, 10, "2026-08-01", 60.0),
            set(2, 10, "2026-08-08", 65.0),
            set(3, 10, "2026-08-08", 62.5), // same day, later id wins
            set(4, 11, "2026-08-08", 100.0),
        ),
    )

    @Test
    fun lastWeightIsMostRecentSession() {
        assertEquals(62.5, RoutinePlanner.lastWeight(log.sets, 10))
        assertNull(RoutinePlanner.lastWeight(log.sets, 99))
    }

    @Test
    fun planKeepsSectionOrderAndSuggestsLastWeight() {
        val routine = Routine(
            id = 1, name = "Push", notes = null,
            sections = listOf(
                RoutineSection(1, "A", listOf(RoutineExercise(1, 10, 3, 8))),
                RoutineSection(2, "B", listOf(RoutineExercise(2, 12, 4, 5), RoutineExercise(3, 11, 3, 10))),
            ),
        )
        val plan = RoutinePlanner.plan(routine, log)
        assertEquals(listOf(10L, 12L, 11L), plan.map { it.exerciseId })
        assertEquals(listOf(62.5, null, 100.0), plan.map { it.suggestedWeight })
        assertEquals("B", plan[1].sectionName)
    }
}
