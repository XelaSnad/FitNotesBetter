package com.fitnotesbetter.app.ui

import android.graphics.Color
import android.graphics.drawable.LayerDrawable
import android.widget.ImageView
import android.widget.LinearLayout
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.fitnotesbetter.app.R
import org.junit.Rule
import org.junit.Test

/** The launcher icon's layers, unmasked: the colour icon, then the themed (monochrome) one. */
class LauncherIconSnapshotTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5.copy(screenHeight = 2160))

    @Test
    fun launcherIcon() {
        val context = paparazzi.context
        val colour = LayerDrawable(
            arrayOf(
                context.getDrawable(R.drawable.ic_launcher_background)!!,
                context.getDrawable(R.drawable.ic_launcher_foreground)!!,
            ),
        )
        val column = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            addView(ImageView(context).apply { setImageDrawable(colour) }, LinearLayout.LayoutParams(1080, 1080))
            addView(
                ImageView(context).apply {
                    setBackgroundColor(Color.DKGRAY)
                    setImageResource(R.drawable.ic_launcher_monochrome)
                },
                LinearLayout.LayoutParams(1080, 1080),
            )
        }
        paparazzi.snapshot(column)
    }
}
