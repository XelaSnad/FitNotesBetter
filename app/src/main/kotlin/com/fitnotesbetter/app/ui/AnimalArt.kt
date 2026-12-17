package com.fitnotesbetter.app.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate

/*
 * Original vector drawings. Every figure is drawn in a 100 x 70 box facing right, with the ground at y = 67.
 * One routine per body plan, steered by the fields of [Look].
 */

private val eyeColor = Color(0xFF1E1E24)
private val white = Color(0xFFF7F7F2)
private val black = Color(0xFF2B2B30)
private val toothColor = Color(0xFFF7F4EA)

private fun Color.dk(a: Float = 0.25f) = Color(red * (1 - a), green * (1 - a), blue * (1 - a), alpha)
private fun Color.lt(a: Float = 0.25f) = Color(red + (1 - red) * a, green + (1 - green) * a, blue + (1 - blue) * a, alpha)

private fun DrawScope.ell(col: Color, cx: Float, cy: Float, rx: Float, ry: Float) =
    drawOval(col, Offset(cx - rx, cy - ry), Size(rx * 2, ry * 2))

private fun DrawScope.ln(col: Color, x1: Float, y1: Float, x2: Float, y2: Float, w: Float) =
    drawLine(col, Offset(x1, y1), Offset(x2, y2), strokeWidth = w, cap = StrokeCap.Round)

private fun DrawScope.tri(col: Color, x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) {
    val p = Path().apply { moveTo(x1, y1); lineTo(x2, y2); lineTo(x3, y3); close() }
    drawPath(p, col)
}

private fun DrawScope.eye(x: Float, y: Float, r: Float = 1.8f) {
    ell(eyeColor, x, y, r, r)
    ell(Color.White, x + r * 0.3f, y - r * 0.3f, r * 0.35f, r * 0.35f)
}

/** Draws [look] in the 100 x 70 box. */
fun DrawScope.drawLook(look: Look) {
    when (look.plan) {
        Plan.QUAD -> drawQuad(look)
        Plan.APE -> drawApe(look)
        Plan.BIRD -> drawBird(look)
        Plan.PENGUIN -> drawPenguin(look)
        Plan.FISH -> drawFish(look)
        Plan.WHALE -> drawWhale(look)
        Plan.SEAL -> drawSeal(look)
        Plan.TURTLE -> drawTurtle(look)
        Plan.CROC -> drawCroc(look)
        Plan.CHAMELEON -> drawChameleon(look)
        Plan.FROG -> drawFrog(look)
        Plan.KANGAROO -> drawKangaroo(look)
    }
}

// ---------------------------------------------------------------------------------------------- four-legged

private val spotFractions = listOf(
    0.12f to 0.30f, 0.25f to 0.70f, 0.30f to 0.25f, 0.42f to 0.60f, 0.50f to 0.22f,
    0.58f to 0.72f, 0.68f to 0.34f, 0.80f to 0.66f, 0.90f to 0.28f, 0.18f to 0.50f, 0.74f to 0.50f,
)

