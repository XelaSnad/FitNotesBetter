package com.fitnotesbetter.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ExerciseTypeTest {

    @Test
    fun mapsConfirmedFitNotesCodes() {
        assertEquals(ExerciseType.WEIGHT_AND_REPS, ExerciseType.fromCode(0))
        assertEquals(ExerciseType.DISTANCE_AND_TIME, ExerciseType.fromCode(1))
        assertEquals(ExerciseType.TIME, ExerciseType.fromCode(3))
    }

    @Test
    fun unmappedCodeIsNull() {
        assertNull(ExerciseType.fromCode(2))
    }

    @Test
    fun timeOnlyTypeUsesTimeNotReps() {
        assertEquals(false, ExerciseType.TIME.usesReps)
        assertEquals(true, ExerciseType.TIME.usesTime)
    }
}
