package com.fitnotesbetter.core.store

import com.fitnotesbetter.core.equipment.Barbell
import com.fitnotesbetter.core.equipment.Plate
import com.fitnotesbetter.core.model.WeightUnit
import com.fitnotesbetter.core.model.WorkoutLog
import kotlin.test.Test
import kotlin.test.assertEquals

class InMemoryEquipmentTest {

    @Test
    fun replaceAllKeepsBarbellsAndPlates() {
        val store = InMemoryWorkoutStore()
        val log = WorkoutLog(
            categories = emptyList(),
            exercises = emptyList(),
            sets = emptyList(),
            barbells = listOf(Barbell(1, 45.0, WeightUnit.LB)),
            plates = listOf(Plate(1, 20.0, WeightUnit.KG, 20, enabled = true)),
        )
        store.replaceAll(log)
        val snapshot = store.snapshot()
        assertEquals(log.barbells, snapshot.barbells)
        assertEquals(log.plates, snapshot.plates)
    }
}
