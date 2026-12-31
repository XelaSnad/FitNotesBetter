package com.fitnotesbetter.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.core.animals.Animals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Contact sheets of every animal, so each drawing can be checked against its name. */
class AnimalGallerySnapshotTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5.copy(screenHeight = 2400))

    private val names = Animals.all.map { it.name }

    @Test
    fun everyAnimalHasItsOwnDrawing() {
        val missing = names.filter { animalArtFor(it) == null }
        assertTrue("Animals without their own drawing: $missing", missing.isEmpty())
    }

    private fun page(from: Int, to: Int) = paparazzi.snapshot {
        FitNotesTheme {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                names.subList(from, minOf(to, names.size)).chunked(3).forEach { row ->
                    Row(Modifier.fillMaxWidth()) {
                        row.forEach { n ->
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                AnimalIllustration(n, 1, Modifier.padding(3.dp))
                                Text(n, fontSize = 11.sp, textAlign = TextAlign.Center)
                            }
                        }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }

    @Test fun page1() = page(0, 21)
    @Test fun page2() = page(21, 42)
    @Test fun page3() = page(42, 63)
    @Test fun page4() = page(63, 84)
    @Test fun page5() = page(84, 100)

    @Test
    fun finishSceneZebra() = paparazzi.snapshot { FitNotesTheme(darkTheme = true) { AnimalIllustration("Zebra", 2) } }

    @Test
    fun finishSceneDuckTrio() = paparazzi.snapshot { FitNotesTheme { AnimalIllustration("Duck", 3) } }

    @Test
    fun finishSceneGorilla() = paparazzi.snapshot { FitNotesTheme(darkTheme = true) { AnimalIllustration("Gorilla", 1) } }
}
