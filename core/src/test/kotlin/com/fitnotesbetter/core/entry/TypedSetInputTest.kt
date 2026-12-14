package com.fitnotesbetter.core.entry

import com.fitnotesbetter.core.model.ExerciseType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class TypedSetInputTest {

    @Test
    fun weightAndRepsNeedBoth() {
        val (set, errors) = TypedSetInput.validate(ExerciseType.WEIGHT_AND_REPS, "80", "5", "", "")
        assertEquals(TypedSet(80.0, 5, 0.0, 0), set)
        assertNull(errors)
        val (_, badErrors) = TypedSetInput.validate(ExerciseType.WEIGHT_AND_REPS, "", "", "", "")
        assertNotNull(badErrors!!.weight)
        assertNotNull(badErrors.reps)
    }

    @Test
    fun timeOnlyTakesAMinuteColonSecond() {
        val (set, errors) = TypedSetInput.validate(ExerciseType.TIME, "", "", "", "1:30")
        assertEquals(TypedSet(0.0, 0, 0.0, 90), set)
        assertNull(errors)
    }

    @Test
    fun timeOnlyRejectsEmptyAndZero() {
        assertNotNull(TypedSetInput.validate(ExerciseType.TIME, "", "", "", "").second!!.duration)
        assertNotNull(TypedSetInput.validate(ExerciseType.TIME, "", "", "", "0").second!!.duration)
    }

    @Test
    fun distanceAndTimeNeedOneOfThem() {
        val (set, _) = TypedSetInput.validate(ExerciseType.DISTANCE_AND_TIME, "", "", "5000", "")
        assertEquals(5000.0, set!!.distance)
        val (none, errors) = TypedSetInput.validate(ExerciseType.DISTANCE_AND_TIME, "", "", "", "")
        assertNull(none)
        assertNotNull(errors)
    }

    @Test
    fun parsesDurations() {
        assertEquals(90, TypedSetInput.parseDuration("1:30"))
        assertEquals(3723, TypedSetInput.parseDuration("1:02:03"))
        assertEquals(90, TypedSetInput.parseDuration("1.5"))
        assertNull(TypedSetInput.parseDuration("1:75"))
        assertNull(TypedSetInput.parseDuration("abc"))
    }
}
