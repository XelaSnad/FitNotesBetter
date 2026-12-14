package com.fitnotesbetter.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DistanceUnitTest {

    @Test
    fun idsMatchTheApk() {
        assertEquals(DistanceUnit.METRES, DistanceUnit.fromId(2))
        assertEquals(DistanceUnit.KILOMETRES, DistanceUnit.fromId(3))
        assertEquals(DistanceUnit.FEET, DistanceUnit.fromId(4))
        assertEquals(DistanceUnit.MILES, DistanceUnit.fromId(5))
        assertNull(DistanceUnit.fromId(0))
    }

    @Test
    fun convertsBetweenUnits() {
        assertEquals(5.0, DistanceUnit.METRES.convert(5000.0, DistanceUnit.KILOMETRES), 1e-9)
        assertEquals(5000.0, DistanceUnit.KILOMETRES.convert(5.0, DistanceUnit.METRES), 1e-9)
        assertEquals(1609.34, DistanceUnit.MILES.convert(1.0, DistanceUnit.METRES), 1e-9)
    }
}
