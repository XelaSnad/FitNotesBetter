package com.fitnotesbetter.core.calendar

import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class DayCategoriesTest {

    private val day = LocalDate.of(2026, 12, 8)
    private val categories = listOf(Category(1, "Chest", 0, 0), Category(2, "Back", 0, 1))
    private val exercises = listOf(Exercise(10, "Bench", 1, null, false), Exercise(20, "Row", 2, null, false))

    private fun log(vararg exerciseIds: Long) = WorkoutLog(
        categories, exercises,
        exerciseIds.mapIndexed { i, e -> LoggedSet(i + 1L, e, day, 50.0, WeightUnit.KG, 5, true, false) },
    )

    @Test
    fun theCategoryWithMostSetsWins() {
        assertEquals(mapOf(day to 2L), DayCategories.dominantByDate(log(10, 20, 20)))
    }

    @Test
    fun aTieGoesToTheCategoryLoggedFirst() {
        assertEquals(mapOf(day to 2L), DayCategories.dominantByDate(log(20, 10)))
        assertEquals(mapOf(day to 1L), DayCategories.dominantByDate(log(10, 20)))
    }
}
