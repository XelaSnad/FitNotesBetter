package com.fitnotesbetter.core.equipment

import com.fitnotesbetter.core.model.WeightUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EquipmentTest {

    private val plates = listOf(
        Plate(1, 20.0, WeightUnit.KG, 20, enabled = true),
        Plate(2, 45.0, WeightUnit.LB, 4, enabled = true),
        Plate(3, 5.0, WeightUnit.KG, 0, enabled = true),
        Plate(4, 1.25, WeightUnit.KG, 20, enabled = false),
        Plate(5, 10.0, WeightUnit.KG, 20, enabled = true),
    )

    @Test
    fun convertsPoundsToKilograms() {
        assertEquals(20.41, Equipment.toKg(45.0, WeightUnit.LB), 0.01)
        assertEquals(20.0, Equipment.toKg(20.0, WeightUnit.KG))
    }

    @Test
    fun convertsBetweenUnits() {
        assertEquals(100.0, Equipment.convert(100.0, WeightUnit.KG, WeightUnit.KG))
        assertEquals(220.46, Equipment.convert(100.0, WeightUnit.KG, WeightUnit.LB), 0.01)
        assertEquals(45.36, Equipment.convert(100.0, WeightUnit.LB, WeightUnit.KG), 0.01)
    }

    @Test
    fun enabledPlatesHeaviestFirstSkippingDisabledAndEmpty() {
        val weights = Equipment.enabledPlateWeightsKg(plates)
        // 45 lb is about 20.41 kg, so it sorts above the 20 kg plate. Disabled and empty sizes are left out.
        assertEquals(3, weights.size)
        assertEquals(20.41, weights[0], 0.01)
        assertEquals(20.0, weights[1])
        assertEquals(10.0, weights[2])
    }

    @Test
    fun barWeightPrefersTheExerciseBarOverTheDefault() {
        val bars = listOf(
            Barbell(1, 20.0, WeightUnit.KG),
            Barbell(2, 15.0, WeightUnit.KG, exerciseId = 7),
        )
        assertEquals(15.0, Equipment.barWeightKg(bars, 7))
        assertEquals(20.0, Equipment.barWeightKg(bars, 8))
        assertNull(Equipment.barWeightKg(emptyList(), 8))
    }
}
