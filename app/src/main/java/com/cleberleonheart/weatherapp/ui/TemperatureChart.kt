package com.cleberleonheart.weatherapp.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cleberleonheart.weatherapp.data.HourlyForecast
import com.cleberleonheart.weatherapp.l10n.Strings
import kotlin.math.roundToInt

/**
 * Card with a smoothed line chart of the next 24 hourly temperatures, time markers below it and
 * a summary row (accumulated rain, max and min of the window).
 */
@Composable
fun TemperatureChart(
    hours: List<HourlyForecast>,
    containerColor: Color,
    border: BorderStroke?,
    strings: Strings
) {
    if (hours.size < 2) return
    val temperatures = hours.map { it.temperatureC }
    val minTemperature = temperatures.min()
    val maxTemperature = temperatures.max()
    val rainMm = hours.sumOf { it.precipitationMm }
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = border,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = strings.temperatureChartTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.height(14.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                drawTemperatureCurve(
                    temperatures = temperatures,
                    minTemperature = minTemperature,
                    maxTemperature = maxTemperature,
                    lineColor = lineColor,
                    gridColor = gridColor
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = hourLabel(hours.first().time),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = hourLabel(hours[hours.size / 2].time),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = hourLabel(hours.last().time),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                ChartStat(
                    strings.rainNext24h,
                    "${String.format(strings.locale, "%.1f", rainMm)} mm"
                )
                ChartStat(strings.highLabel, "${maxTemperature.roundToInt()}°")
                ChartStat(strings.lowLabel, "${minTemperature.roundToInt()}°")
            }
        }
    }
}

@Composable
private fun ChartStat(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun hourLabel(time: String): String =
    if (time.length >= 16) time.substring(11, 16) else time

private fun DrawScope.drawTemperatureCurve(
    temperatures: List<Double>,
    minTemperature: Double,
    maxTemperature: Double,
    lineColor: Color,
    gridColor: Color
) {
    val count = temperatures.size
    val sidePadding = 2.dp.toPx()
    val verticalPadding = 8.dp.toPx()
    val chartWidth = size.width - sidePadding * 2f
    val chartHeight = size.height - verticalPadding * 2f
    val range = (maxTemperature - minTemperature).takeIf { it > 0.001 } ?: 1.0

    fun pointAt(index: Int): Offset {
        val x = sidePadding + chartWidth * (index.toDouble() / (count - 1)).toFloat()
        val normalized = ((temperatures[index] - minTemperature) / range).toFloat()
        val y = verticalPadding + chartHeight * (1f - normalized)
        return Offset(x, y)
    }

    for (fraction in listOf(0f, 0.5f, 1f)) {
        val y = verticalPadding + chartHeight * (1f - fraction)
        drawLine(
            gridColor,
            Offset(sidePadding, y),
            Offset(size.width - sidePadding, y),
            1.dp.toPx()
        )
    }

    val points = List(count) { pointAt(it) }
    val curve = Path().apply { addSmoothCurve(points) }
    val fill = Path().apply {
        addSmoothCurve(points)
        lineTo(points.last().x, size.height)
        lineTo(points.first().x, size.height)
        close()
    }
    drawPath(
        fill,
        Brush.verticalGradient(
            listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.02f))
        )
    )
    drawPath(
        curve,
        lineColor,
        style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawCircle(lineColor, 3.dp.toPx(), points.first())
    drawCircle(lineColor, 3.dp.toPx(), points.last())
}

/** Smoothed polyline through [points] using quadratic segments between midpoints. */
private fun Path.addSmoothCurve(points: List<Offset>) {
    val first = points.first()
    val last = points.last()
    moveTo(first.x, first.y)
    if (points.size == 2) {
        lineTo(last.x, last.y)
        return
    }
    for (index in 1 until points.size - 1) {
        val current = points[index]
        val next = points[index + 1]
        quadraticBezierTo(
            current.x,
            current.y,
            (current.x + next.x) / 2f,
            (current.y + next.y) / 2f
        )
    }
    lineTo(last.x, last.y)
}