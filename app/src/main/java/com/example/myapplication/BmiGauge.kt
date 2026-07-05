package com.example.myapplication

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI

/**
 * Draws the colored semicircular BMI gauge with a needle pointing at [bmi],
 * matching the dashboard mockup (10 -> 50 scale, tick labels along the arc).
 */
@Composable
fun BmiGauge(
    bmi: Double,
    modifier: Modifier = Modifier
) {
    val ticks = listOf(10.0, 20.0, 30.0, 40.0, 50.0)
    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(2f)
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().aspectRatio(2f)) {
            val strokeWidth = size.height * 0.16f
            val radius = size.height - strokeWidth / 2f
            val center = Offset(size.width / 2f, size.height)
            val arcSize = Size(radius * 2f, radius * 2f)
            val topLeft = Offset(center.x - radius, center.y - radius)

            fun valueToAngle(v: Double): Float {
                val clamped = v.coerceIn(GAUGE_MIN, GAUGE_MAX)
                return (180f + ((clamped - GAUGE_MIN) / (GAUGE_MAX - GAUGE_MIN)) * 180f).toFloat()
            }

            // Colored category segments
            bmiCategories.forEach { category ->
                val segStart = category.min.coerceAtLeast(GAUGE_MIN)
                val segEnd = category.max.coerceAtMost(GAUGE_MAX)
                if (segEnd <= GAUGE_MIN || segStart >= GAUGE_MAX || segStart >= segEnd) return@forEach

                val startAngle = valueToAngle(segStart)
                val endAngle = valueToAngle(segEnd)
                drawArc(
                    color = category.color,
                    startAngle = startAngle,
                    sweepAngle = endAngle - startAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
            }

            // Tick labels under the arc
            ticks.forEach { tickValue ->
                val angleDeg = valueToAngle(tickValue)
                val angleRad = angleDeg * PI / 180f
                val labelRadius = radius + strokeWidth / 2f + 14.dp.toPx()
                val x = center.x + labelRadius * cos(angleRad).toFloat()
                val y = center.y + labelRadius * sin(angleRad).toFloat()

                val text = if (tickValue == tickValue.toInt().toDouble()) tickValue.toInt().toString() else tickValue.toString()
                val layout = textMeasurer.measure(
                    text = text,
                    style = TextStyle(fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
                )
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(x - layout.size.width / 2f, y - layout.size.height / 2f)
                )
            }

            // Needle
            val needleAngleDeg = valueToAngle(bmi)
            val needleAngleRad = needleAngleDeg * PI / 180f
            val needleLength = radius - strokeWidth * 0.7f
            val needleEnd = Offset(
                center.x + needleLength * cos(needleAngleRad).toFloat(),
                center.y + needleLength * sin(needleAngleRad).toFloat()
            )
            drawLine(
                color = Color(0xFF2C3E50),
                start = center,
                end = needleEnd,
                strokeWidth = 6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color(0xFF2C3E50),
                radius = 9.dp.toPx(),
                center = center
            )
            drawCircle(
                color = Color.White,
                radius = 3.dp.toPx(),
                center = center
            )
        }
    }
}
