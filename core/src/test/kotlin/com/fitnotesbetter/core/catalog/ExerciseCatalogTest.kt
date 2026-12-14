package com.fitnotesbetter.core.catalog

import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.WorkoutLog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ExerciseCatalogTest {

    private val log = WorkoutLog(
        categories = listOf(Category(2, "Legs", 0, 1), Category(1, "Chest", 0, 0)),
        exercises = listOf(
            Exercise(1, "bench press", 1, null, false),
            Exercise(2, "Squat", 2, null, false),
            Exercise(3, "Dips", 1, null, false),
        ),
        sets = emptyList(),
    )

    @Test
    fun groupsByCategorySortOrderAndSortsNamesIgnoringCase() {
        val groups = ExerciseCatalog.groupByCategory(log)
        assertEquals(listOf("Chest", "Legs"), groups.map { it.first.name })
        assertEquals(listOf("bench press", "Dips"), groups[0].second.map { it.name })
        assertEquals(listOf("Squat"), groups[1].second.map { it.name })
    }

    @Test
    fun validatesNameAndRejectsDuplicatesWithinCategoryOnly() {
        assertEquals("Enter an exercise name", ExerciseCatalog.validateNewExerciseName("   ", 1, log))
        assertEquals("That exercise already exists in this category", ExerciseCatalog.validateNewExerciseName("BENCH PRESS", 1, log))
        assertNull(ExerciseCatalog.validateNewExerciseName("Bench Press", 2, log))
        assertNull(ExerciseCatalog.validateNewExerciseName("Row", 1, log))
    }
}
