package com.fitnotesbetter.core.progress

import com.fitnotesbetter.core.analysis.WorkoutAnalysis
import com.fitnotesbetter.core.equipment.Equipment
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import java.time.LocalDate

/** What an exercise graph plots. Values are in kg. */
enum class GraphType(val label: String) {
    ESTIMATED_1RM("Estimated 1RM"),
    MAX_WEIGHT("Max weight"),
    VOLUME("Volume per day"),
}

/** How far back a graph goes. [days] null means all time. */
enum class TimePeriod(val label: String, val days: Long?) {
    MONTH("1 month", 30),
    THREE_MONTHS("3 months", 90),
    SIX_MONTHS("6 months", 180),
    YEAR("1 year", 365),
    ALL("All", null);

    /** The first day shown for a graph ending [today], or null for all time. */
    fun start(today: LocalDate): LocalDate? = days?.let { today.minusDays(it) }
}

/** Builds graph series for one exercise. Weights are converted to kg, and points are oldest first. */
object GraphSeries {

    fun build(
        sets: List<LoggedSet>,
        exerciseId: Long,
        type: GraphType,
        period: TimePeriod,
        today: LocalDate,
    ): List<SeriesPoint> {
        val start = period.start(today)
        val inRange = sets.filter { it.exerciseId == exerciseId && (start == null || !it.date.isBefore(start)) && !it.date.isAfter(today) }
        return inRange
            .groupBy { it.date }
            .map { (date, daySets) ->
                val value = when (type) {
                    GraphType.ESTIMATED_1RM -> daySets.maxOf { WorkoutAnalysis.estimatedOneRepMax(kg(it), it.reps) }
                    GraphType.MAX_WEIGHT -> daySets.maxOf { kg(it) }
                    GraphType.VOLUME -> daySets.sumOf { kg(it) * it.reps }
                }
                SeriesPoint(date, value)
            }
            .sortedBy { it.date }
    }

    private fun kg(set: LoggedSet): Double = Equipment.toKg(set.weight, set.unit)
}
