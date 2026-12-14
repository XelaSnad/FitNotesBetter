package com.fitnotesbetter.core.model

/**
 * FitNotes' distance units with their ids and metres per unit, read from the APK's DistanceUnit enum.
 * Which unit a logged distance is stored in is not confirmed: the sample backup has no cardio sets, so
 * distances are still shown as stored. These units are for converting once that is known.
 */
enum class DistanceUnit(val id: Long, val label: String, val metresPerUnit: Double) {
    METRES(2, "m", 1.0),
    KILOMETRES(3, "km", 1000.0),
    FEET(4, "ft", 0.3048),
    MILES(5, "mi", 1609.34);

    /** Converts [value] in this unit to [target]. */
    fun convert(value: Double, target: DistanceUnit): Double = value * metresPerUnit / target.metresPerUnit

    companion object {
        fun fromId(id: Long): DistanceUnit? = entries.firstOrNull { it.id == id }
    }
}
