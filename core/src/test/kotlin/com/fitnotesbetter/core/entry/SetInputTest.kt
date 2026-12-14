package com.fitnotesbetter.core.entry

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SetInputTest {

    @Test
    fun acceptsDecimalCommaAndTrimsSpaces() {
        val (set, errors) = SetInput.validate(" 82,5 ", " 8 ")
        assertEquals(ValidSet(82.5, 8), set)
        assertNull(errors)
    }

    @Test
    fun reportsEachFieldSeparately() {
        val (set, errors) = SetInput.validate("", "0")
        assertNull(set)
        assertEquals("Enter a weight", errors!!.weight)
        assertEquals("Reps must be at least 1", errors.reps)
    }

    @Test
    fun rejectsNonNumbersAndOutOfRange() {
        assertEquals("Weight must be a number", SetInput.validate("abc", "5").second!!.weight)
        assertEquals("Weight can't be negative", SetInput.validate("-5", "5").second!!.weight)
        assertEquals("Reps must be a whole number", SetInput.validate("50", "5.5").second!!.reps)
        assertEquals("Reps must be at most 1000", SetInput.validate("50", "1001").second!!.reps)
    }

    @Test
    fun zeroWeightIsAllowedForBodyweightSets() {
        assertEquals(ValidSet(0.0, 12), SetInput.validate("0", "12").first)
    }
}