private fun DrawScope.drawQuad(l: Look) {
    val body = l.body
    val dark = l.legsColor ?: body.dk(0.25f)
    val groundY = 67f
    val legLen = 24f * l.legs
    val bodyH = 30f * l.bulk
    val bodyW = 58f * l.length
    val bx0 = 14f
    val bx1 = bx0 + bodyW
    val bodyBottom = groundY - legLen + 5f
    val bodyTop = bodyBottom - bodyH
    val lw = 7f * l.legW
    val r = minOf(bodyH / 2f, 17f)

    // Tail (behind the body)
    val tx = bx0 + 3f
    val ty = bodyTop + bodyH * 0.25f
    val tailCol = l.tailTip ?: dark
    when (l.tail) {
        Tail.THIN -> { ln(dark, tx, ty, tx - 9f, ty + 14f, 2.6f); ell(tailCol, tx - 9f, ty + 15f, 2.2f, 3.2f) }
        Tail.TUFT -> { ln(dark, tx, ty, tx - 8f, ty + 14f, 2.6f); ell(l.tailTip ?: l.mane ?: dark, tx - 8.5f, ty + 17f, 3.4f, 7f) }
        Tail.BUSHY -> rotate(-35f, Offset(tx - 6f, ty + 8f)) {
            ell(body.dk(0.1f), tx - 6f, ty + 8f, 13f, 7f)
            if (l.ringTail) for (i in -2..2) ln(l.accent, tx - 6f + i * 5f, ty + 2.5f, tx - 6f + i * 5f, ty + 13.5f, 2.4f)
            l.tailTip?.let { ell(it, tx - 17f, ty + 8f, 3.5f, 5.5f) }
        }
        Tail.UPRIGHT -> rotate(14f, Offset(tx, ty - 8f)) {
            ell(body.dk(0.08f), tx - 1f, ty - 8f, 7.5f, 16f)
            l.tailTip?.let { ell(it, tx - 1f, ty - 18f, 5f, 6f) }
        }
        Tail.SHORT -> { ell(l.tailTip ?: dark, tx - 1f, ty + 2f, 4f, 3.5f) }
        Tail.RAT -> drawPath(Path().apply { moveTo(tx, ty + 3f); quadraticTo(tx - 12f, ty + 4f, tx - 15f, ty + 16f) }, l.extra ?: Color(0xFFD8B0A8), style = Stroke(1.8f, cap = StrokeCap.Round))
        Tail.CURL -> drawArc(dark, 30f, 280f, false, Offset(tx - 8f, ty - 2f), Size(8f, 8f), style = Stroke(2.2f, cap = StrokeCap.Round))
        Tail.NONE -> {}
    }

    // Legs: far side a little darker
    val legTop = bodyTop + bodyH * 0.5f
    val xs = listOf(bx0 + 4f, bx0 + 13f, bx1 - 15f, bx1 - 6f)
    xs.forEachIndexed { i, x ->
        val col = if (i == 1 || i == 3) dark.dk(0.12f) else dark
        drawRoundRect(col, Offset(x - lw / 2f, legTop), Size(lw, groundY - legTop), CornerRadius(2.8f))
        if (l.hooves) drawRoundRect(Color(0xFF3A2F2A), Offset(x - lw / 2f, groundY - 4f), Size(lw, 4f), CornerRadius(1.5f))
    }

    // Neck first (so the body and head overlap it)
    val shoulder = Offset(bx1 - 6f, bodyTop + 9f)
    val hs = l.headSize
    val rx = 10f * hs
    val ry = 8.5f * hs
    val head = Offset(bx1 + 7f + l.neck * 14f, bodyTop + 5f - l.neck * 28f + (if (l.trunk) 4f else 0f))
    val hc = l.head ?: body
    if (l.neck > 0.05f) {
        ln(body, shoulder.x, shoulder.y, head.x - 2f, head.y + 3f, 12f - l.neck * 4f)
        if (l.mane != null && l.horn != Horn.OSSICONE) ln(l.mane, shoulder.x - 3f, shoulder.y - 5f, head.x - 5f, head.y - 2f, 3.5f)
        if (l.pat == Pat.PATCHES || l.pat == Pat.SPOTS || l.pat == Pat.ROSETTES || l.pat == Pat.STRIPES) {
            for (t in listOf(0.2f, 0.45f, 0.7f)) {
                val px = shoulder.x + (head.x - shoulder.x) * t
                val py = shoulder.y + (head.y - shoulder.y) * t
                if (l.pat == Pat.STRIPES) ln(l.accent, px - 2.5f, py - 4f, px + 1f, py + 4f, 2f) else ell(l.accent, px, py, 2.8f, 2.4f)
            }
        }
    }

    // Hump behind the body outline
    when (l.hump) {
        1 -> ell(body, bx0 + bodyW * 0.42f, bodyTop - 1f, 11f, 11f)
        2 -> ell(body, bx1 - 17f, bodyTop + 1f, 17f, 14f)
        3 -> ell(body, bx1 - 15f, bodyTop + 2f, 13f, 9f)
    }

    // Body
    val bodyPath = Path().apply { addRoundRect(RoundRect(bx0, bodyTop, bx1, bodyBottom, r, r)) }
    if (l.wool) {
        ell(body, bx0 + 4f, bodyTop + bodyH * 0.5f, 9f, bodyH * 0.5f)
        var x = bx0 + 6f
        while (x < bx1 - 2f) { ell(body, x, bodyTop + 3f, 8f, 7f); ell(body, x, bodyBottom - 3f, 8f, 7f); x += 9f }
        ell(body, bx1 - 4f, bodyTop + bodyH * 0.5f, 9f, bodyH * 0.5f)
        drawPath(bodyPath, body)
        var wx = bx0 + 6f
        while (wx < bx1 - 2f) { ell(body.dk(0.06f), wx + 3f, bodyTop + bodyH * 0.55f, 4f, 4f); wx += 9f }
    } else {
        drawPath(bodyPath, body)
    }
    if (l.belly != null) {
        clipPath(bodyPath) { ell(l.belly, bx0 + bodyW * 0.5f, bodyBottom + 1f, bodyW * 0.55f, bodyH * 0.28f) }
    }
    clipPath(bodyPath) {
        when (l.pat) {
            Pat.STRIPES -> { var x = bx0 - 2f; while (x < bx1 + 4f) { ln(l.accent, x, bodyTop - 1f, x - 4f, bodyBottom + 1f, 3.2f); x += 7f } }
            Pat.SPOTS -> spotFractions.forEach { (fx, fy) -> ell(l.accent, bx0 + bodyW * fx, bodyTop + bodyH * fy, 2.8f, 2.6f) }
            Pat.ROSETTES -> spotFractions.forEach { (fx, fy) ->
                drawCircle(l.accent, 4.2f, Offset(bx0 + bodyW * fx, bodyTop + bodyH * fy), style = Stroke(1.8f))
                ell(l.accent.lt(0.1f), bx0 + bodyW * fx, bodyTop + bodyH * fy, 1.2f, 1.2f)
            }
            Pat.PATCHES -> {
                ell(l.accent, bx0 + bodyW * 0.28f, bodyTop + bodyH * 0.35f, 9f, 7f)
                ell(l.accent, bx0 + bodyW * 0.62f, bodyTop + bodyH * 0.7f, 8f, 6.5f)
                ell(l.accent, bx0 + bodyW * 0.84f, bodyTop + bodyH * 0.25f, 6f, 5f)
            }
            Pat.BANDS -> { var x = bx0 + 3f; while (x < bx1) { ln(l.accent, x, bodyTop, x + 2f, bodyBottom, 1.6f); x += 6f } }
            Pat.SHOULDER -> drawRect(l.accent, Offset(bx1 - 24f, bodyTop - 2f), Size(30f, bodyH + 4f))
            Pat.BACKSTRIPE -> drawRect(l.accent, Offset(bx0 - 2f, bodyTop - 1f), Size(bodyW + 4f, bodyH * 0.28f))
            else -> {}
        }
    }
    if (l.spikes) {
        var x = bx0 + 2f
        while (x < bx1 - 6f) {
            tri(l.accent.takeIf { it != Color(0xFF3B2F2F) } ?: body.lt(0.4f), x, bodyTop + 5f, x + 4f, bodyTop - 7f - (x % 3f), x + 8f, bodyTop + 5f)
            tri(body.dk(0.2f), x + 2f, bodyTop + 8f, x + 6f, bodyTop - 3f, x + 10f, bodyTop + 8f)
            x += 5f
        }
        clipPath(bodyPath) { ell(body.dk(0.15f), bx0 + bodyW * 0.45f, bodyTop + 4f, bodyW * 0.5f, 6f) }
    }

    // Head parts behind the head
    if (l.mane != null && l.neck < 0.2f && l.horn != Horn.OSSICONE && l.plan == Plan.QUAD && l.tail == Tail.TUFT && l.pat == Pat.NONE && l.beard.not() && l.hump == 0) {
        if (l.snout < 0.5f) ell(l.mane, head.x - 2f, head.y + 2f, rx + 5f, ry + 6f) // lion
    }
    drawEars(l, head, rx, ry)
    // Head
    if (l.trunk) {
        // Elephant: ears are drawn first (big), then head, then the trunk
    }
    ell(hc, head.x, head.y, rx, ry)
    if (l.pat == Pat.SHOULDER) ell(hc, head.x, head.y, rx, ry)
    // Snout / muzzle
    val mz = l.muzzle ?: hc
    if (l.flatSnout) {
        val sx = head.x + rx * 0.85f
        ell(mz, sx, head.y + ry * 0.3f, 5f * (if (l.bulk > 1.4f) 1.6f else 1f), 5.5f * (if (l.bulk > 1.4f) 1.5f else 1f))
        ell(Color(0xFF6B4A55), sx + 1.5f, head.y + ry * 0.15f, 1.1f, 1.4f)
        ell(Color(0xFF6B4A55), sx + 1.5f, head.y + ry * 0.55f, 1.1f, 1.4f)
        if (l.tusks) { tri(toothColor, sx - 2f, head.y + ry * 0.9f, sx, head.y + ry * 0.9f + 5f, sx + 2f, head.y + ry * 0.9f) }
    } else if (!l.trunk) {
        val sl = l.snout * 11f
        ell(mz, head.x + rx * 0.55f + sl * 0.45f, head.y + ry * 0.32f, sl * 0.62f + 3f, ry * 0.55f)
        ell(Color(0xFF2A2024), head.x + rx * 0.55f + sl * 1.0f + 2f, head.y + ry * 0.1f, 1.9f, 1.6f)
    }
    if (l.trunk) {
        val sx = head.x + rx * 0.7f
        val sy = head.y + ry * 0.2f
        val trunk = Path().apply {
            moveTo(sx, sy)
            cubicTo(sx + 12f, sy + 4f, sx + 14f, sy + 16f, sx + 8f, groundY - 6f)
        }
        drawPath(trunk, hc, style = Stroke(7.5f, cap = StrokeCap.Round))
        drawPath(trunk, hc.dk(0.18f), style = Stroke(1.2f))
        if (l.tusks) {
            val tusk = Path().apply { moveTo(sx - 1f, sy + 5f); quadraticTo(sx + 8f, sy + 13f, sx + 15f, sy + 6f) }
            drawPath(tusk, toothColor, style = Stroke(3f, cap = StrokeCap.Round))
        }
    } else if (l.tusks && !l.flatSnout) {
        ln(toothColor, head.x + rx * 0.6f, head.y + ry * 0.7f, head.x + rx * 0.7f, head.y + ry * 0.7f + 7f, 2.4f)
    }
    // Pattern touches on the head
    when (l.pat) {
        Pat.MASK -> {
            drawRoundRect(l.accent, Offset(head.x - rx * 0.1f, head.y - ry * 0.55f), Size(rx * 1.35f, ry * 0.7f), CornerRadius(3f))
            ell(Color(0xFFEDEDED), head.x + rx * 0.3f, head.y - ry * 0.2f, 2.2f, 2.2f)
        }
        Pat.HEADSTRIPE -> ln(white, head.x - rx * 0.3f, head.y - ry * 0.7f, head.x + rx * 1.3f, head.y + ry * 0.2f, 3.5f)
        Pat.STRIPES -> if (l.neck < 0.05f) for (k in 0..2) ln(l.accent, head.x - 4f + k * 4f, head.y - ry, head.x - 3f + k * 4f, head.y - ry * 0.2f, 1.8f)
        Pat.ROSETTES, Pat.SPOTS -> { ell(l.accent, head.x - 2f, head.y - 3f, 1.4f, 1.4f); ell(l.accent, head.x + 1f, head.y - 5f, 1.3f, 1.3f) }
        else -> {}
    }
    if (l.eyePatch) {
        rotate(-25f, Offset(head.x + rx * 0.3f, head.y - ry * 0.2f)) { ell(black, head.x + rx * 0.3f, head.y - ry * 0.2f, 3.4f, 4.6f) }
        ell(Color.White, head.x + rx * 0.35f, head.y - ry * 0.25f, 1.0f, 1.0f)
    } else {
        eye(head.x + rx * 0.3f, head.y - ry * 0.2f, if (l.headSize < 0.7f) 1.5f else 1.8f)
    }
    drawHorns(l, head, rx, ry)
    if (l.beard) tri(l.mane?.dk(0.2f) ?: dark, head.x + rx * 0.3f, head.y + ry * 0.7f, head.x + rx * 0.9f, head.y + ry * 0.7f, head.x + rx * 0.55f, head.y + ry * 0.7f + 8f)
}

