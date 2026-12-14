package com.fitnotesbetter.core.store

import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import kotlin.test.Test
import kotlin.test.assertEquals

class ExerciseUnitTest {

    @Test
    fun exerciseUnitCanBeSetAndCleared() {
        val store = InMemoryWorkoutStore(
            WorkoutLog(
                categories = listOf(Category(1, "Legs", 0, 0)),
                exercises = listOf(Exercise(1, "Squat", 1, null, false)),
                sets = emptyList(),
            ),
        )
        assertEquals(null, store.snapshot().exercises.single().weightUnit)
        store.setExerciseWeightUnit(1, WeightUnit.LB)
        assertEquals(WeightUnit.LB, store.snapshot().exercises.single().weightUnit)
        store.setExerciseWeightUnit(1, null)
        assertEquals(null, store.snapshot().exercises.single().weightUnit)
    }
}
