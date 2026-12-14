package com.fitnotesbetter.app.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.equipment.Barbell
import com.fitnotesbetter.core.equipment.Plate
import com.fitnotesbetter.core.model.WeightUnit
import org.junit.Rule
import org.junit.Test

class EquipmentSnapshotTest {
    @get:Rule val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun barsAndPlates() {
        paparazzi.snapshot {
            FitNotesTheme {
                EquipmentContent(
                    barbells = listOf(Barbell(1, 20.0, WeightUnit.KG)),
                    plates = listOf(
                        Plate(1, 20.0, WeightUnit.KG, 20, enabled = true),
                        Plate(2, 1.25, WeightUnit.KG, 20, enabled = false),
                    ),
                    unit = WeightUnit.KG,
                    onAddBarbell = {}, onDeleteBarbell = {}, onAddPlate = { _, _ -> },
                    onSetPlateEnabled = { _, _ -> }, onDeletePlate = {}, onBack = {},
                )
            }
        }
    }
}
