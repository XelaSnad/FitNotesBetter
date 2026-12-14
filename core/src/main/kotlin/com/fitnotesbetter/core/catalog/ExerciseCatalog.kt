package com.fitnotesbetter.core.catalog

import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.WorkoutLog

/** Exercise list helpers. No Android dependency. */
object ExerciseCatalog {

    /** Categories in their sort order, each with its exercises sorted by name (case-insensitive). */
    fun groupByCategory(log: WorkoutLog): List<Pair<Category, List<Exercise>>> =
        log.categories
            .sortedWith(compareBy<Category> { it.sortOrder }.thenBy { it.id })
            .map { category ->
                category to log.exercises
                    .filter { it.categoryId == category.id }
                    .sortedBy { it.name.lowercase() }
            }

    /**
     * Returns an error message for a new exercise name, or null when it is valid.
     * Names must not be blank and must be unique within the category, ignoring case.
     */
    fun validateNewExerciseName(name: String, categoryId: Long, log: WorkoutLog): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Enter an exercise name"
            trimmed.length > 80 -> "Name must be at most 80 characters"
            log.exercises.any { it.categoryId == categoryId && it.name.equals(trimmed, ignoreCase = true) } ->
                "That exercise already exists in this category"
            else -> null
        }
    }
}
