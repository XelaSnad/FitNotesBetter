package com.fitnotesbetter.core.animals

import kotlin.test.Test
import kotlin.test.assertEquals

class PluralsTest {

    @Test
    fun regularNamesGetAnS() {
        assertEquals("Llamas", Animal("Llama", 1.0).plural)
        assertEquals("Golden retrievers", Animal("Golden retriever", 1.0).plural)
        assertEquals("Siberian huskies", Animal("Siberian husky", 1.0).plural)
        assertEquals("Umbrella cockatoos", Animal("Umbrella cockatoo", 1.0).plural)
        assertEquals("Killer whales", Animal("Killer whale", 1.0).plural)
    }

    @Test
    fun esEndingsAndIrregulars() {
        assertEquals("Walruses", Animal("Walrus", 1.0).plural)
        assertEquals("Ostriches", Animal("Ostrich", 1.0).plural)
        assertEquals("Foxes", Animal("Fox", 1.0).plural)
        assertEquals("Wolves", Animal("Wolf", 1.0).plural)
        assertEquals("Mice", Animal("Mouse", 1.0).plural)
    }

    @Test
    fun unchangedNames() {
        assertEquals("Sheep", Animal("Sheep", 1.0).plural)
        assertEquals("Moose", Animal("Moose", 1.0).plural)
        assertEquals("Atlantic salmon", Animal("Atlantic salmon", 1.0).plural)
    }

    @Test
    fun parenthesisedNoteStaysAtTheEnd() {
        assertEquals("Seals (harbour)", Animal("Seal (harbour)", 1.0).plural)
        assertEquals("Sharks (great white)", Animal("Shark (great white)", 1.0).plural)
    }

    @Test
    fun labelUsesSingularForOneAndPluralOtherwise() {
        val sheep = Animal("Sheep", 91.0)
        val wolf = Animal("Wolf", 40.0)
        assertEquals("1 Sheep", AnimalEquivalent(sheep, 1, 1.0).label())
        assertEquals("4 Sheep", AnimalEquivalent(sheep, 4, 4.0).label())
        assertEquals("3 Wolves", AnimalEquivalent(wolf, 3, 3.0).label())
    }
}
