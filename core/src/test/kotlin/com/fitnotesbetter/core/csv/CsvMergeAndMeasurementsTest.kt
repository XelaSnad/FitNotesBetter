package com.fitnotesbetter.core.csv

import com.fitnotesbetter.core.measure.MeasurementRecord
import com.fitnotesbetter.core.measure.MeasurementType
import com.fitnotesbetter.core.measure.MeasurementUnit
import com.fitnotesbetter.core.model.Category
import com.fitnotesbetter.core.model.Exercise
import com.fitnotesbetter.core.model.LoggedSet
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class CsvMergeAndMeasurementsTest {

    private val existing = WorkoutLog(
        categories = listOf(Category(5, "Chest", 0, 0)),
        exercises = listOf(Exercise(9, "Bench press", 5, notes = null, isFavourite = false)),
        sets = listOf(LoggedSet(3, 9, LocalDate.of(2026, 12, 1), 80.0, WeightUnit.KG, 5, true, false)),
    )

    @Test
    fun mergeReusesExistingExercisesAndAddsNewOnes() {
        val csv = """
            date,category,exercise,weight,unit,reps
            2026-12-02,Chest,Bench press,82.5,kg,5
            2026-12-02,Back,Pulldown,50,kg,10
            2026-12-03,Chest,Bench press,135,lb,3
        """.trimIndent()
        val merged = WorkoutCsv.merge(existing, WorkoutCsv.read(csv).log)

        assertEquals(listOf("Chest", "Back"), merged.categories.map { it.name })
        assertEquals(listOf("Bench press", "Pulldown"), merged.exercises.map { it.name })
        assertEquals(4, merged.sets.size)
        assertEquals(listOf(3L, 4L, 5L, 6L), merged.sets.map { it.id })
        assertEquals(listOf(9L, 10L, 9L), merged.sets.drop(1).map { it.exerciseId })
        assertEquals(listOf(WeightUnit.KG, WeightUnit.KG, WeightUnit.LB), merged.sets.drop(1).map { it.unit })
    }

    @Test
    fun csvWrittenByTheAppReadsBackAfterMerge() {
        val text = WorkoutCsv.write(existing)
        val empty = WorkoutLog(emptyList(), emptyList(), emptyList())
        val merged = WorkoutCsv.merge(empty, WorkoutCsv.read(text).log)
        assertEquals(1, merged.sets.size)
        assertEquals("Bench press", merged.exercises.single().name)
        assertEquals(80.0, merged.sets.single().weight)
    }

    @Test
    fun measurementCsvHasOneRowPerReadingSortedByDate() {
        val log = WorkoutLog(
            categories = emptyList(), exercises = emptyList(), sets = emptyList(),
            measurementTypes = listOf(MeasurementType(1, "Waist", MeasurementUnit.CM), MeasurementType(2, "Body fat", MeasurementUnit.PERCENT)),
            measurementRecords = listOf(
                MeasurementRecord(2, 1, LocalDate.of(2026, 12, 2), 84.5),
                MeasurementRecord(1, 2, LocalDate.of(2026, 12, 1), 14.0),
            ),
        )
        assertEquals(
            "date,measurement,value,unit\n2026-12-01,Body fat,14,%\n2026-12-02,Waist,84.5,cm\n",
            MeasurementCsv.write(log),
        )
    }
}
