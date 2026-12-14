package com.fitnotesbetter.core.goal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class GoalInputTest {

    @Test
    fun validGoalHasWeightAndReps() {
        val (w, r, errors) = GoalInput.validateWeightAndReps("100", "5")
        assertEquals(100.0, w)
        assertEquals(5, r)
        assertNull(errors)
    }

    @Test
    fun zeroWeightIsRejected() {
        val (_, _, errors) = GoalInput.validateWeightAndReps("0", "5")
        assertNotNull(errors!!.weight)
    }

    @Test
    fun findsExerciseIgnoringCaseAndSpaces() {
        val names = mapOf(1L to "Bench Press", 2L to "Squat")
        assertEquals(1L, GoalInput.findExerciseId("  bench press ", names))
        assertNull(GoalInput.findExerciseId("Deadlift", names))
        assertNull(GoalInput.findExerciseId("   ", names))
    }
}
