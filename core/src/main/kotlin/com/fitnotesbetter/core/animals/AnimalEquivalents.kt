package com.fitnotesbetter.core.animals

import kotlin.math.abs

/** An animal with a typical adult weight in kg, used as the unit for volume comparisons. */
data class Animal(val name: String, val averageKg: Double) {
    /** Plural form used when the count is not one, e.g. "Wolves", "Siberian huskies". */
    val plural: String get() = Plurals.of(name)
}

/** The animal chosen to describe a volume. [count] is the whole number shown; [exactCount] is the raw division. */
data class AnimalEquivalent(val animal: Animal, val count: Int, val exactCount: Double) {
    /** The animal name with the right number: "1 Sheep", "4 Sheep" (plural form for counts other than one). */
    fun label(): String = "$count ${if (count == 1) animal.name else animal.plural}"
}

object AnimalEquivalents {

    /** Counts above this read badly ("1,284 hummingbirds"), so such animals are skipped. */
    const val MAX_READABLE_COUNT = 100

    /** A count is "readable" when it is within this share of a whole number, e.g. 3.96 is 4. */
    const val READABLE_TOLERANCE = 0.05

    /**
     * Picks the animal that describes [totalKg] with a readable count.
     *
     * 1. Keep animals whose rounded count is 1 to [MAX_READABLE_COUNT].
     * 2. Keep those whose exact count is within [READABLE_TOLERANCE] of that whole number.
     * 3. Prefer counts of two or more, then take the heaviest animal, so the count stays small.
     * 4. If no animal lands near a whole number, take the one with the smallest relative error.
     *
     * Returns null when the total is zero, negative or not finite.
     */
    fun pick(totalKg: Double, animals: List<Animal> = Animals.all): AnimalEquivalent? {
        if (!totalKg.isFinite() || totalKg <= 0.0) return null

        val candidates = animals.mapNotNull { animal ->
            val exact = totalKg / animal.averageKg
            val whole = Math.round(exact).toInt()
            if (whole in 1..MAX_READABLE_COUNT) Candidate(animal, exact, whole) else null
        }
        if (candidates.isEmpty()) return null

        val readable = candidates.filter { abs(it.exact - it.whole) <= READABLE_TOLERANCE * it.whole }
        val best = if (readable.isNotEmpty()) {
            readable.filter { it.whole >= 2 }.ifEmpty { readable }.maxBy { it.animal.averageKg }
        } else {
            candidates.minBy { abs(it.exact - it.whole) / it.whole }
        }
        return AnimalEquivalent(best.animal, best.whole, best.exact)
    }

    private class Candidate(val animal: Animal, val exact: Double, val whole: Int)
}