private fun DrawScope.drawEars(l: Look, head: Offset, rx: Float, ry: Float) {
    val ec = (l.head ?: l.body).dk(0.12f)
    val inner = Color(0xFFE9B5B5)
    val e = l.earSize
    when (l.ear) {
        Ear.POINT -> tri(ec, head.x - rx * 0.55f, head.y - ry * 0.5f, head.x - rx * 0.25f - 1f, head.y - ry - 10f * e, head.x + rx * 0.2f, head.y - ry * 0.7f)
        Ear.LONG -> rotate(-12f, Offset(head.x - 3f, head.y - ry)) {
            drawRoundRect(ec, Offset(head.x - 6f, head.y - ry - 18f * e), Size(5.5f * minOf(e, 1.3f), 19f * e), CornerRadius(3f))
            drawRoundRect(inner, Offset(head.x - 5f, head.y - ry - 15f * e), Size(2.6f, 14f * e), CornerRadius(1.5f))
        }
        Ear.ROUND -> { ell(ec, head.x - rx * 0.35f, head.y - ry * 0.85f, 4.6f * e, 4.6f * e); ell(inner.dk(0.2f), head.x - rx * 0.35f, head.y - ry * 0.85f, 2.2f * e, 2.2f * e) }
        Ear.BIG -> {
            ell(ec, head.x - rx * 0.55f, head.y + ry * 0.1f, 11f, 13f)
            ell(Color(0xFFD9A8A8).copy(alpha = 0.55f), head.x - rx * 0.55f, head.y + ry * 0.1f, 7f, 9f)
        }
        Ear.FLOP -> rotate(18f, Offset(head.x - 3f, head.y - ry * 0.5f)) { ell(ec.dk(0.1f), head.x - 3f, head.y + ry * 0.1f, 4.2f * e, 8f * e) }
        Ear.NONE -> {}
    }
}

