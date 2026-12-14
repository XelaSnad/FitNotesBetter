package com.fitnotesbetter.core.store

import com.fitnotesbetter.core.model.WeightUnit
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class InMemoryWorkoutStoreTest {

    @Test
    fun addsCategoriesExercisesAndSetsWithNewIds() {
        val store = InMemoryWorkoutStore()
        val chest = store.addCategory("Chest")
        val bench = store.addExercise("  Bench Press ", chest.id)
        val s1 = store.addSet(bench.id, LocalDate.of(2026, 8, 5), 80.0, WeightUnit.KG, 8)
        val s2 = store.addSet(bench.id, LocalDate.of(2026, 8, 5), 82.5, WeightUnit.KG, 6)

        assertEquals("Bench Press", bench.name)
        assertEquals(listOf(s1.id, s2.id), store.snapshot().sets.map { it.id })
        assertEquals(1, store.snapshot().categories.size)
    }

    @Test
    fun rejectsUnknownReferencesAndBadValues() {
        val store = InMemoryWorkoutStore()
        assertFailsWith<IllegalArgumentException> { store.addExercise("Squat", categoryId = 99) }
        val legs = store.addCategory("Legs")
        val squat = store.addExercise("Squat", legs.id)
        assertFailsWith<IllegalArgumentException> { store.addSet(squat.id, LocalDate.now(), 100.0, WeightUnit.KG, 0) }
        assertFailsWith<IllegalArgumentException> { store.addSet(42, LocalDate.now(), 100.0, WeightUnit.KG, 5) }
    }

    @Test
    fun replaceAllSwapsEverything() {
        val store = InMemoryWorkoutStore()
        store.addCategory("Old")
        store.replaceAll(com.fitnotesbetter.core.model.WorkoutLog(emptyList(), emptyList(), emptyList()))
        assertEquals(0, store.snapshot().categories.size)
        val c = store.addCategory("New")
        assertEquals(1L, c.id)
    }
}
