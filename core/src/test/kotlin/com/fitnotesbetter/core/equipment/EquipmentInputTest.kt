package com.fitnotesbetter.core.equipment

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class EquipmentInputTest {
    @Test
    fun weightAcceptsDecimalCommaAndRejectsZero() {
        assertEquals(2.5, EquipmentInput.validateWeight("2,5").first)
        assertEquals("Weight must be above 0", EquipmentInput.validateWeight("0").second)
        assertEquals("Enter a weight", EquipmentInput.validateWeight(" ").second)
    }

    @Test
    fun countMustBeWholeAndNotNegative() {
        assertEquals(20, EquipmentInput.validateCount("20").first)
        assertEquals("Count must be a whole number", EquipmentInput.validateCount("1.5").second)
        assertNull(EquipmentInput.validateCount("0").second)
    }
}