private fun DrawScope.drawHorns(l: Look, head: Offset, rx: Float, ry: Float) {
    val hc = l.hornColor
    val bx = head.x - rx * 0.2f
    val by = head.y - ry * 0.85f
    when (l.horn) {
        Horn.NONE -> {}
        Horn.STRAIGHT -> { ln(hc, bx, by, bx - 6f, by - 14f, 2.6f); ln(hc, bx + 4f, by, bx + 1f, by - 14f, 2.6f) }
        Horn.CURVED -> {
            val p = Path().apply { moveTo(bx, by + 1f); quadraticTo(bx - 7f, by - 3f, bx - 3f, by - 12f) }
            drawPath(p, hc, style = Stroke(3f, cap = StrokeCap.Round))
            val p2 = Path().apply { moveTo(bx + 4f, by + 1f); quadraticTo(bx + 2f, by - 4f, bx + 7f, by - 11f) }
            drawPath(p2, hc, style = Stroke(3f, cap = StrokeCap.Round))
        }
        Horn.BULL -> {
            val p = Path().apply { moveTo(bx + 1f, by + 2f); quadraticTo(bx - 8f, by + 1f, bx - 8f, by - 9f) }
            drawPath(p, hc, style = Stroke(3.4f, cap = StrokeCap.Round))
            val p2 = Path().apply { moveTo(bx + 5f, by + 2f); quadraticTo(bx + 14f, by - 1f, bx + 12f, by - 10f) }
            drawPath(p2, hc, style = Stroke(3.4f, cap = StrokeCap.Round))
        }
        Horn.ANTLER -> {
            val col = Color(0xFFD8C9A8)
            ln(col, bx, by, bx - 4f, by - 14f, 2.2f); ln(col, bx - 2f, by - 8f, bx + 4f, by - 13f, 1.8f); ln(col, bx - 4f, by - 14f, bx - 9f, by - 18f, 1.8f); ln(col, bx - 4f, by - 14f, bx - 1f, by - 20f, 1.8f)
            ln(col, bx + 5f, by, bx + 3f, by - 12f, 2.2f); ln(col, bx + 4f, by - 7f, bx + 10f, by - 11f, 1.8f); ln(col, bx + 3f, by - 12f, bx + 5f, by - 18f, 1.8f)
        }
        Horn.MOOSE -> {
            val col = Color(0xFFCDBA94)
            // flat palms with points
            val left = Path().apply { moveTo(bx, by); lineTo(bx - 12f, by - 6f); lineTo(bx - 20f, by - 12f); lineTo(bx - 17f, by - 17f); lineTo(bx - 10f, by - 14f); lineTo(bx - 8f, by - 19f); lineTo(bx - 3f, by - 12f); close() }
            val right = Path().apply { moveTo(bx + 5f, by); lineTo(bx + 14f, by - 5f); lineTo(bx + 22f, by - 8f); lineTo(bx + 22f, by - 14f); lineTo(bx + 15f, by - 13f); lineTo(bx + 14f, by - 19f); lineTo(bx + 6f, by - 11f); close() }
            drawPath(left, col); drawPath(right, col.dk(0.12f))
        }
        Horn.RHINO -> {
            val sx = head.x + rx * 0.9f
            tri(hc, sx - 4f, head.y - ry * 0.1f, sx + 7f, head.y - ry - 8f, sx + 4f, head.y + ry * 0.1f)
            tri(hc.dk(0.1f), sx - 12f, head.y - ry * 0.5f, sx - 8f, head.y - ry - 3f, sx - 3f, head.y - ry * 0.3f)
        }
        Horn.OSSICONE -> {
            ln(l.body.dk(0.2f), bx, by + 1f, bx - 1f, by - 9f, 2.2f); ell(l.accent, bx - 1f, by - 10f, 2.2f, 2.2f)
            ln(l.body.dk(0.2f), bx + 5f, by + 1f, bx + 5f, by - 9f, 2.2f); ell(l.accent, bx + 5f, by - 10f, 2.2f, 2.2f)
        }
    }
}

// ---------------------------------------------------------------------------------------------- apes and monkeys

private fun DrawScope.drawApe(l: Look) {
    val s = l.bulk
    val body = l.body
    val face = l.muzzle ?: body.lt(0.35f)
    val cx = 44f
    val groundY = 67f
    // tail for monkeys
    if (l.tail != Tail.NONE) {
        val p = Path().apply { moveTo(cx - 20f * s, groundY - 14f); cubicTo(cx - 36f * s, groundY - 10f, cx - 34f * s, groundY - 42f, cx - 20f * s, groundY - 44f) }
        drawPath(p, body.dk(0.15f), style = Stroke(if (l.tail == Tail.SHORT) 3.2f else 2.6f, cap = StrokeCap.Round))
    }
    // legs (short, bent)
    ell(body.dk(0.2f), cx - 10f * s, groundY - 6f, 11f * s, 7f)
    ell(body.dk(0.2f), cx + 14f * s, groundY - 6f, 11f * s, 7f)
    // body
    val bw = 24f * s
    val bh = 19f * s
    ell(body, cx, groundY - 8f - bh * 0.8f, bw, bh)
    l.extra?.let { clipPath(Path().apply { addOval(Rect(cx - bw, groundY - 8f - bh * 1.8f, cx + bw, groundY - 8f)) }) { ell(it, cx - 3f * s, groundY - 8f - bh * 1.35f, bw * 0.7f, bh * 0.45f) } }
    ell(body.lt(0.12f), cx + 3f, groundY - 6f - bh * 0.55f, bw * 0.55f, bh * 0.5f)
    // arms hang down in front, knuckles on the ground for the big apes
    val sh = Offset(cx + 12f * s, groundY - 8f - bh * 1.45f)
    val armEnd = Offset(cx + 22f * s, groundY - 4f)
    ln(body.dk(0.12f), sh.x, sh.y, armEnd.x, armEnd.y, 11f * s * 0.85f)
    ell(body.dk(0.25f), armEnd.x + 1f, armEnd.y, 6.5f * s, 5f)
    val sh2 = Offset(cx - 14f * s, groundY - 8f - bh * 1.4f)
    ln(body.dk(0.28f), sh2.x, sh2.y, cx - 24f * s, groundY - 6f, 10f * s * 0.85f)
    // head
    val hx = cx + 14f * s
    val hy = groundY - 8f - bh * 1.65f - 2f
    val hr = 11f * (0.7f + s * 0.3f)
    if (l.ear == Ear.BIG) { ell(body, hx - hr * 0.95f, hy + 1f, 5.5f, 6.5f); ell(face.dk(0.1f), hx - hr * 0.95f, hy + 1f, 3.2f, 4.2f) }
    if (l.ear == Ear.ROUND) { ell(body, hx - hr * 0.9f, hy + 1f, 3.6f, 4.2f); ell(face.dk(0.1f), hx - hr * 0.9f, hy + 1f, 2f, 2.6f) }
    if (l.extra != null && l.bulk > 1.1f) ell(body.dk(0.1f), hx - 1f, hy - hr * 0.7f, hr * 0.7f, hr * 0.65f) // crest
    ell(body, hx, hy, hr, hr)
    if (l.ear == Ear.NONE) { // orangutan: cheek pads and beard
        ell(face.dk(0.05f), hx + 2f, hy + 2f, hr * 0.85f, hr * 0.8f)
        ell(l.extra ?: body, hx + 1f, hy + hr * 0.75f, hr * 0.9f, hr * 0.5f)
    }
    ell(face, hx + hr * 0.3f, hy + hr * 0.25f, hr * 0.7f, hr * 0.62f)
    // brow ridge and eyes
    ln(body.dk(0.35f), hx - 1f, hy - hr * 0.2f, hx + hr * 0.85f, hy - hr * 0.2f, 2.8f)
    eye(hx + hr * 0.25f, hy - hr * 0.02f, 1.5f)
    eye(hx + hr * 0.7f, hy - hr * 0.02f, 1.5f)
    ell(body.dk(0.5f), hx + hr * 0.7f, hy + hr * 0.45f, 1.6f, 1.1f)
    ln(body.dk(0.5f), hx + hr * 0.2f, hy + hr * 0.78f, hx + hr * 0.9f, hy + hr * 0.78f, 1.3f)
}

