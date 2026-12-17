package com.fitnotesbetter.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Broad body plan used to draw an animal. Original vector art, not tied to any one species. */
enum class AnimalShape { QUADRUPED, BIRD, SWIMMER }

private val birds = setOf(
    "hummingbird", "crow", "pigeon", "heron", "kiwi", "duck", "bald eagle", "goose", "pelican", "vulture", "turkey",
    "emu", "rhea", "flamingo", "penguin", "toucan", "rooster", "umbrella cockatoo", "albatross", "ostrich", "parrot",
    "chicken",
)
private val swimmers = setOf(
    "goldfish", "atlantic salmon", "bluefin tuna", "shark (great white)", "dolphin", "humpback whale", "killer whale",
    "blue whale", "narwhal",
)

/** Picks the body plan for an animal by name. Anything not listed is drawn as a four-legged animal. */
fun animalShapeFor(name: String): AnimalShape {
    val key = name.trim().lowercase()
    return when {
        key in birds -> AnimalShape.BIRD
        key in swimmers -> AnimalShape.SWIMMER
        else -> AnimalShape.QUADRUPED
    }
}

private val bodyColors = listOf(
    Color(0xFF9AA5B1), Color(0xFFC49A6C), Color(0xFF8D7B6E), Color(0xFFB0BEC5),
    Color(0xFFD08C52), Color(0xFF78909C), Color(0xFFD9BC92), Color(0xFF6FA8A0),
)

/** A stable body colour for an animal, so the same animal always looks the same. */
fun animalColorFor(name: String): Color =
    bodyColors[(name.trim().lowercase().hashCode() and Int.MAX_VALUE) % bodyColors.size]

private fun Color.darker(amount: Float = 0.2f) = Color(red * (1 - amount), green * (1 - amount), blue * (1 - amount), alpha)
private fun Color.lighter(amount: Float = 0.25f) = Color(red + (1 - red) * amount, green + (1 - green) * amount, blue + (1 - blue) * amount, alpha)

/**
 * A friendly scene: sun disc, sandy hill, tree, and up to three copies of the animal (one per animal lifted).
 * Drawn entirely with Canvas paths, so it needs no image assets.
 */
@Composable
fun AnimalIllustration(animalName: String, count: Int, modifier: Modifier = Modifier, height: Dp = 230.dp) {
    val shape = animalShapeFor(animalName)
    val body = animalColorFor(animalName)
    Canvas(modifier.fillMaxWidth().height(height)) {
        val w = size.width
        val h = size.height

        // Sun disc and hill
        drawCircle(Color(0xFFE6F5EE), radius = h * 0.46f, center = Offset(w * 0.5f, h * 0.46f))
        val hill = Path().apply {
            moveTo(w * 0.14f, h * 0.9f)
            lineTo(w * 0.5f, h * 0.42f)
            lineTo(w * 0.86f, h * 0.9f)
            close()
        }
        drawPath(hill, Color(0xFFF7C873))

        // Tree
        drawRoundRect(Color(0xFFC98B5A), Offset(w * 0.3f, h * 0.2f), Size(w * 0.025f, h * 0.45f), CornerRadius(8f))
        drawCircle(Color(0xFF58D68D), radius = h * 0.12f, center = Offset(w * 0.315f, h * 0.2f))
        drawCircle(Color(0xFF2ECC71), radius = h * 0.08f, center = Offset(w * 0.37f, h * 0.24f))
        drawCircle(Color(0xFF58D68D), radius = h * 0.08f, center = Offset(w * 0.26f, h * 0.25f))

        // Ground shadow
        drawOval(Color(0x22000000), Offset(w * 0.12f, h * 0.86f), Size(w * 0.76f, h * 0.07f))

        // Animals. One figure per animal, three at most, smaller as the count grows.
        val figures = count.coerceIn(1, 3)
        val figureWidth = w * if (figures == 1) 0.44f else if (figures == 2) 0.36f else 0.3f
        val scaleFactor = figureWidth / 100f
        val figureHeight = 70f * scaleFactor
        val totalWidth = figureWidth * figures - figureWidth * 0.18f * (figures - 1)
        val startX = (w - totalWidth) / 2f
        val top = h * 0.88f - figureHeight
        for (i in 0 until figures) {
            val x = startX + i * figureWidth * 0.82f
            translate(x, top) {
                scale(scaleFactor, scaleFactor, pivot = Offset.Zero) {
                    val look = lookFor(animalName)
                    if (look != null) {
                        drawLook(look)
                    } else when (shape) {
                        AnimalShape.QUADRUPED -> drawQuadruped(body)
                        AnimalShape.BIRD -> drawGenericBird(body)
                        AnimalShape.SWIMMER -> drawSwimmer(body)
                    }
                }
            }
        }
    }
}

