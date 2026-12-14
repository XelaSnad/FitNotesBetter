package com.fitnotesbetter.core.calc

/** Plates loaded on one side of the bar, and what is left over if the target can't be matched exactly. */
data class PlateLoad(val barWeight: Double, val platesPerSide: List<Double>, val remainderPerSide: Double) {
    /** Bar plus both sides, not counting any remainder. */
    val achievedTotal: Double get() = barWeight + platesPerSide.sum() * 2
}

/** Plate and warm-up calculators. No Android dependency. */
object Calculators {

    /**
     * Greedy plate loading. Uses the largest plate that fits, repeatedly, from [availablePlates] (kg per plate, each
     * available in unlimited quantity). [barWeight] is the empty bar. Returns plates for one side.
     */
    fun platesForTarget(targetTotal: Double, barWeight: Double, availablePlates: List<Double>): PlateLoad {
        require(targetTotal >= barWeight) { "Target is lighter than the bar" }
        require(availablePlates.all { it > 0 }) { "Plate weights must be positive" }
        var perSide = (targetTotal - barWeight) / 2
        val plates = mutableListOf<Double>()
        for (plate in availablePlates.sortedDescending()) {
            while (perSide + 1e-9 >= plate) {
                plates += plate
                perSide -= plate
            }
        }
        return PlateLoad(barWeight, plates, remainderPerSide = if (perSide < 1e-9) 0.0 else perSide)
    }

    /**
     * Warm-up weights from the empty bar up to [workingWeight], at [percentages] of it, each rounded down to the
     * nearest multiple of [roundTo]. The bar itself is the first step when [includeBar] is true.
     */
    fun warmUps(
        workingWeight: Double,
        barWeight: Double,
        percentages: List<Double> = listOf(0.4, 0.6, 0.8),
        roundTo: Double = 2.5,
        includeBar: Boolean = true,
    ): List<Double> {
        require(roundTo > 0) { "roundTo must be positive" }
        val steps = percentages.map { p ->
            val raw = workingWeight * p
            (raw / roundTo).toInt() * roundTo
        }.filter { it > barWeight && it < workingWeight }.distinct()
        return (if (includeBar) listOf(barWeight) else emptyList()) + steps
    }
}