// ---------------------------------------------------------------------------------------------- birds

private fun DrawScope.drawBird(l: Look) {
    val body = l.body
    val bulk = l.bulk
    val legsLen = 18f * l.legs
    val ry = 14f * bulk
    val rx = 22f * bulk
    val cy = 67f - legsLen - ry + 3f
    val cx = 44f
    val legCol = if (l.beakColor == Color(0xFF2B2B30)) Color(0xFF444444) else l.extra?.takeIf { l.legs > 1f } ?: Color(0xFFE08A3A)
    val lc = if (l.legs > 1f) Color(0xFFB88C72) else Color(0xFFE08A3A)
    // legs
    for (dx in listOf(-3f, 6f)) {
        ln(lc, cx + dx, cy + ry - 3f, cx + dx, 66f, 2.4f)
        ln(lc, cx + dx, 66f, cx + dx + 5f, 66.5f, 2f)
    }
    // tail
    when (l.tail) {
        Tail.TUFT -> {
            val cols = listOf(l.accent, l.extra ?: l.accent, body.dk(0.2f))
            for (i in 0..2) {
                val p = Path().apply { moveTo(cx - rx * 0.7f, cy - 2f); quadraticTo(cx - rx - 14f + i * 3f, cy - 22f + i * 8f, cx - rx - 4f + i * 5f, cy - 28f + i * 10f) }
                drawPath(p, cols[i], style = Stroke(5f - i, cap = StrokeCap.Round))
            }
        }
        Tail.THIN -> tri(body.dk(0.22f), cx - rx * 0.6f, cy - 4f, cx - rx - 12f, cy + 4f, cx - rx * 0.6f, cy + 6f)
        else -> {}
    }
    // body
    ell(body, cx, cy, rx, ry)
    l.belly?.let { clipPath(Path().apply { addOval(Rect(cx - rx, cy - ry, cx + rx, cy + ry)) }) { ell(it, cx + 3f, cy + ry * 0.7f, rx * 0.9f, ry * 0.7f) } }
    // wing
    if (l.bulk > 0.45f) rotate(-8f, Offset(cx - 2f, cy)) { ell(l.accent.takeIf { it != Color(0xFF3B2F2F) } ?: body.dk(0.22f), cx - 3f, cy - 1f, rx * 0.62f, ry * 0.5f) }
    // neck and head
    val neckLen = 8f + l.neck * 26f
    val head = Offset(cx + rx * 0.72f + l.neck * 4f, cy - ry * 0.55f - neckLen)
    val hc = l.head ?: body
    val neckStart = Offset(cx + rx * 0.55f, cy - ry * 0.4f)
    val np = Path().apply {
        moveTo(neckStart.x, neckStart.y)
        if (l.neck > 0.5f) cubicTo(neckStart.x + 10f, neckStart.y - neckLen * 0.2f, head.x - 12f, head.y + neckLen * 0.5f, head.x, head.y + 3f)
        else quadraticTo(neckStart.x + 2f, (neckStart.y + head.y) / 2f, head.x, head.y + 3f)
    }
    drawPath(np, body, style = Stroke(if (l.neck > 0.5f) 5.2f else 9f * (0.7f + bulk * 0.3f), cap = StrokeCap.Round))
    if (l.head != null) {
        // coloured head (eagle, ostrich, vulture): colour the upper neck as well
        drawPath(np, hc, style = Stroke(if (l.neck > 0.5f) 4.2f else 6f, cap = StrokeCap.Round))
    }
    val hr = if (l.bulk < 0.6f) 5f else 6.6f
    if (l.crest != null) {
        for (k in 0..3) tri(l.crest, head.x - 2f - k * 2.2f, head.y - 3f, head.x - 5f - k * 3.2f, head.y - 12f - k, head.x + 2f - k * 1.5f, head.y - 5f)
    }
    ell(hc, head.x, head.y, hr, hr)
    if (l.comb) {
        for (k in 0..2) ell(Color(0xFFD62F2F), head.x - 2f + k * 2.6f, head.y - hr - 0.5f + (if (k == 1) -1.5f else 0f), 2.2f, 2.6f)
        ell(Color(0xFFD62F2F), head.x + hr * 0.7f, head.y + hr * 0.9f, 1.8f, 3f)
    }
    val bk = l.beakColor
    val bx = head.x + hr - 1f
    when (l.beak) {
        Beak.NORMAL -> tri(bk, bx - 1f, head.y - 2.5f, bx + 8f + l.snout * 3f, head.y + 1f, bx - 1f, head.y + 3.5f)
        Beak.HOOK -> {
            tri(bk, bx - 1f, head.y - 3.5f, bx + 8f, head.y + 1.5f, bx - 1f, head.y + 4f)
            tri(bk.dk(0.1f), bx + 5f, head.y, bx + 9f, head.y + 6f, bx + 6f, head.y + 3f)
        }
        Beak.FLAT -> { drawRoundRect(bk, Offset(bx - 2f, head.y - 1.5f), Size(11f, 4.2f), CornerRadius(2f)); ell(bk.dk(0.15f), bx + 8f, head.y + 0.6f, 1.2f, 1.6f) }
        Beak.POUCH -> {
            tri(bk, bx - 1f, head.y - 2f, bx + 22f, head.y + 1f, bx - 1f, head.y + 3f)
            val pouch = Path().apply { moveTo(bx - 1f, head.y + 2.5f); quadraticTo(bx + 10f, head.y + 16f, bx + 21f, head.y + 2f); close() }
            drawPath(pouch, bk.lt(0.15f))
        }
        Beak.HUGE -> {
            val p = Path().apply { moveTo(bx - 2f, head.y - 6f); quadraticTo(bx + 16f, head.y - 7f, bx + 24f, head.y + 3f); quadraticTo(bx + 10f, head.y + 8f, bx - 2f, head.y + 5f); close() }
            drawPath(p, bk)
            val tip = Path().apply { moveTo(bx + 15f, head.y - 4f); quadraticTo(bx + 21f, head.y - 2f, bx + 24f, head.y + 3f); quadraticTo(bx + 19f, head.y + 5f, bx + 14f, head.y + 5f); close() }
            drawPath(tip, black)
            ell(Color(0xFFEA5A3C), bx + 2f, head.y - 2f, 2.5f, 3f)
            l.extra?.let { ell(it, head.x + 1f, head.y + hr + 2f, 5f, 3f) }
        }
        Beak.LONG_THIN -> ln(bk, bx - 1f, head.y + 1f, bx + 10f + l.snout * 14f, head.y + 3f, if (l.bulk < 0.6f) 1.4f else 2.2f)
    }
    eye(head.x + 1.5f, head.y - 1.5f, 1.5f)
    l.extra?.takeIf { l.beak == Beak.HOOK && l.crest == null && l.head != null }?.let { ell(it, head.x - 1f, head.y + hr * 0.3f, hr * 0.8f, hr * 0.6f) }
}

