package com.fitnotesbetter.core.workout

import com.fitnotesbetter.core.model.WeightUnit
import kotlin.test.Test
import kotlin.test.assertEquals

class WorkoutSummaryTest {

    @Test
    fun totalsPerExerciseAndOverall() {
        val w = ActiveWorkout.startFree(0L)
            .addSet("Squat", 5, 100.0, WeightUnit.KG)
            .addSet("Bench", 8, 60.0, WeightUnit.KG)
            .addSet("Bench", 6, 65.0, WeightUnit.KG)
            .finish(30 * 60_000L)

        val s = w.summary()

        assertEquals(30 * 60_000L, s.durationMillis)
        assertEquals(3, s.totalSets)
        assertEquals(19, s.totalReps)
        assertEquals(500.0 + 480.0 + 390.0, s.totalVolumeKg)
        assertEquals(listOf("Squat", "Bench"), s.exercises.map { it.name })
        val bench = s.exercises[1]
        assertEquals(2, bench.sets)
        assertEquals(14, bench.reps)
        assertEquals(870.0, bench.volumeKg)
        assertEquals(65.0, bench.topWeightKg)
    }

    @Test
    fun plannedExercisesWithoutSetsAreLeftOut() {
        val w = ActiveWorkout.startFromPlan("Push", listOf("Bench", "Fly"), 0L).addSet("Bench", 5, 50.0, WeightUnit.KG)
        assertEquals(listOf("Bench"), w.summary().exercises.map { it.name })
    }

    @Test
    fun runningWorkoutUsesTheGivenClock() {
        assertEquals(90_000L, ActiveWorkout.startFree(10_000L).summary(nowMillis = 100_000L).durationMillis)
    }
}
