package com.fitnotesbetter.core.measure

import java.time.LocalDate

enum class MeasurementUnit(val symbol: String) {
    CM("cm"),
    IN("in"),
    PERCENT("%");

    companion object {
        fun fromSymbol(value: String): MeasurementUnit? = entries.firstOrNull { it.symbol == value }
    }
}

/** A body measurement the user tracks, such as waist or neck. */
data class MeasurementType(val id: Long, val name: String, val unit: MeasurementUnit)

/** One reading of a measurement on a date. */
data class MeasurementRecord(val id: Long, val typeId: Long, val date: LocalDate, val value: Double)

/** Validation for the measurement forms. No Android dependency. */
object MeasurementInput {
    fun validateName(name: String): String? = when {
        name.isBlank() -> "Enter a name"
        name.trim().length > 40 -> "Name must be at most 40 characters"
        else -> null
    }

    /** Returns the value, or null with an error message. */
    fun validateValue(text: String): Pair<Double?, String?> {
        val value = text.trim().replace(',', '.').toDoubleOrNull()
        return when {
            text.isBlank() -> null to "Enter a value"
            value == null || value.isNaN() || value.isInfinite() -> null to "Value must be a number"
            value <= 0 || value > 1000 -> null to "Value must be between 0 and 1000"
            else -> value to null
        }
    }

    /** Latest record for each type, or none when a type has no readings. */
    fun latestByType(records: List<MeasurementRecord>): Map<Long, MeasurementRecord> =
        records.groupBy { it.typeId }.mapValues { (_, list) ->
            list.sortedWith(compareByDescending<MeasurementRecord> { it.date }.thenByDescending { it.id }).first()
        }
}
