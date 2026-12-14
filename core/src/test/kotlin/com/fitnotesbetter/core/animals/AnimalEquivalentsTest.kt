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
    fun everfitParityEntriesMatchTheApkWeights() {
        val expected = listOf(
            "Chameleon" to 0.5, "Flamingo" to 8.8, "Raccoon" to 14.0, "Corgi" to 24.0, "Fox" to 31.0,
            "Monkey" to 42.0, "Siberian husky" to 44.0, "Penguin" to 51.0, "Golden retriever" to 65.0,
            "Alpaca" to 150.0, "Panda" to 185.0, "Rhino" to 3080.0, "Lion" to 420.0,
            "Crocodile" to 990.0, "Northern giraffe" to 1800.0, "Narwhal" to 2100.0, "Walrus" to 2200.0,
            "Elephant" to 8800.0, "King Kong" to 20000.0, "Humpback whale" to 66000.0,
            "Killer whale" to 80000.0, "Blue whale" to 110000.0, "Toucan" to 1.7, "Llama" to 364.0,
            "Kangaroo" to 200.0, "Wolf" to 108.0, "Rooster" to 7.0, "Umbrella cockatoo" to 1.5,
            "Albatross" to 20.0, "Ostrich" to 270.0, "Cow" to 1400.0, "Sheep" to 200.0,
            "Camel" to 1100.0, "Goat" to 150.0, "Horse" to 1540.0, "Squirrel" to 1.5,
        )
        assertEquals(Animals.EVERFIT_PARITY_COUNT, expected.size)
        val parity = Animals.all.take(Animals.EVERFIT_PARITY_COUNT)
        assertEquals(expected, parity.map { it.name to it.averageKg })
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
