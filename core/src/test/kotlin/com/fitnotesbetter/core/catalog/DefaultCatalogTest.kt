package com.fitnotesbetter.core.catalog

import com.fitnotesbetter.core.model.ExerciseType
import com.fitnotesbetter.core.store.InMemoryWorkoutStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DefaultCatalogTest {

    @Test
    fun hasTheFitNotesDefaults() {
        assertEquals(8, DefaultCatalog.categories.size)
        assertEquals(96, DefaultCatalog.exercises.size)
        assertEquals(96, DefaultCatalog.exercises.map { it.name }.distinct().size)
        assertEquals(86, DefaultCatalog.exercises.count { it.type == ExerciseType.WEIGHT_AND_REPS })
        assertEquals(8, DefaultCatalog.exercises.count { it.type == ExerciseType.DISTANCE_AND_TIME })
        assertEquals(2, DefaultCatalog.exercises.count { it.type == ExerciseType.WEIGHT_AND_TIME })
        assertTrue(DefaultCatalog.exercises.all { e -> DefaultCatalog.categories.any { it.id == e.categoryId } })
    }

    @Test
    fun seedFillsAnEmptyStoreAndKeepsCategoriesWithTheirExercises() {
        val store = InMemoryWorkoutStore()
        assertTrue(DefaultCatalog.isEmpty(store))
        assertEquals(96, DefaultCatalog.seed(store))
        val log = store.snapshot()
        assertEquals(8, log.categories.size)
        assertEquals(96, log.exercises.size)
        val cardio = log.categories.first { it.name == "Cardio" }
        assertEquals(8, log.exercises.count { it.categoryId == cardio.id })
        assertEquals(ExerciseType.DISTANCE_AND_TIME, log.exercises.first { it.name == "Cycling" }.type)
        assertEquals(false, DefaultCatalog.isEmpty(store))
    }
}