private fun DrawScope.drawPenguin(l: Look) {
    val cx = 48f
    // feet
    ell(l.beakColor, cx - 7f, 66f, 6f, 2.4f); ell(l.beakColor, cx + 8f, 66f, 6f, 2.4f)
    // body
    ell(l.body, cx, 38f, 19f, 28f)
    ell(l.belly ?: white, cx + 3f, 43f, 13f, 22f)
    // flippers
    rotate(18f, Offset(cx - 18f, 28f)) { ell(l.body.lt(0.05f), cx - 20f, 38f, 4.5f, 16f) }
    rotate(-14f, Offset(cx + 18f, 28f)) { ell(l.body.lt(0.05f), cx + 20f, 38f, 4.5f, 15f) }
    // head
    ell(l.body, cx + 3f, 13f, 11f, 11f)
    ell(Color(0xFFF2D35C), cx + 8f, 18f, 4.5f, 3.2f) // cheek patch
    tri(l.beakColor, cx + 11f, 11f, cx + 22f, 15f, cx + 11f, 18f)
    eye(cx + 8f, 10f, 1.8f)
}

// ---------------------------------------------------------------------------------------------- fish

private fun DrawScope.drawFish(l: Look) {
    val body = l.body
    val ry = 16f * l.bulk
    val cy = 36f
    val sharp = l.snout > 0.8f
    // tail
    val big = l.legs
    val tail = Path().apply {
        moveTo(20f, cy)
        lineTo(4f, cy - 17f * big.coerceAtMost(1.3f)); lineTo(9f, cy); lineTo(4f, cy + 17f * big.coerceAtMost(1.3f)); close()
    }
    drawPath(tail, body.dk(0.2f))
    // fins
    if (l.hump > 0) {
        val h = if (l.hump == 2) 17f else 11f
        tri(body.dk(0.25f), 40f, cy - ry + 2f, 52f, cy - ry - h, 62f, cy - ry + 3f)
    }
    tri(body.dk(0.2f), 46f, cy + ry - 2f, 40f, cy + ry + 9f, 56f, cy + ry - 1f)
    // body
    ell(body, 52f, cy, 36f, ry)
    if (sharp) tri(body, 70f, cy - ry * 0.85f, 98f, cy + 3f, 70f, cy + ry * 0.9f)
    l.belly?.let { b -> clipPath(Path().apply { addOval(Rect(16f, cy - ry, 88f, cy + ry)) }) { ell(b, 52f, cy + ry * 0.95f, 40f, ry * 0.55f) } }
    if (l.pat == Pat.SPOTS) listOf(30f to -6f, 38f to -2f, 46f to -8f, 54f to -4f, 62f to -7f, 34f to 4f, 50f to 3f).forEach { (x, y) -> ell(l.accent, x, cy + y, 1.5f, 1.5f) }
    if (sharp) { for (k in 0..2) ln(l.accent, 64f + k * 3f, cy - 4f, 62f + k * 3f, cy + 4f, 1.2f) }
    if (l.accent == Color(0xFFF2C21C)) { ell(l.accent, 24f, cy - 5f, 2f, 1.6f); ell(l.accent, 26f, cy + 4f, 2f, 1.6f) } // tuna finlets
    if (sharp) {
        ln(Color(0xFF2A2A30), 80f, cy + 5f, 94f, cy + 3.5f, 1.2f)
        for (k in 0..3) tri(toothColor, 82f + k * 3.2f, cy + 4.6f, 84f + k * 3.2f, cy + 4.6f, 83f + k * 3.2f, cy + 8f)
    }
    eye(if (sharp) 78f else 74f, cy - 3f, 2f)
}

// ---------------------------------------------------------------------------------------------- whales and dolphins

private fun DrawScope.drawWhale(l: Look) {
    val body = l.body
    val s = l.bulk
    val cy = 40f
    val rx = 38f * (if (l.snout > 0.6f) 0.92f else 1f)
    val ry = 18f * s
    // tail stock and flukes
    val stock = Path().apply { moveTo(16f, cy - 8f); quadraticTo(5f, cy - 10f, 4f, cy - 22f); lineTo(10f, cy - 20f); quadraticTo(14f, cy + 2f, 22f, cy + 8f); close() }
    drawPath(stock, body.dk(0.1f))
    rotate(-8f, Offset(4f, cy - 22f)) {
        ell(body.dk(0.15f), -2f, cy - 24f, 7f, 3.6f)
        ell(body.dk(0.15f), 10f, cy - 24f, 7f, 3.6f)
    }
    // body
    ell(body, 52f, cy, rx, ry)
    // beak for dolphins
    if (l.snout > 0.6f) { ell(body.lt(0.05f), 90f, cy + 2f, 9f, 3.4f); ell(l.belly ?: body, 90f, cy + 4f, 8f, 1.6f) }
    // belly
    l.belly?.let { b -> clipPath(Path().apply { addOval(Rect(52f - rx, cy - ry, 52f + rx, cy + ry)) }) { ell(b, 52f, cy + ry * 1.0f, rx + 2f, ry * 0.55f) } }
    if (l.spikes) for (k in 0..5) ln(l.body.lt(0.18f), 60f + k * 4f, cy + 9f, 57f + k * 4f, cy + 15f, 0.7f) // throat grooves
    when (l.pat) {
        Pat.SPOTS -> listOf(34f to -8f, 42f to -3f, 50f to -10f, 58f to -4f, 66f to -9f, 74f to -2f, 46f to 5f, 62f to 6f).forEach { (x, y) -> ell(l.accent, x, cy + y, 2.4f, 2.2f) }
        Pat.PATCHES -> {
            ell(white, 74f, cy - 7f, 5.4f, 2.6f) // eye patch
            clipPath(Path().apply { addOval(Rect(52f - rx, cy - ry, 52f + rx, cy + ry)) }) { ell(Color(0xFF8E959C), 34f, cy - 14f, 8f, 4f) } // saddle
        }
        else -> {}
    }
    // dorsal fin
    if (l.hump > 0) {
        val h = when (l.hump) { 3 -> 22f; 2 -> 16f; else -> 9f }
        tri(body.dk(0.15f), 34f, cy - ry + 2f, 38f - (if (l.hump == 3) 0f else 6f), cy - ry - h, 50f, cy - ry + 2f)
    }
    // flipper
    val fl = 14f * l.legs
    rotate(30f, Offset(64f, cy + 8f)) { ell(body.dk(if (l.accent == white && l.legs > 1.3f) 0f else 0.2f).let { if (l.legs > 1.3f) white else it }, 62f - fl * 0.2f, cy + 8f + fl * 0.5f, 3.6f, fl * 0.55f + 3f) }
    // tusk (narwhal)
    if (l.tusks) {
        ln(Color(0xFFEFE6D0), 88f, cy - 1f, 106f, cy - 9f, 2.4f)
    }
    // mouth and eye
    ln(body.dk(0.5f), 84f, cy + 6f, if (l.snout > 0.6f) 97f else 76f, cy + 6.5f, 1.1f)
    eye(72f, cy - 2.5f, 1.6f)
}

