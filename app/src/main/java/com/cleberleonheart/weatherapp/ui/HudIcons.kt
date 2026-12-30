package com.cleberleonheart.weatherapp.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HumidityGlyph(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier) {
        val u = minOf(size.width, size.height)
        drawDroplet(tint, size.width / 2f, size.height / 2f, u * 0.34f, u * 0.085f)
    }
}

@Composable
fun WindGlyph(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier) {
        val u = minOf(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val w = u * 0.085f
        drawLine(tint, Offset(cx - u * 0.38f, cy - u * 0.24f), Offset(cx + u * 0.22f, cy - u * 0.24f), w, StrokeCap.Round)
        drawLine(tint, Offset(cx - u * 0.38f, cy), Offset(cx + u * 0.38f, cy), w, StrokeCap.Round)
        drawLine(tint, Offset(cx - u * 0.38f, cy + u * 0.24f), Offset(cx + u * 0.08f, cy + u * 0.24f), w, StrokeCap.Round)
    }
}

@Composable
fun RainGlyph(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier) {
        val u = minOf(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        for (i in 0 until 3) {
            val x = cx - u * 0.26f + i * u * 0.26f
            drawLine(
                tint,
                Offset(x + u * 0.08f, cy - u * 0.30f),
                Offset(x - u * 0.08f, cy + u * 0.30f),
                u * 0.085f,
                StrokeCap.Round
            )
        }
    }
}

@Composable
fun CompassGlyph(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier) {
        val u = minOf(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = u * 0.40f
        val stroke = u * 0.085f
        drawCircle(tint, r, Offset(cx, cy), style = Stroke(stroke))
        val path = Path().apply {
            moveTo(cx, cy - r * 0.62f)
            lineTo(cx + r * 0.34f, cy + r * 0.10f)
            lineTo(cx, cy + r * 0.62f)
            lineTo(cx - r * 0.34f, cy + r * 0.10f)
            close()
        }
        drawPath(path, tint, style = Stroke(stroke * 0.8f, join = StrokeJoin.Round, cap = StrokeCap.Round))
        drawCircle(tint, stroke * 0.55f, Offset(cx, cy))
    }
}

@Composable
fun SunriseGlyph(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier) {
        val u = minOf(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val stroke = u * 0.085f
        val horizonY = cy + u * 0.24f
        drawLine(tint, Offset(cx - u * 0.42f, horizonY), Offset(cx + u * 0.42f, horizonY), stroke, StrokeCap.Round)
        val sunR = u * 0.20f
        drawArc(
            color = tint,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - sunR, horizonY - sunR),
            size = Size(sunR * 2f, sunR * 2f),
            style = Stroke(stroke, cap = StrokeCap.Round)
        )
        val chevY = cy - u * 0.30f
        drawLine(tint, Offset(cx - u * 0.14f, chevY + u * 0.14f), Offset(cx, chevY), stroke, StrokeCap.Round)
        drawLine(tint, Offset(cx, chevY), Offset(cx + u * 0.14f, chevY + u * 0.14f), stroke, StrokeCap.Round)
    }
}

@Composable
fun SunsetGlyph(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier) {
        val u = minOf(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val stroke = u * 0.085f
        val horizonY = cy + u * 0.24f
        drawLine(tint, Offset(cx - u * 0.42f, horizonY), Offset(cx + u * 0.42f, horizonY), stroke, StrokeCap.Round)
        val sunR = u * 0.20f
        drawArc(
            color = tint,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - sunR, horizonY - sunR),
            size = Size(sunR * 2f, sunR * 2f),
            style = Stroke(stroke, cap = StrokeCap.Round)
        )
        val chevY = cy - u * 0.30f
        drawLine(tint, Offset(cx - u * 0.14f, chevY), Offset(cx, chevY + u * 0.14f), stroke, StrokeCap.Round)
        drawLine(tint, Offset(cx, chevY + u * 0.14f), Offset(cx + u * 0.14f, chevY), stroke, StrokeCap.Round)
    }
}

@Composable
fun UvGlyph(
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier) {
        val u = minOf(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = u * 0.17f
        val stroke = u * 0.085f
        drawCircle(tint, r, Offset(cx, cy))
        for (i in 0 until 8) {
            val angle = Math.toRadians(i * 45.0)
            val cosA = cos(angle).toFloat()
            val sinA = sin(angle).toFloat()
            val inner = r + u * 0.09f
            val outer = u * 0.42f
            drawLine(
                tint,
                Offset(cx + inner * cosA, cy + inner * sinA),
                Offset(cx + outer * cosA, cy + outer * sinA),
                stroke,
                StrokeCap.Round
            )
        }
    }
}

/**
 * Draws the moon disc with the illuminated portion determined by [phaseFraction], where 0.0 is
 * the new moon, 0.25 the first quarter, 0.5 the full moon and 0.75 the last quarter. Waxing
 * phases light the right half, waning phases light the left half (northern-hemisphere view).
 */
@Composable
fun MoonPhaseGlyph(
    phaseFraction: Float,
    modifier: Modifier = Modifier.size(22.dp),
    tint: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(modifier) {
        val u = minOf(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = u * 0.40f
        val stroke = u * 0.07f
        val fraction = ((phaseFraction % 1f) + 1f) % 1f
        // cos of the phase angle: +1 at new moon, -1 at full moon, 0 at the quarters.
        val terminator = cos(2.0 * Math.PI * fraction).toFloat()
        val terminatorRadius = (r * abs(terminator)).coerceAtLeast(0.01f)
        val waxing = fraction < 0.5f
        val fullDisc = Rect(cx - r, cy - r, cx + r, cy + r)
        val terminatorDisc = Rect(cx - terminatorRadius, cy - r, cx + terminatorRadius, cy + r)
        val lit = Path().apply {
            moveTo(cx, cy - r)
            if (waxing) {
                // Right limb from top to bottom, then the terminator back up.
                arcTo(fullDisc, -90f, 180f, false)
                arcTo(
                    terminatorDisc,
                    90f,
                    // Crescent bulges into the lit side; gibbous bulges into the dark side.
                    if (terminator > 0f) -180f else 180f,
                    false
                )
            } else {
                // Left limb from top to bottom, then the terminator back up.
                arcTo(fullDisc, -90f, -180f, false)
                arcTo(
                    terminatorDisc,
                    90f,
                    if (terminator > 0f) 180f else -180f,
                    false
                )
            }
            close()
        }
        drawPath(lit, tint)
        drawCircle(tint, r, Offset(cx, cy), style = Stroke(stroke))
    }
}

private fun DrawScope.drawDroplet(color: Color, cx: Float, cy: Float, r: Float, stroke: Float) {
    val path = Path().apply {
        moveTo(cx, cy - r * 1.15f)
        cubicTo(
            cx + r * 0.18f, cy - r * 0.62f,
            cx + r * 0.92f, cy - r * 0.18f,
            cx + r * 0.92f, cy + r * 0.30f
        )
        arcTo(
            rect = Rect(
                cx - r * 0.92f,
                cy + r * 0.30f - r * 0.92f,
                cx + r * 0.92f,
                cy + r * 0.30f + r * 0.92f
            ),
            startAngleDegrees = 0f,
            sweepAngleDegrees = 180f,
            forceMoveTo = false
        )
        cubicTo(
            cx - r * 0.92f, cy - r * 0.18f,
            cx - r * 0.18f, cy - r * 0.62f,
            cx, cy - r * 1.15f
        )
        close()
    }
    drawPath(path, color, style = Stroke(stroke, join = StrokeJoin.Round, cap = StrokeCap.Round))
}