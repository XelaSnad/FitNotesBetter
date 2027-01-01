package com.fitnotesbetter.core.workout

import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.store.InMemoryWorkoutStore
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class CarryOverTest {
    private val today = LocalDate.of(2026, 1, 10)
    private val store = InMemoryWorkoutStore()
    private val squat = store.addExercise("Squat", store.addCategory("Legs", 0).id).id

    private fun set(reps: Int, done: Boolean, date: LocalDate = today) =
        store.addSet(squat, date, 100.0, WeightUnit.KG, reps).id.also { store.setComplete(it, done) }

    @Test
    fun bringsInOnlyTodaysUntickedSetsOnce() {
        set(5, done = true)
        val unticked = set(6, done = false)
        set(7, done = false, date = today.minusDays(1))
        val workout = ActiveWorkout.startFree(0).carryOver(store.snapshot(), today).carryOver(store.snapshot(), today)
        assertEquals(listOf(unticked), workout.exercises.single().sets.map { it.logId })
        assertEquals(0, workout.summary().totalSets)
        assertEquals(0.0, workout.totalVolumeKg)
        assertEquals(1, workout.setDone(0, 0, true).summary().totalSets)
    }

    @Test
    fun followsTheLogAndKeepsSetsAddedInTheWorkout() {
        val first = set(5, done = false)
        val second = set(6, done = false)
        val workout = ActiveWorkout.startFree(0).carryOver(store.snapshot(), today).addSet("Squat", 3, 50.0, WeightUnit.KG)
        store.updateSet(first, 110.0, 8)
        store.setComplete(first, true)
        store.deleteSet(second)
        val sets = workout.syncWith(store.snapshot()).exercises.single().sets
        assertEquals(listOf(first, null), sets.map { it.logId })
        assertEquals(TimedSet(8, 110.0, WeightUnit.KG, done = true, logId = first), sets.first())
    }

    @Test
    fun removesSeveralSetsAtOnce() {
        val workout = ActiveWorkout.startFree(0)
            .addSet("Squat", 1, 10.0, WeightUnit.KG).addSet("Squat", 2, 10.0, WeightUnit.KG)
            .addSet("Bench", 3, 10.0, WeightUnit.KG).addSet("Squat", 4, 10.0, WeightUnit.KG)
        val left = workout.removeSets(setOf(0 to 0, 0 to 2, 1 to 0))
        assertEquals(listOf("Squat"), left.exercises.map { it.name })
        assertEquals(listOf(2), left.exercises.single().sets.map { it.reps })
    }
}
