package com.fitnotesbetter.core.store

import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class DeleteSetTest {
    @Test
    fun deletesOnlyTheChosenSetAndIgnoresUnknownIds() {
        val store = InMemoryWorkoutStore(
            WorkoutLog(listOf(Category(1, "Chest", 0, 0)), listOf(Exercise(1, "Bench", 1, notes = null, isFavourite = false)), emptyList()),
        )
        val day = LocalDate.of(2026, 12, 1)
        val a = store.addSet(1, day, 60.0, WeightUnit.KG, 8)
        val b = store.addSet(1, day, 62.5, WeightUnit.KG, 8)
        val c = store.addSet(1, day, 65.0, WeightUnit.KG, 6)
        store.deleteSet(b.id)
        store.deleteSet(9999L)
        assertEquals(listOf(a.id, c.id), store.snapshot().sets.map { it.id })
    }
}