// ---------------------------------------------------------------------------------------------- seals, sea lions, walrus, otter

private fun DrawScope.drawSeal(l: Look) {
    val body = l.body
    val s = l.bulk
    val cy = 47f
    // rear flippers
    rotate(12f, Offset(14f, cy + 6f)) { ell(body.dk(0.2f), 6f, cy + 8f, 9f, 3.4f) }
    rotate(-18f, Offset(14f, cy + 6f)) { ell(body.dk(0.2f), 6f, cy + 14f, 9f, 3.4f) }
    if (l.tail == Tail.THIN) ell(body.dk(0.15f), 8f, cy + 4f, 10f, 3.2f) // otter tail
    // body
    ell(body, 42f, cy, 34f, 16f * s)
    l.belly?.let { b -> clipPath(Path().apply { addOval(Rect(8f, cy - 16f * s, 76f, cy + 16f * s)) }) { ell(b, 44f, cy + 14f * s, 36f, 8f) } }
    if (l.pat == Pat.SPOTS) listOf(24f to -6f, 34f to -2f, 44f to -8f, 54f to -3f, 30f to 5f, 48f to 4f, 62f to -6f).forEach { (x, y) -> ell(l.accent, x, cy + y, 2f, 1.8f) }
    // front flipper
    rotate(25f, Offset(62f, cy + 8f)) { ell(body.dk(0.22f), 62f, cy + 14f, 4f, 9f) }
    // neck and head, raised
    val head = Offset(72f, 31f - l.neck * 6f)
    ln(body, 62f, cy - 6f, head.x - 2f, head.y + 4f, 15f * minOf(s, 1.1f))
    val hc = l.head ?: body
    ell(hc, head.x, head.y, 11f * minOf(s, 1.15f), 9.5f * minOf(s, 1.1f))
    val mz = l.muzzle ?: hc.lt(0.1f)
    ell(mz, head.x + 7f, head.y + 3f, 7f, 5.2f * (if (l.tusks) 1.4f else 1f))
    ell(black, head.x + 12f, head.y + 0.5f, 2.4f, 1.8f)
    if (l.tusks) {
        tri(toothColor, head.x + 3f, head.y + 6f, head.x + 5.5f, head.y + 6f, head.x + 4f, head.y + 19f)
        tri(toothColor, head.x + 8.5f, head.y + 6f, head.x + 11f, head.y + 6f, head.x + 9.5f, head.y + 18f)
        for (k in 0..4) ell(Color(0xFF4A3426), head.x + 4f + k * 2.2f, head.y + 5.6f, 0.9f, 0.9f)
    }
    if (l.ear == Ear.POINT) tri(hc.dk(0.2f), head.x - 4f, head.y - 6f, head.x - 5f, head.y - 12f, head.x, head.y - 8f)
    if (l.ear == Ear.ROUND) ell(hc.dk(0.15f), head.x - 4f, head.y - 7f, 2.6f, 2.6f)
    // whiskers
    for (k in -1..1) ln(Color(0xFFEDEDE5), head.x + 9f, head.y + 3f, head.x + 18f, head.y + 1f + k * 3.5f, 0.8f)
    eye(head.x + 5f, head.y - 2.5f, 1.8f)
}

// ---------------------------------------------------------------------------------------------- reptiles and amphibians

private fun DrawScope.drawTurtle(l: Look) {
    val body = l.body
    val hc = l.head ?: body
    // flippers
    rotate(-20f, Offset(66f, 56f)) { ell(hc, 70f, 59f, 11f, 3.8f) }
    rotate(18f, Offset(26f, 56f)) { ell(hc, 22f, 60f, 9f, 3.6f) }
    tri(hc, 12f, 52f, 4f, 58f, 16f, 57f)
    // neck and head
    ln(hc, 74f, 46f, 86f, 40f, 9f)
    ell(hc, 90f, 38f, 7.5f, 6.4f)
    ln(hc.dk(0.45f), 92f, 41f, 97f, 41f, 1.1f)
    eye(92f, 36f, 1.5f)
    // shell
    val shell = Path().apply { moveTo(14f, 56f); cubicTo(16f, 22f, 82f, 22f, 82f, 56f); close() }
    drawPath(shell, body)
    drawRoundRect(l.belly ?: body.lt(0.35f), Offset(12f, 53f), Size(72f, 6f), CornerRadius(3f))
    clipPath(shell) {
        val col = l.accent
        listOf(34f to 38f, 50f to 36f, 66f to 40f, 42f to 50f, 58f to 50f).forEach { (x, y) ->
            val hex = Path().apply { moveTo(x - 7f, y); lineTo(x - 3.5f, y - 6f); lineTo(x + 3.5f, y - 6f); lineTo(x + 7f, y); lineTo(x + 3.5f, y + 6f); lineTo(x - 3.5f, y + 6f); close() }
            drawPath(hex, col, style = Stroke(1.6f))
        }
    }
}

private fun DrawScope.drawCroc(l: Look) {
    val body = l.body
    val dark = l.accent
    // tail tapering to the left
    val tail = Path().apply { moveTo(26f, 40f); quadraticTo(10f, 44f, 0f, 58f); quadraticTo(14f, 56f, 28f, 56f); close() }
    drawPath(tail, body)
    // legs
    for (x in listOf(24f, 34f, 56f, 66f)) { ln(body.dk(0.2f), x, 52f, x + (if (x > 50f) 3f else -3f), 65f, 5.5f); ell(body.dk(0.3f), x + (if (x > 50f) 5f else -1f), 66f, 4f, 1.8f) }
    // body
    drawRoundRect(body, Offset(18f, 38f), Size(60f, 19f), CornerRadius(9f))
    l.belly?.let { b -> clipPath(Path().apply { addRoundRect(RoundRect(18f, 38f, 78f, 57f, 9f, 9f)) }) { drawRect(b, Offset(18f, 52f), Size(60f, 6f)) } }
    // back ridges
    var x = 24f
    while (x < 76f) { tri(dark, x, 40f, x + 2.5f, 35f, x + 5f, 40f); x += 6f }
    var tx = 6f
    while (tx < 26f) { tri(dark, tx + 8f, 45f - tx * 0.1f, tx + 10f, 41f - tx * 0.1f, tx + 12f, 45f - tx * 0.1f); tx += 6f }
    // head and long snout
    drawRoundRect(body, Offset(72f, 38f), Size(26f, 12f), CornerRadius(5f))
    drawRoundRect(l.belly ?: body.lt(0.3f), Offset(74f, 47f), Size(23f, 5f), CornerRadius(2.5f))
    ln(Color(0xFF263320), 76f, 48f, 97f, 48f, 1.2f)
    for (k in 0..6) tri(toothColor, 78f + k * 2.8f, 48f, 80f + k * 2.8f, 48f, 79f + k * 2.8f, 51.5f)
    ell(body.dk(0.1f), 82f, 37f, 4.4f, 4f)
    eye(82f, 36.5f, 1.8f)
    ell(dark, 97f, 40f, 1.2f, 1f)
}

