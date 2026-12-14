package com.fitnotesbetter.core.store

import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.ExerciseType
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TimeOnlySetTest {

    private val store = InMemoryWorkoutStore(
        WorkoutLog(
            categories = listOf(Category(1, "Core", 0, 0)),
            exercises = listOf(Exercise(1, "Plank", 1, null, false, ExerciseType.TIME)),
            sets = emptyList(),
        ),
    )

    @Test
    fun timeOnlySetHasNoRepsButStillCounts() {
        val set = store.addSet(1, LocalDate.of(2026, 12, 1), 0.0, WeightUnit.KG, 0, durationSeconds = 60)
        assertEquals(60, set.durationSeconds)
        assertEquals(0, set.reps)
    }

    @Test
    fun emptySetIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            store.addSet(1, LocalDate.of(2026, 12, 1), 0.0, WeightUnit.KG, 0)
        }
    }

    @Test
    fun exerciseTypeIsKeptOnAddAndUpdate() {
        store.updateExercise(1, "Side plank", 1, null)
        assertEquals(ExerciseType.TIME, store.snapshot().exercises.single().type)
        store.updateExercise(1, "Side plank", 1, null, ExerciseType.WEIGHT_AND_REPS)
        assertEquals(ExerciseType.WEIGHT_AND_REPS, store.snapshot().exercises.single().type)
    }
}
