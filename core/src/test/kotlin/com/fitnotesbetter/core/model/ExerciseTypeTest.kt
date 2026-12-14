package com.fitnotesbetter.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExerciseTypeTest {

    @Test
    fun mapsEveryFitNotesCodeFromTheApk() {
        assertEquals(ExerciseType.WEIGHT_AND_REPS, ExerciseType.fromCode(0))
        assertEquals(ExerciseType.DISTANCE_AND_TIME, ExerciseType.fromCode(1))
        assertEquals(ExerciseType.WEIGHT_AND_DISTANCE, ExerciseType.fromCode(2))
        assertEquals(ExerciseType.WEIGHT_AND_TIME, ExerciseType.fromCode(3))
        assertEquals(ExerciseType.REPS_AND_DISTANCE, ExerciseType.fromCode(4))
        assertEquals(ExerciseType.REPS_AND_TIME, ExerciseType.fromCode(5))
        assertEquals(ExerciseType.WEIGHT, ExerciseType.fromCode(6))
        assertEquals(ExerciseType.REPS, ExerciseType.fromCode(7))
        assertEquals(ExerciseType.DISTANCE, ExerciseType.fromCode(8))
        assertEquals(ExerciseType.TIME, ExerciseType.fromCode(9))
        assertNull(ExerciseType.fromCode(10))
    }

    @Test
    fun codesAreUnique() {
        assertEquals(ExerciseType.entries.size, ExerciseType.entries.map { it.code }.distinct().size)
    }

    @Test
    fun timeOnlyTypeUsesTimeNotReps() {
        assertFalse(ExerciseType.TIME.usesReps)
        assertTrue(ExerciseType.TIME.usesTime)
    }

    @Test
    fun onlyPlankStyleWeightedTypesHaveOptionalWeight() {
        assertTrue(ExerciseType.WEIGHT_AND_TIME.weightOptional)
        assertTrue(ExerciseType.WEIGHT_AND_DISTANCE.weightOptional)
        assertFalse(ExerciseType.WEIGHT_AND_REPS.weightOptional)
    }
}
