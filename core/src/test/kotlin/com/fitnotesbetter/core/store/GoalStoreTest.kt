package com.fitnotesbetter.core.store

import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class GoalStoreTest {

    private val store = InMemoryWorkoutStore(
        WorkoutLog(
            categories = listOf(Category(1, "Chest", 0, 0)),
            exercises = listOf(Exercise(1, "Bench press", 1, null, false)),
            sets = emptyList(),
        ),
    )

    @Test
    fun addAndDeleteGoal() {
        val goal = store.addGoal(1, 100.0, 5, WeightUnit.KG, title = "  ", startDate = null)
        assertEquals(null, goal.title)
        assertEquals(listOf(goal.id), store.snapshot().goals.map { it.id })
        store.deleteGoal(goal.id)
        store.deleteGoal(999L)
        assertEquals(emptyList(), store.snapshot().goals)
    }

    @Test
    fun rejectsUnknownExerciseAndEmptyGoal() {
        assertFailsWith<IllegalArgumentException> { store.addGoal(9, 100.0, 5, WeightUnit.KG, null, null) }
        assertFailsWith<IllegalArgumentException> { store.addGoal(1, 0.0, 5, WeightUnit.KG, null, null) }
    }
}
