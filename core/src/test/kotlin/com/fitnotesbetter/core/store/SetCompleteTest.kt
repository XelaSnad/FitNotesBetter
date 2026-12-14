package com.fitnotesbetter.core.store

import com.fitnotesbetter.core.model.WeightUnit
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class SetCompleteTest {

    @Test
    fun togglesCompletionOfOneSetOnly() {
        val store = InMemoryWorkoutStore(
            com.fitnotesbetter.core.model.WorkoutLog(
                categories = listOf(com.fitnotesbetter.core.model.Category(1, "Chest", 0, 0)),
                exercises = listOf(com.fitnotesbetter.core.model.Exercise(1, "Bench", 1, notes = null, isFavourite = false)),
                sets = emptyList(),
            ),
        )
        val a = store.addSet(1, LocalDate.of(2026, 12, 1), 80.0, WeightUnit.KG, 5)
        val b = store.addSet(1, LocalDate.of(2026, 12, 1), 80.0, WeightUnit.KG, 5)
        store.setComplete(a.id, false)
        assertEquals(listOf(false, true), store.snapshot().sets.map { it.isComplete })
        store.setComplete(a.id, true)
        store.setComplete(999L, false)
        assertEquals(listOf(true, true), store.snapshot().sets.map { it.isComplete })
        assertEquals(b.id, store.snapshot().sets.last().id)
    }
}
