package com.fitnotesbetter.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// The scene is laid out in the habitat's own units.
private const val SCENE_WIDTH = 360f
private const val SCENE_HEIGHT = 260f

// Size of an animal drawing, and where its centre line and its feet are inside it.
private val FigureSize = Size(300f, 270f)
private const val FIGURE_CENTRE = 150f
private const val FIGURE_FEET = 250f

/** Where one animal stands in the scene: the point between its feet, and its size. */
private class Spot(val x: Float, val feet: Float, val scale: Float)

/** One figure per animal, three at most. Later spots are nearer, so they are drawn over earlier ones. */
private fun spotsFor(count: Int): List<Spot> = when (count.coerceIn(1, 3)) {
    1 -> listOf(Spot(180f, 231f, 1f))
    2 -> listOf(Spot(98f, 222f, 0.72f), Spot(262f, 236f, 0.72f))
    else -> listOf(Spot(78f, 212f, 0.54f), Spot(276f, 212f, 0.54f), Spot(180f, 242f, 0.66f))
}

/** The animal in its habitat, repeated up to three times (one per animal lifted). */
@Composable
fun AnimalIllustration(animalName: String, count: Int, modifier: Modifier = Modifier) {
    val art = animalArtFor(animalName) ?: return
    // A vector painter renders at one size at a time, so each spot has its own.
    val figures = spotsFor(count).map { it to painterResource(art.figure) }
    Box(modifier.widthIn(max = 480.dp).fillMaxWidth().aspectRatio(SCENE_WIDTH / SCENE_HEIGHT).clip(RoundedCornerShape(16.dp))) {
        Image(painterResource(art.habitat), contentDescription = null, Modifier.fillMaxSize())
        Canvas(Modifier.fillMaxSize()) {
            val unit = size.width / SCENE_WIDTH
            for ((spot, figure) in figures) {
                val k = unit * spot.scale
                if (art.shadow) {
                    val shadow = Size(192f * k, 16f * k)
                    drawOval(Color(0x26000000), Offset(spot.x * unit - shadow.width / 2f, spot.feet * unit - shadow.height / 2f), shadow)
                }
                translate(spot.x * unit - FIGURE_CENTRE * k, spot.feet * unit - FIGURE_FEET * k) {
                    with(figure) { draw(Size(FigureSize.width * k, FigureSize.height * k)) }
                }
            }
        }
    }
}

/** A small flame drawn from paths. Used instead of an emoji so it looks the same on every device. */
@Composable
fun FlameIcon(modifier: Modifier = Modifier, size: Dp = 28.dp) {
    Canvas(modifier.size(size)) {
        val s = this.size.height / 24f
        scale(s, s, pivot = Offset.Zero) {
            val outer = Path().apply {
                moveTo(12f, 1f)
                cubicTo(14f, 6f, 20f, 9f, 20f, 15f)
                cubicTo(20f, 19.5f, 16.5f, 23f, 12f, 23f)
                cubicTo(7.5f, 23f, 4f, 19.5f, 4f, 15f)
                cubicTo(4f, 12f, 6f, 10f, 7.5f, 8.5f)
                cubicTo(8f, 11f, 9.5f, 12f, 10.5f, 12f)
                cubicTo(10f, 8f, 10.5f, 4.5f, 12f, 1f)
                close()
            }
            drawPath(outer, Color(0xFFFF7043))
            val inner = Path().apply {
                moveTo(12f, 12f)
                cubicTo(14f, 14.5f, 16f, 16f, 16f, 18.5f)
                cubicTo(16f, 20.7f, 14.2f, 22.2f, 12f, 22.2f)
                cubicTo(9.8f, 22.2f, 8f, 20.7f, 8f, 18.5f)
                cubicTo(8f, 16f, 10.5f, 15f, 12f, 12f)
                close()
            }
            drawPath(inner, Color(0xFFFFCA28))
        }
    }
}
