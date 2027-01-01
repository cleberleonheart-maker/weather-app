package com.cleberleonheart.weatherapp.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.cos
import kotlin.math.sin

private val SunColor = Color(0xFFFFC107)
private val MoonColor = Color(0xFFCFD8DC)
private val CraterColor = Color(0xFFB0BEC5)
private val CloudColor = Color(0xFF90A4AE)
private val DarkCloudColor = Color(0xFF607D8B)
private val RainColor = Color(0xFF42A5F5)
private val SnowColor = Color(0xFFE3F2FD)
private val BoltColor = Color(0xFFFFCA28)

@Composable
fun WeatherIcon(
    code: Int,
    isDay: Boolean = true,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    val semanticsModifier = modifier.semantics {
        this.contentDescription = contentDescription ?: ""
    }
    Canvas(semanticsModifier) {
        val u = minOf(size.width, size.height)
        val cx = size.width / 2f
        val cy = size.height / 2f

        when {
            code == 0 && isDay -> drawSun(cx, cy, u)
            code == 0 -> drawMoon(cx, cy, u)
            code in 1..2 -> {
                if (isDay) drawSun(cx - u * 0.18f, cy - u * 0.18f, u * 0.7f)
                drawCloud(cx + u * 0.05f, cy + u * 0.12f, u * 0.62f, CloudColor)
            }
            code == 3 -> drawCloud(cx, cy, u * 0.7f, CloudColor)
            code in 45..48 -> {
                drawCloud(cx, cy - u * 0.1f, u * 0.6f, CloudColor)
                drawFogLines(cx, cy + u * 0.24f, u)
            }
            code in 51..57 -> {
                drawCloud(cx, cy - u * 0.12f, u * 0.6f, CloudColor)
                drawDrops(cx, cy + u * 0.22f, u, count = 3, short = true)
            }
            code in 61..67 -> {
                drawCloud(cx, cy - u * 0.12f, u * 0.6f, DarkCloudColor)
                drawDrops(cx, cy + u * 0.22f, u, count = 4, short = false)
            }
            code in 71..77 || code in 85..86 -> {
                drawCloud(cx, cy - u * 0.12f, u * 0.6f, CloudColor)
                drawSnow(cx, cy + u * 0.24f, u)
            }
            code in 80..82 -> {
                drawCloud(cx, cy - u * 0.12f, u * 0.6f, DarkCloudColor)
                drawDrops(cx, cy + u * 0.22f, u, count = 5, short = false)
            }
            code in 95..99 -> {
                drawCloud(cx, cy - u * 0.16f, u * 0.62f, DarkCloudColor)
                drawBolt(cx, cy + u * 0.1f, u * 0.5f)
            }
            else -> drawCloud(cx, cy, u * 0.7f, CloudColor)
        }
    }
}

private fun DrawScope.drawSun(cx: Float, cy: Float, u: Float) {
    val r = u * 0.22f
    drawCircle(SunColor, radius = r, center = Offset(cx, cy))
    val rayStart = r + u * 0.06f
    val rayLength = u * 0.12f
    for (i in 0 until 8) {
        val rad = i * 45.0
        val angle = Math.toRadians(rad)
        val startX = cx + rayStart * cos(angle).toFloat()
        val startY = cy + rayStart * sin(angle).toFloat()
        val endX = cx + (rayStart + rayLength) * cos(angle).toFloat()
        val endY = cy + (rayStart + rayLength) * sin(angle).toFloat()
        drawLine(
            color = SunColor,
            start = Offset(startX, startY),
            end = Offset(endX, endY),
            strokeWidth = u * 0.05f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawMoon(cx: Float, cy: Float, u: Float) {
    val r = u * 0.26f
    drawCircle(MoonColor, radius = r, center = Offset(cx, cy))
    drawCircle(CraterColor, radius = r * 0.18f, center = Offset(cx - r * 0.3f, cy - r * 0.2f))
    drawCircle(CraterColor, radius = r * 0.12f, center = Offset(cx + r * 0.28f, cy + r * 0.3f))
}

private fun DrawScope.drawCloud(cx: Float, cy: Float, s: Float, color: Color) {
    drawCircle(color, radius = s * 0.32f, center = Offset(cx - s * 0.42f, cy + s * 0.12f))
    drawCircle(color, radius = s * 0.44f, center = Offset(cx, cy - s * 0.06f))
    drawCircle(color, radius = s * 0.3f, center = Offset(cx + s * 0.42f, cy + s * 0.14f))
    drawRoundRect(
        color = color,
        topLeft = Offset(cx - s * 0.62f, cy + s * 0.12f),
        size = Size(s * 1.24f, s * 0.34f),
        cornerRadius = CornerRadius(s * 0.17f, s * 0.17f)
    )
}

private fun DrawScope.drawDrops(cx: Float, cy: Float, u: Float, count: Int, short: Boolean) {
    val spread = u * 0.5f
    val length = if (short) u * 0.12f else u * 0.2f
    val step = spread / (count - 1).coerceAtLeast(1)
    for (i in 0 until count) {
        val x = cx - spread / 2 + step * i
        drawLine(
            color = RainColor,
            start = Offset(x, cy),
            end = Offset(x - u * 0.05f, cy + length),
            strokeWidth = u * 0.045f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawSnow(cx: Float, cy: Float, u: Float) {
    val spread = u * 0.5f
    for (i in 0 until 3) {
        val x = cx - spread / 2 + spread * i / 2f
        val y = cy + (i % 2) * u * 0.08f
        drawCircle(SnowColor, radius = u * 0.05f, center = Offset(x, y))
    }
}

private fun DrawScope.drawFogLines(cx: Float, cy: Float, u: Float) {
    for (i in 0 until 3) {
        val y = cy + i * u * 0.12f
        val halfWidth = u * (0.3f - i * 0.05f)
        drawLine(
            color = CloudColor,
            start = Offset(cx - halfWidth, y),
            end = Offset(cx + halfWidth, y),
            strokeWidth = u * 0.05f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawBolt(cx: Float, cy: Float, s: Float) {
    val path = Path().apply {
        moveTo(cx + s * 0.1f, cy)
        lineTo(cx - s * 0.2f, cy + s * 0.45f)
        lineTo(cx + s * 0.02f, cy + s * 0.45f)
        lineTo(cx - s * 0.12f, cy + s * 0.9f)
        lineTo(cx + s * 0.28f, cy + s * 0.35f)
        lineTo(cx + s * 0.06f, cy + s * 0.35f)
        lineTo(cx + s * 0.22f, cy)
        close()
    }
    drawPath(path, BoltColor)
}