private fun DrawScope.drawChameleon(l: Look) {
    val body = l.body
    // branch
    ln(Color(0xFF8B5E3C), 4f, 58f, 96f, 56f, 5f)
    ell(Color(0xFF58A84A), 20f, 52f, 6f, 2.6f); ell(Color(0xFF58A84A), 78f, 63f, 6f, 2.6f)
    // curled tail
    drawArc(body.dk(0.15f), 90f, 270f, false, Offset(2f, 32f), Size(20f, 22f), style = Stroke(5f, cap = StrokeCap.Round))
    drawArc(body.dk(0.15f), 90f, 270f, false, Offset(7f, 37f), Size(10f, 12f), style = Stroke(4f, cap = StrokeCap.Round))
    // legs gripping
    for (x in listOf(34f, 62f)) { ln(body.dk(0.25f), x, 40f, x + 2f, 56f, 4.4f); ln(body.dk(0.35f), x - 2f, 56f, x + 6f, 56f, 3.4f) }
    // body
    val bp = Path().apply { addOval(Rect(18f, 22f, 76f, 50f)) }
    drawPath(bp, body)
    clipPath(bp) {
        l.belly?.let { ell(it, 47f, 50f, 30f, 8f) }
        var x = 22f; while (x < 76f) { ln(l.accent, x, 20f, x - 6f, 52f, 3f); x += 9f }
    }
    // spine crest
    var cx = 24f; while (cx < 70f) { tri(body.dk(0.35f), cx, 24f, cx + 2.4f, 18f, cx + 4.8f, 23f); cx += 5f }
    // head with casque
    ell(body, 76f, 31f, 10f, 8.5f)
    tri(body.dk(0.1f), 70f, 26f, 76f, 14f, 84f, 27f)
    ell(body.dk(0.05f), 90f, 36f, 6f, 3.8f)
    // turret eye
    ell(body.dk(0.2f), 79f, 28f, 5f, 5f)
    drawCircle(Color(0xFFE8B84A), 3.6f, Offset(79f, 28f))
    ell(eyeColor, 80f, 28f, 1.8f, 1.8f)
    ln(body.dk(0.5f), 84f, 38f, 95f, 38f, 1f)
}

private fun DrawScope.drawFrog(l: Look) {
    val body = l.body
    val dark = l.accent
    // hind leg, folded
    rotate(-25f, Offset(30f, 56f)) { ell(body.dk(0.18f), 30f, 56f, 15f, 7f) }
    ln(body.dk(0.28f), 18f, 62f, 34f, 66f, 4f); ln(body.dk(0.28f), 14f, 66f, 40f, 66.5f, 3f)
    // body
    ell(body, 46f, 46f, 30f, 19f)
    l.belly?.let { clipPath(Path().apply { addOval(Rect(16f, 27f, 76f, 65f)) }) { ell(it, 52f, 62f, 28f, 9f) } }
    listOf(30f to 38f, 42f to 33f, 54f to 38f, 38f to 46f).forEach { (x, y) -> ell(dark, x, y, 3.4f, 2.6f) }
    // front leg
    ln(body.dk(0.2f), 64f, 52f, 66f, 66f, 6f); ln(body.dk(0.3f), 62f, 66.5f, 76f, 66.5f, 3.4f)
    // head
    ell(body, 72f, 40f, 15f, 12f)
    ln(body.dk(0.55f), 62f, 46f, 87f, 45f, 1.4f)
    for (ex in listOf(66f, 76f)) { ell(body.dk(0.1f), ex, 28f, 6.6f, 6.6f); ell(Color(0xFFE8D26A), ex, 28f, 4.6f, 4.6f); ell(eyeColor, ex + 0.5f, 28f, 1.6f, 3.2f) }
    ell(body.dk(0.5f), 85f, 38f, 0.9f, 0.9f)
}

// ---------------------------------------------------------------------------------------------- kangaroo

private fun DrawScope.drawKangaroo(l: Look) {
    val body = l.body
    val dark = body.dk(0.22f)
    // thick tail on the ground
    val tail = Path().apply { moveTo(34f, 46f); quadraticTo(14f, 62f, 0f, 66f); lineTo(0f, 62f); quadraticTo(18f, 56f, 28f, 36f); close() }
    drawPath(tail, dark)
    // big hind leg and long foot
    rotate(-10f, Offset(40f, 52f)) { ell(body.dk(0.12f), 40f, 52f, 11f, 12f) }
    ln(dark, 42f, 60f, 62f, 66f, 6f)
    ell(dark, 63f, 66f, 6f, 2.2f)
    // body, leaning forward
    rotate(18f, Offset(44f, 36f)) {
        ell(body, 44f, 36f, 16f, 22f)
        l.belly?.let { b -> clipPath(Path().apply { addOval(Rect(28f, 14f, 60f, 58f)) }) { ell(b, 54f, 40f, 9f, 20f) } }
    }
    // little arms
    ln(dark, 62f, 32f, 70f, 40f, 3.4f); ell(dark, 71f, 41f, 2f, 2f)
    // neck and head
    ln(body, 56f, 20f, 62f, 14f, 10f)
    ell(body, 66f, 12f, 8f, 7f)
    ell(l.belly ?: body.lt(0.2f), 74f, 15f, 6.5f, 3.8f)
    ell(black, 79f, 13.5f, 1.8f, 1.5f)
    for (dx in listOf(-5f, 0f)) { rotate(-10f + dx, Offset(64f + dx, 6f)) { drawRoundRect(body.dk(0.1f), Offset(62f + dx, -8f), Size(4.6f, 17f), CornerRadius(2.3f)); drawRoundRect(Color(0xFFE9B5B5), Offset(63.2f + dx, -4f), Size(2f, 11f), CornerRadius(1f)) } }
    eye(68f, 10.5f, 1.6f)
}
