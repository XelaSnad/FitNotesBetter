package com.fitnotesbetter.core.animals

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AnimalEquivalentsTest {

    @Test
    fun listHasAtLeastOneHundredDistinctAnimals() {
        assertTrue(Animals.all.size >= 100, "found ${Animals.all.size}")
        assertEquals(Animals.all.size, Animals.all.map { it.name }.distinct().size)
        assertTrue(Animals.all.all { it.averageKg > 0 })
    }

    @Test
    fun sheepMatchesTheReferenceScreenshot() {
        // Reference: 360 kg is shown as "4 Sheep" with sheep at 91 kg average.
        val sheep = Animals.all.single { it.name == "Sheep" }
        val result = AnimalEquivalents.pick(360.0, listOf(sheep))
        assertEquals(4, result?.count)
        assertEquals(sheep, result?.animal)
    }

    @Test
    fun zeroOrInvalidVolumeHasNoEquivalent() {
        assertNull(AnimalEquivalents.pick(0.0))
        assertNull(AnimalEquivalents.pick(-5.0))
        assertNull(AnimalEquivalents.pick(Double.NaN))
    }

    @Test
    fun resultIsAlwaysReadable() {
        for (total in listOf(0.5, 12.0, 360.0, 1_234.5, 9_876.0, 25_000.0)) {
            val r = AnimalEquivalents.pick(total) ?: error("no equivalent for $total")
            assertTrue(r.count in 1..AnimalEquivalents.MAX_READABLE_COUNT, "count ${r.count} for $total")
            assertEquals(total / r.animal.averageKg, r.exactCount, 1e-9)
            assertTrue(abs(r.exactCount - r.count) <= AnimalEquivalents.READABLE_TOLERANCE * r.count + 1e-9, "$total -> $r")
        }
    }

    @Test
    fun countIsWholeNumberOfTheChosenAnimal() {
        val r = AnimalEquivalents.pick(1000.0)!!
        assertEquals(Math.round(r.exactCount).toInt(), r.count)
    }
}
