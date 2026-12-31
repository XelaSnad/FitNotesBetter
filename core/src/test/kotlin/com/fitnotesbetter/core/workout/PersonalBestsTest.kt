package com.fitnotesbetter.core.workout

import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PersonalBestsTest {

    private fun workout() = ActiveWorkout.startFree(0L)

    @Test
    fun reportsAllKindsWhenASetBeatsHistory() {
        val history = listOf(PriorSet("Bench press", 80.0, 5)) // 1RM 93.33, volume 400
        val w = workout().addSet("bench press", 5, 90.0, WeightUnit.KG) // 1RM 105, volume 450

        val pbs = PersonalBests.detect(w, history)

        assertEquals(
            listOf(PersonalBestKind.HEAVIEST_WEIGHT, PersonalBestKind.ESTIMATED_ONE_REP_MAX, PersonalBestKind.BEST_SET_VOLUME),
            pbs.map { it.kind },
        )
        val weight = pbs.first { it.kind == PersonalBestKind.HEAVIEST_WEIGHT }
        assertEquals(90.0, weight.valueKg)
        assertEquals(80.0, weight.previousKg)
        assertEquals("bench press", weight.exerciseName)
    }

    @Test
    fun onlyKindsThatWereBeatenAreReported() {
        val history = listOf(PriorSet("Squat", 100.0, 3)) // weight 100, 1RM 110, volume 300
        val w = workout().addSet("Squat", 10, 60.0, WeightUnit.KG) // weight 60, 1RM 80, volume 600

        assertEquals(listOf(PersonalBestKind.BEST_SET_VOLUME), PersonalBests.detect(w, history).map { it.kind })
    }

    @Test
    fun equalToTheOldBestIsNotARecord() {
        val history = listOf(PriorSet("Row", 70.0, 8))
        assertTrue(PersonalBests.detect(workout().addSet("Row", 8, 70.0, WeightUnit.KG), history).isEmpty())
    }

    @Test
    fun firstTimeExerciseHasNothingToBeat() {
        val w = workout().addSet("Deadlift", 5, 140.0, WeightUnit.KG)
        assertTrue(PersonalBests.detect(w, listOf(PriorSet("Squat", 100.0, 5))).isEmpty())
        assertTrue(PersonalBests.detect(w, emptyList()).isEmpty())
    }

    @Test
    fun bestSetOfTheSessionIsUsedAndPoundsAreConverted() {
        val history = listOf(PriorSet("Press", 40.0, 5))
        val w = workout()
            .addSet("Press", 5, 30.0, WeightUnit.KG)
            .addSet("Press", 5, 100.0, WeightUnit.LB) // 45.359 kg

        val weight = PersonalBests.detect(w, history).first { it.kind == PersonalBestKind.HEAVIEST_WEIGHT }
        assertEquals(100.0 * KG_PER_LB, weight.valueKg, 1e-9)
    }

    @Test
    fun zeroWeightSetsAreIgnored() {
        val history = listOf(PriorSet("Dips", 10.0, 10))
        assertTrue(PersonalBests.detect(workout().addSet("Dips", 20, 0.0, WeightUnit.KG), history).isEmpty())
    }

    @Test
    fun buildsPriorSetsFromTheLogWithPoundsConvertedAndIncompleteSetsSkipped() {
        val log = WorkoutLog(
            categories = listOf(Category(1, "Chest", 0, 0)),
            exercises = listOf(Exercise(1, "Bench press", 1, null, false)),
            sets = listOf(
                LoggedSet(1, 1, LocalDate.of(2026, 1, 1), 100.0, WeightUnit.LB, 5, true, false),
                LoggedSet(2, 1, LocalDate.of(2026, 1, 2), 200.0, WeightUnit.KG, 1, false, false),
                LoggedSet(3, 99, LocalDate.of(2026, 1, 2), 50.0, WeightUnit.KG, 1, true, false),
            ),
        )

        val prior = log.toPriorSets()

        assertEquals(1, prior.size)
        assertEquals("Bench press", prior[0].exerciseName)
        assertEquals(100.0 * KG_PER_LB, prior[0].weightKg, 1e-9)
    }
}
