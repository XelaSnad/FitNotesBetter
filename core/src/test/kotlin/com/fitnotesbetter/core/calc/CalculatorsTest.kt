package com.fitnotesbetter.core.calc

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CalculatorsTest {

    @Test
    fun loadsLargestPlatesFirstPerSide() {
        val load = Calculators.platesForTarget(100.0, 20.0, listOf(25.0, 20.0, 10.0, 5.0, 2.5, 1.25))
        assertEquals(listOf(25.0, 10.0, 5.0), load.platesPerSide) // 40 per side
        assertEquals(0.0, load.remainderPerSide)
        assertEquals(100.0, load.achievedTotal)
    }

    @Test
    fun reportsRemainderWhenTargetCannotBeMatched() {
        val load = Calculators.platesForTarget(102.0, 20.0, listOf(25.0, 10.0, 5.0, 2.5))
        // (102 - 20) / 2 = 41 per side: 25 + 10 + 5 = 40, leaving 1
        assertEquals(listOf(25.0, 10.0, 5.0), load.platesPerSide)
        assertEquals(1.0, load.remainderPerSide)
        assertEquals(100.0, load.achievedTotal)
    }

    @Test
    fun rejectsTargetLighterThanBar() {
        assertFailsWith<IllegalArgumentException> { Calculators.platesForTarget(10.0, 20.0, listOf(5.0)) }
    }

    @Test
    fun warmUpsRoundDownAndSkipDuplicatesAndBarOverlap() {
        val steps = Calculators.warmUps(workingWeight = 100.0, barWeight = 20.0)
        assertEquals(listOf(20.0, 40.0, 60.0, 80.0), steps)
        val light = Calculators.warmUps(workingWeight = 30.0, barWeight = 20.0)
        assertEquals(listOf(20.0, 22.5), light) // 0.8 x 30 rounds down to 22.5
    }
}
