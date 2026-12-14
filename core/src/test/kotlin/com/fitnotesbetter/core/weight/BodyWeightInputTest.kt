package com.fitnotesbetter.core.weight

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BodyWeightInputTest {
    @Test
    fun acceptsWeightWithOptionalBodyFat() {
        assertEquals(ValidBodyWeight(81.4, 0.0), BodyWeightInput.validate("81,4", "").first)
        assertEquals(ValidBodyWeight(80.0, 12.5), BodyWeightInput.validate("80", "12.5").first)
    }

    @Test
    fun rejectsBadValues() {
        assertEquals("Enter a weight", BodyWeightInput.validate("", "").second)
        assertEquals("Weight must be a number", BodyWeightInput.validate("abc", "").second)
        assertEquals("Weight must be between 0 and 500 kg", BodyWeightInput.validate("0", "").second)
        assertEquals("Body fat must be between 0 and 100", BodyWeightInput.validate("80", "120").second)
        assertNull(BodyWeightInput.validate("80", "10").second)
    }
}
