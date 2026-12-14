package com.fitnotesbetter.core.store

import com.fitnotesbetter.core.model.WeightUnit
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class InMemoryWorkoutStoreTest {

    @Test
    fun addsCategoriesExercisesAndSetsWithNewIds() {
        val store = InMemoryWorkoutStore()
        val chest = store.addCategory("Chest")
        val bench = store.addExercise("  Bench Press ", chest.id)
        val s1 = store.addSet(bench.id, LocalDate.of(2026, 8, 5), 80.0, WeightUnit.KG, 8)
        val s2 = store.addSet(bench.id, LocalDate.of(2026, 8, 5), 82.5, WeightUnit.KG, 6)

        assertEquals("Bench Press", bench.name)
        assertEquals(listOf(s1.id, s2.id), store.snapshot().sets.map { it.id })
        assertEquals(1, store.snapshot().categories.size)
    }

    @Test
    fun rejectsUnknownReferencesAndBadValues() {
        val store = InMemoryWorkoutStore()
        assertFailsWith<IllegalArgumentException> { store.addExercise("Squat", categoryId = 99) }
        val legs = store.addCategory("Legs")
        val squat = store.addExercise("Squat", legs.id)
        assertFailsWith<IllegalArgumentException> { store.addSet(squat.id, LocalDate.now(), 100.0, WeightUnit.KG, 0) }
        assertFailsWith<IllegalArgumentException> { store.addSet(42, LocalDate.now(), 100.0, WeightUnit.KG, 5) }
    }

    @Test
    fun replaceAllSwapsEverything() {
        val store = InMemoryWorkoutStore()
        store.addCategory("Old")
        store.replaceAll(com.fitnotesbetter.core.model.WorkoutLog(emptyList(), emptyList(), emptyList()))
        assertEquals(0, store.snapshot().categories.size)
        val c = store.addCategory("New")
        assertEquals(1L, c.id)
    }
}

class InMemoryWorkoutStoreEditTest {

    @Test
    fun updateRenamesAndMovesAnExercise() {
        val store = InMemoryWorkoutStore()
        val chest = store.addCategory("Chest")
        val legs = store.addCategory("Legs")
        val ex = store.addExercise("Bench", chest.id)
        store.updateExercise(ex.id, "  Flat Bench ", legs.id, "Pause")
        val updated = store.snapshot().exercises.single()
        assertEquals("Flat Bench", updated.name)
        assertEquals(legs.id, updated.categoryId)
        assertEquals("Pause", updated.notes)
    }

    @Test
    fun deleteRemovesExerciseAndItsSetsOnly() {
        val store = InMemoryWorkoutStore()
        val c = store.addCategory("Chest")
        val a = store.addExercise("Bench", c.id)
        val b = store.addExercise("Fly", c.id)
        store.addSet(a.id, LocalDate.of(2026, 8, 1), 80.0, WeightUnit.KG, 8)
        store.addSet(b.id, LocalDate.of(2026, 8, 1), 20.0, WeightUnit.KG, 12)
        store.deleteExercise(a.id)
        val snap = store.snapshot()
        assertEquals(listOf(b.id), snap.exercises.map { it.id })
        assertEquals(listOf(b.id), snap.sets.map { it.exerciseId })
    }

    @Test
    fun bodyWeightIsStoredAndValidated() {
        val store = InMemoryWorkoutStore()
        store.addBodyWeight(LocalDate.of(2026, 8, 6), 81.4, 0.0, null)
        assertEquals(81.4, store.snapshot().bodyWeights.single().weight)
        assertFailsWith<IllegalArgumentException> { store.addBodyWeight(LocalDate.of(2026, 8, 7), 0.0, 10.0, null) }
        assertFailsWith<IllegalArgumentException> { store.addBodyWeight(LocalDate.of(2026, 8, 7), 80.0, 101.0, null) }
    }
}

class InMemoryWorkoutStoreRoutineTest {

    @Test
    fun buildsRoutineWithSectionsAndExercises() {
        val store = InMemoryWorkoutStore()
        val chest = store.addCategory("Chest")
        val bench = store.addExercise("Bench", chest.id)
        val routine = store.addRoutine("Push")
        val section = store.addRoutineSection(routine.id, "Main")
        store.addRoutineExercise(section.id, bench.id, 3, 8)

        val saved = store.snapshot().routines.single()
        assertEquals("Push", saved.name)
        assertEquals("Main", saved.sections.single().name)
        assertEquals(listOf(bench.id), saved.sections.single().exercises.map { it.exerciseId })
        assertEquals(3, saved.sections.single().exercises.single().targetSets)
    }

    @Test
    fun rejectsUnknownSectionAndBadTargets() {
        val store = InMemoryWorkoutStore()
        val c = store.addCategory("Chest")
        val bench = store.addExercise("Bench", c.id)
        val routine = store.addRoutine("Push")
        assertFailsWith<IllegalArgumentException> { store.addRoutineSection(99, "X") }
        assertFailsWith<IllegalArgumentException> { store.addRoutineExercise(77, bench.id, 3, 8) }
        val section = store.addRoutineSection(routine.id, "Main")
        assertFailsWith<IllegalArgumentException> { store.addRoutineExercise(section.id, bench.id, 0, 8) }
    }

    @Test
    fun deleteRoutineRemovesOnlyThatRoutine() {
        val store = InMemoryWorkoutStore()
        val a = store.addRoutine("A")
        store.addRoutine("B")
        store.deleteRoutine(a.id)
        assertEquals(listOf("B"), store.snapshot().routines.map { it.name })
    }
}

class InMemoryWorkoutStoreDetailsTest {
    @Test
    fun setsNotesAndFavouriteWithoutChangingName() {
        val store = InMemoryWorkoutStore()
        val c = store.addCategory("Back")
        val row = store.addExercise("Row", c.id)
        store.setExerciseDetails(row.id, "  Elbows in  ", true)
        val saved = store.snapshot().exercises.single()
        assertEquals("Row", saved.name)
        assertEquals("Elbows in", saved.notes)
        assertEquals(true, saved.isFavourite)
        store.setExerciseDetails(row.id, "   ", false)
        assertEquals(null, store.snapshot().exercises.single().notes)
    }
}

class InMemoryWorkoutStoreMeasurementTest {
    @Test
    fun storesTypesAndRecordsAndRejectsUnknownType() {
        val store = InMemoryWorkoutStore()
        val waist = store.addMeasurementType("Waist", com.fitnotesbetter.core.measure.MeasurementUnit.CM)
        store.addMeasurementRecord(waist.id, LocalDate.of(2026, 12, 1), 84.0)
        val snap = store.snapshot()
        assertEquals("Waist", snap.measurementTypes.single().name)
        assertEquals(84.0, snap.measurementRecords.single().value)
        assertFailsWith<IllegalArgumentException> { store.addMeasurementRecord(99, LocalDate.now(), 1.0) }
    }
}