private val eye = Color(0xFF2C3E50)

/** Figures are drawn in a 100 x 70 box, facing right. */
private fun DrawScope.drawQuadruped(body: Color) {
    val dark = body.darker(0.25f)
    for (x in listOf(22f, 32f, 62f, 72f)) {
        drawRoundRect(dark, Offset(x, 40f), Size(8f, 26f), CornerRadius(3f))
    }
    drawLine(dark, Offset(14f, 28f), Offset(3f, 40f), strokeWidth = 5f, cap = StrokeCap.Round)
    drawRoundRect(body, Offset(10f, 16f), Size(68f, 36f), CornerRadius(17f))
    drawRoundRect(body.lighter(), Offset(22f, 36f), Size(44f, 13f), CornerRadius(7f))
    val ear = Path().apply { moveTo(74f, 14f); lineTo(79f, 2f); lineTo(84f, 14f); close() }
    drawPath(ear, dark)
    drawRoundRect(body, Offset(66f, 10f), Size(28f, 26f), CornerRadius(11f))
    drawCircle(dark, 2.6f, Offset(91f, 28f))
    drawCircle(eye, 2.3f, Offset(82f, 20f))
}

private fun DrawScope.drawGenericBird(body: Color) {
    val beak = Color(0xFFF5A623)
    drawLine(beak, Offset(46f, 52f), Offset(46f, 68f), strokeWidth = 3f, cap = StrokeCap.Round)
    drawLine(beak, Offset(58f, 52f), Offset(58f, 68f), strokeWidth = 3f, cap = StrokeCap.Round)
    drawOval(body, Offset(22f, 18f), Size(52f, 38f))
    drawOval(body.lighter(), Offset(34f, 36f), Size(32f, 18f))
    drawOval(body.darker(0.25f), Offset(26f, 26f), Size(30f, 18f))
    drawCircle(body, 12f, Offset(76f, 18f))
    val beakPath = Path().apply { moveTo(86f, 14f); lineTo(99f, 19f); lineTo(86f, 24f); close() }
    drawPath(beakPath, beak)
    drawCircle(eye, 2.2f, Offset(79f, 16f))
    val tail = Path().apply { moveTo(24f, 30f); lineTo(4f, 22f); lineTo(8f, 38f); close() }
    drawPath(tail, body.darker(0.25f))
}

private fun DrawScope.drawSwimmer(body: Color) {
    val dark = body.darker(0.25f)
    val tail = Path().apply { moveTo(16f, 36f); lineTo(0f, 18f); lineTo(0f, 54f); close() }
    drawPath(tail, dark)
    val fin = Path().apply { moveTo(40f, 20f); lineTo(54f, 4f); lineTo(58f, 22f); close() }
    drawPath(fin, dark)
    drawOval(body, Offset(10f, 16f), Size(84f, 42f))
    drawOval(body.lighter(), Offset(20f, 38f), Size(66f, 16f))
    drawCircle(eye, 2.4f, Offset(80f, 32f))
    drawArc(dark, startAngle = 20f, sweepAngle = 50f, useCenter = false, topLeft = Offset(64f, 28f), size = Size(26f, 18f), style = Stroke(2f, cap = StrokeCap.Round))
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

/** A single animal in a 100 x 70 box, scaled to fit [modifier]. Used by the gallery test. */
@Composable
fun AnimalSprite(animalName: String, modifier: Modifier = Modifier) {
    val body = animalColorFor(animalName)
    val shape = animalShapeFor(animalName)
    Canvas(modifier) {
        val k = minOf(size.width / 120f, size.height / 80f)
        translate((size.width - 100f * k) / 2f, (size.height - 70f * k) / 2f + 4f * k) {
            scale(k, k, pivot = Offset.Zero) {
                val look = lookFor(animalName)
                if (look != null) drawLook(look) else when (shape) {
                    AnimalShape.QUADRUPED -> drawQuadruped(body)
                    AnimalShape.BIRD -> drawGenericBird(body)
                    AnimalShape.SWIMMER -> drawSwimmer(body)
                }
            }
        }
    }
}
