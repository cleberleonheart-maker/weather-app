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