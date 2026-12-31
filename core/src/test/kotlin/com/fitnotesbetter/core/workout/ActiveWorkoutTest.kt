package com.fitnotesbetter.core.workout

import com.fitnotesbetter.core.model.WeightUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ActiveWorkoutTest {

    private val start = 1_000_000L

    @Test
    fun elapsedUsesTheClockAndStopsWhenFinished() {
        val w = ActiveWorkout.startFree(start)
        assertEquals(0L, w.elapsedMillis(start))
        assertEquals(65_000L, w.elapsedMillis(start + 65_000L))

        val done = w.finish(start + 90_000L)
        assertTrue(done.isFinished)
        assertEquals(90_000L, done.elapsedMillis(start + 500_000L))
        assertEquals(90_000L, done.finish(start + 999_000L).elapsedMillis(start + 999_000L), "second finish is ignored")
    }

    @Test
    fun elapsedIsNeverNegativeWhenClockGoesBack() {
        assertEquals(0L, ActiveWorkout.startFree(start).elapsedMillis(start - 5_000L))
    }

    @Test
    fun setsAreGroupedByExerciseIgnoringCaseAndSpaces() {
        val w = ActiveWorkout.startFree(start)
            .addSet("Close-grip bench press", 8, 60.0, WeightUnit.KG)
            .addSet("  close-grip BENCH press ", 6, 65.0, WeightUnit.KG)
            .addSet("Dips", 10, 0.0, WeightUnit.KG)

        assertEquals(listOf("Close-grip bench press", "Dips"), w.exercises.map { it.name })
        assertEquals(2, w.exercises[0].sets.size)
    }

    @Test
    fun volumeIsRepsTimesWeightInKg() {
        val w = ActiveWorkout.startFree(start)
            .addSet("Squat", 5, 100.0, WeightUnit.KG)   // 500
            .addSet("Squat", 10, 20.0, WeightUnit.KG)   // 200
            .addSet("Row", 10, 100.0, WeightUnit.LB)    // 10 * 45.359237 = 453.59237

        assertEquals(500.0 + 200.0 + 453.59237, w.totalVolumeKg, 1e-6)
    }

    @Test
    fun emptyWorkoutHasZeroVolume() {
        assertEquals(0.0, ActiveWorkout.startFree(start).totalVolumeKg)
    }

    @Test
    fun rejectsInvalidSets() {
        val w = ActiveWorkout.startFree(start)
        assertFailsWith<IllegalArgumentException> { w.addSet("", 5, 10.0, WeightUnit.KG) }
        assertFailsWith<IllegalArgumentException> { w.addSet("Squat", 0, 10.0, WeightUnit.KG) }
        assertFailsWith<IllegalArgumentException> { w.addSet("Squat", 5, -1.0, WeightUnit.KG) }
        assertFailsWith<IllegalArgumentException> { w.addSet("Squat", 5, Double.NaN, WeightUnit.KG) }
    }

    @Test
    fun cannotAddSetsAfterFinishing() {
        val done = ActiveWorkout.startFree(start).finish(start + 1_000L)
        assertFailsWith<IllegalStateException> { done.addSet("Squat", 5, 10.0, WeightUnit.KG) }
    }

    @Test
    fun plannedWorkoutSeedsExercisesWithNoSets() {
        val w = ActiveWorkout.startFromPlan(
            title = " Push day ",
            exerciseNames = listOf("Bench press", " ", "Overhead press", "bench press"),
            nowMillis = start,
        )

        assertEquals("Push day", w.plannedTitle)
        assertEquals(listOf("Bench press", "Overhead press"), w.exercises.map { it.name })
        assertTrue(w.exercises.all { it.sets.isEmpty() })
        assertEquals(0.0, w.totalVolumeKg)
        assertFalse(w.isFinished)
    }

    @Test
    fun plannedWorkoutNeedsATitle() {
        assertFailsWith<IllegalArgumentException> { ActiveWorkout.startFromPlan("  ", emptyList(), start) }
    }

    @Test
    fun freeWorkoutHasNoPlannedTitle() {
        assertNull(ActiveWorkout.startFree(start).plannedTitle)
    }

    @Test
    fun formatsElapsedTime() {
        assertEquals("0:00", formatElapsed(0L))
        assertEquals("1:05", formatElapsed(65_000L))
        assertEquals("59:59", formatElapsed(3_599_999L))
        assertEquals("1:00:00", formatElapsed(3_600_000L))
        assertEquals("0:00", formatElapsed(-10L))
    }

    @Test
    fun removeSetDropsOneSetAndTheExerciseWhenItWasTheLast() {
        val w = ActiveWorkout.startFree(start)
            .addSet("Pushup", 10, 0.0, WeightUnit.KG)
            .addSet("Pushup", 12, 0.0, WeightUnit.KG)
            .addSet("Squat", 5, 100.0, WeightUnit.KG)
        val one = w.removeSet(0, 0)
        assertEquals(listOf(12), one.exercises[0].sets.map { it.reps })
        val gone = one.removeSet(0, 0)
        assertEquals(listOf("Squat"), gone.exercises.map { it.name })
        assertEquals(w, w.removeSet(5, 0), "unknown exercise changes nothing")
        assertEquals(w, w.removeSet(0, 9), "unknown set changes nothing")
    }

    @Test
    fun removeSetKeepsPlannedExercisesEvenWithoutSets() {
        val w = ActiveWorkout.startFromPlan("Push day", listOf("Bench"), start).addSet("Bench", 5, 80.0, WeightUnit.KG)
        val cleared = w.removeSet(0, 0)
        assertEquals(1, cleared.exercises.size)
        assertTrue(cleared.exercises[0].sets.isEmpty())
    }

    @Test
    fun removeSetFailsOnAFinishedWorkout() {
        val done = ActiveWorkout.startFree(start).addSet("Pushup", 10, 0.0, WeightUnit.KG).finish(start + 1)
        assertFailsWith<IllegalStateException> { done.removeSet(0, 0) }
    }

    @Test
    fun updateSetChangesOnlyThatSet() {
        val workout = ActiveWorkout.startFree(0L)
            .addSet("Squat", 5, 100.0, WeightUnit.KG)
            .addSet("Squat", 5, 100.0, WeightUnit.KG)
            .updateSet(0, 1, 3, 102.5)
        assertEquals(
            listOf(TimedSet(5, 100.0, WeightUnit.KG), TimedSet(3, 102.5, WeightUnit.KG)),
            workout.exercises.single().sets,
        )
        assertEquals(workout, workout.updateSet(0, 9, 1, 1.0))
        assertFailsWith<IllegalArgumentException> { workout.updateSet(0, 0, 0, 100.0) }
    }
}
