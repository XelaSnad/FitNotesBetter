package com.fitnotesbetter.core.equipment

/** Validates the weight typed for a bar or plate. Returns the weight, or an error message. */
object EquipmentInput {
    const val MAX_WEIGHT = 500.0
    const val MAX_COUNT = 999

    fun validateWeight(text: String): Pair<Double?, String?> {
        val value = text.trim().replace(',', '.').toDoubleOrNull()
        return when {
            text.isBlank() -> null to "Enter a weight"
            value == null || value.isNaN() || value.isInfinite() -> null to "Weight must be a number"
            value <= 0 -> null to "Weight must be above 0"
            value > MAX_WEIGHT -> null to "Weight must be at most $MAX_WEIGHT"
            else -> value to null
        }
    }

    fun validateCount(text: String): Pair<Int?, String?> {
        val value = text.trim().toIntOrNull()
        return when {
            text.isBlank() -> null to "Enter a count"
            value == null -> null to "Count must be a whole number"
            value < 0 -> null to "Count can't be negative"
            value > MAX_COUNT -> null to "Count must be at most $MAX_COUNT"
            else -> value to null
        }
    }
}
