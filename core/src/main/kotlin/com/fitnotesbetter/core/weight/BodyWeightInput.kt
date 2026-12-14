package com.fitnotesbetter.core.weight

/** A validated body weight entry. Body fat is 0 when the user left it blank. */
data class ValidBodyWeight(val weight: Double, val bodyFatPercent: Double)

/** Validates the body weight form. No Android dependency. */
object BodyWeightInput {
    /** Returns the valid entry, or an error message for the form. */
    fun validate(weightText: String, bodyFatText: String): Pair<ValidBodyWeight?, String?> {
        val weight = weightText.trim().replace(',', '.').toDoubleOrNull()
        if (weightText.isBlank()) return null to "Enter a weight"
        if (weight == null || weight.isNaN() || weight.isInfinite()) return null to "Weight must be a number"
        if (weight <= 0 || weight > 500) return null to "Weight must be between 0 and 500 kg"

        val fat = if (bodyFatText.isBlank()) 0.0 else bodyFatText.trim().replace(',', '.').toDoubleOrNull()
        if (fat == null || fat.isNaN() || fat < 0 || fat > 100) return null to "Body fat must be between 0 and 100"

        return ValidBodyWeight(weight, fat) to null
    }
}
