package com.fitnotesbetter.core.animals

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AnimalEquivalentsTest {

    @Test
    fun listHasOneHundredDistinctAnimalsAsRequired() {
        // Target: max(100, Everfit count + 30) = max(100, 36 + 30) = 100.
        assertEquals(100, Animals.all.size)
        assertEquals(Animals.all.size, Animals.all.map { it.name }.distinct().size)
        assertTrue(Animals.all.all { it.averageKg > 0 })
    }

    @Test
    fun everfitAnimalsAreIncludedWithRealisticWeights() {
        val names = listOf(
            "Chameleon", "Flamingo", "Raccoon", "Corgi", "Fox", "Monkey", "Siberian husky", "Penguin",
            "Golden retriever", "Alpaca", "Panda", "Rhino", "Lion", "Crocodile", "Northern giraffe", "Narwhal",
            "Walrus", "Elephant", "King Kong", "Humpback whale", "Killer whale", "Blue whale", "Toucan", "Llama",
            "Kangaroo", "Wolf", "Rooster", "Umbrella cockatoo", "Albatross", "Ostrich", "Cow", "Sheep", "Camel",
            "Goat", "Horse", "Squirrel",
        )
        assertEquals(Animals.EVERFIT_PARITY_COUNT, names.size)
        assertEquals(names, Animals.all.take(Animals.EVERFIT_PARITY_COUNT).map { it.name })

        // Realistic averages, not Everfit's table values (200 kg sheep, 8800 kg elephant).
        fun kg(name: String) = Animals.all.single { it.name == name }.averageKg
        assertEquals(80.0, kg("Sheep"))
        assertEquals(4500.0, kg("Elephant"))
        assertEquals(32.0, kg("Golden retriever"))
    }

    @Test
    fun sheepAtTheReferenceWeightGivesFourForThreeHundredSixtyKg() {
        // The reference screenshot shows 360 kg as "4 Sheep" at 91 kg. The APK lists sheep at 200 kg.
        val referenceSheep = Animal("Sheep (screenshot)", 91.0)
        val result = AnimalEquivalents.pick(360.0, listOf(referenceSheep))
        assertEquals(4, result?.count)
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
