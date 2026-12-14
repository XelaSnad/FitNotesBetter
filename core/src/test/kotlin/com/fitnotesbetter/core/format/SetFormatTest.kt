package com.fitnotesbetter.core.format

import com.fitnotesbetter.core.model.ExerciseType
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class SetFormatTest {

    private fun set(weight: Double = 0.0, reps: Int = 0, distance: Double = 0.0, seconds: Int = 0) =
        LoggedSet(1, 1, LocalDate.of(2026, 12, 1), weight, WeightUnit.KG, reps, true, false, distance, seconds)

    @Test
    fun weightAndRepsLikeBefore() {
        assertEquals("82.5 kg x 6", SetFormat.describe(set(weight = 82.5, reps = 6), ExerciseType.WEIGHT_AND_REPS))
    }

    @Test
    fun timeOnlyShowsDuration() {
        assertEquals("1:30", SetFormat.describe(set(seconds = 90), ExerciseType.TIME))
    }

    @Test
    fun distanceAndTime() {
        assertEquals("distance 5000, 20:00", SetFormat.describe(set(distance = 5000.0, seconds = 1200), ExerciseType.DISTANCE_AND_TIME))
    }

    @Test
    fun longDurationsShowHours() {
        assertEquals("1:02:03", SetFormat.formatDuration(3723))
    }
}
