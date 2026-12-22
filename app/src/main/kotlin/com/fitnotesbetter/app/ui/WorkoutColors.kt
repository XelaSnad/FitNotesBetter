package com.fitnotesbetter.app.ui

import androidx.compose.ui.graphics.Color
import com.fitnotesbetter.core.calendar.DayCategories
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Each exercise's colour: the colour of its category. */
internal fun exerciseColors(log: WorkoutLog): Map<Long, Color> {
    val byCategory = log.categories.associate { it.id to categoryDotColor(log, it) }
    return log.exercises.associate { it.id to (byCategory[it.categoryId] ?: FnColors.Blue) }
}

/** The calendar dot for each workout day: the colour of the category with the most sets. */
internal fun calendarDayColors(log: WorkoutLog): Map<LocalDate, Color> {
    val byCategory = log.categories.associate { it.id to categoryDotColor(log, it) }
    return DayCategories.dominantByDate(log).mapValues { byCategory[it.value] ?: FnColors.Blue }
}

/** Categories that are the main one on some day of [dates], as name and colour, for the calendar's key. */
internal fun calendarKey(log: WorkoutLog, dates: (LocalDate) -> Boolean): List<Pair<String, Color>> {
    val shown = DayCategories.dominantByDate(log).filterKeys(dates).values.toSet()
    return log.categories.filter { it.id in shown }
        .sortedWith(compareBy({ it.sortOrder }, { it.id }))
        .map { it.name to categoryDotColor(log, it) }
}

private val DateFormat = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

/** "8 Dec 2026", the one way dates are written on screen. */
internal fun friendlyDate(date: LocalDate): String = date.format(DateFormat)
