package com.fitnotesbetter.core.equipment

import com.fitnotesbetter.core.model.WeightUnit

/** An empty bar. [weight] is in [unit]. A barbell with exerciseId 0 is the default bar. */
data class Barbell(
    val id: Long,
    val weight: Double,
    val unit: WeightUnit,
    val exerciseId: Long = 0L,
) {
    val weightKg: Double get() = Equipment.toKg(weight, unit)
}

/**
 * A plate size the user owns. [count] is how many they have, and [enabled] marks the ones in use for loading.
 * [colour] is an ARGB value, and the ratios are how FitNotes draws the plate.
 */
data class Plate(
    val id: Long,
    val weight: Double,
    val unit: WeightUnit,
    val count: Int,
    val enabled: Boolean,
    val colourArgb: Int = 0,
    val widthRatio: Double = 1.0,
    val heightRatio: Double = 1.0,
) {
    val weightKg: Double get() = Equipment.toKg(weight, unit)
}

object Equipment {
    private const val KG_PER_LB = 0.45359237

    /** Converts [weight] from [from] to [to]. Same units return the value unchanged. */
    fun convert(weight: Double, from: WeightUnit, to: WeightUnit): Double =
        if (from == to) weight else if (to == WeightUnit.KG) toKg(weight, from) else toKg(weight, from) / KG_PER_LB

    fun toKg(weight: Double, unit: WeightUnit): Double = when (unit) {
        WeightUnit.KG -> weight
        WeightUnit.LB -> weight * KG_PER_LB
    }

    /** Plate weights in kg for the enabled plates, heaviest first, one entry per plate size. */
    fun enabledPlateWeightsKg(plates: List<Plate>): List<Double> =
        plates.filter { it.enabled && it.count > 0 }.map { it.weightKg }.sortedDescending()

    /** The barbell for [exerciseId] if there is one, otherwise the default bar (exerciseId 0), in kg. */
    fun barWeightKg(barbells: List<Barbell>, exerciseId: Long): Double? =
        (barbells.firstOrNull { it.exerciseId == exerciseId } ?: barbells.firstOrNull { it.exerciseId == 0L })?.weightKg
}
