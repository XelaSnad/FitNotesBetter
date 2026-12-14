package com.fitnotesbetter.core.measure

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MeasurementsTest {

    @Test
    fun latestRecordPerTypeIsMostRecentDate() {
        val records = listOf(
            MeasurementRecord(1, 10, LocalDate.of(2026, 10, 1), 90.0),
            MeasurementRecord(2, 10, LocalDate.of(2026, 12, 1), 88.5),
            MeasurementRecord(3, 11, LocalDate.of(2026, 11, 1), 40.0),
        )
        val latest = MeasurementInput.latestByType(records)
        assertEquals(88.5, latest.getValue(10).value)
        assertEquals(40.0, latest.getValue(11).value)
        assertNull(latest[12])
    }

    @Test
    fun validatesNameAndValue() {
        assertEquals("Enter a name", MeasurementInput.validateName(" "))
        assertEquals(null, MeasurementInput.validateName("Waist"))
        assertEquals("Enter a value", MeasurementInput.validateValue("").second)
        assertEquals("Value must be a number", MeasurementInput.validateValue("abc").second)
        assertEquals("Value must be between 0 and 1000", MeasurementInput.validateValue("0").second)
        assertEquals(88.5, MeasurementInput.validateValue("88,5").first)
    }

    @Test
    fun parsesUnitSymbols() {
        assertEquals(MeasurementUnit.PERCENT, MeasurementUnit.fromSymbol("%"))
        assertNull(MeasurementUnit.fromSymbol("stone"))
    }
}
