package com.macro.aggregator.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.macro.aggregator.presentation.theme.PrimaryBlue
import com.macro.aggregator.presentation.theme.SentimentBullish

@Composable
fun VolatilityChart(
    dataPoints: List<Float>,
    modifier: Modifier = Modifier,
    lineColor: Color = PrimaryBlue,
    fillColor: Color = PrimaryBlue.copy(alpha = 0.15f)
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0F1322)) // DarkSurface
            .padding(vertical = 12.dp, horizontal = 8.dp)
    ) {
        if (dataPoints.isEmpty()) return@Box

        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val paddingLeft = 16.dp.toPx()
            val paddingRight = 16.dp.toPx()
            val paddingTop = 16.dp.toPx()
            val paddingBottom = 16.dp.toPx()

            val chartWidth = width - paddingLeft - paddingRight
            val chartHeight = height - paddingTop - paddingBottom

            val maxVal = (dataPoints.maxOrNull() ?: 1f).coerceAtLeast(1f)
            val minVal = (dataPoints.minOrNull() ?: 0f).coerceAtMost(maxVal - 0.1f)
            val range = maxVal - minVal

            // Helper to get X and Y coordinates
            fun getX(index: Int): Float {
                return paddingLeft + (index.toFloat() / (dataPoints.size - 1)) * chartWidth
            }

            fun getY(value: Float): Float {
                val ratio = if (range == 0f) 0.5f else (value - minVal) / range
                return paddingTop + chartHeight - (ratio * chartHeight)
            }

            // 1. Draw Grid Lines (3 horizontal dotted lines)
            val gridLines = 4
            for (i in 0 until gridLines) {
                val gridY = paddingTop + (chartHeight / (gridLines - 1)) * i
                drawLine(
                    color = Color(0xFF1E293B),
                    start = Offset(paddingLeft, gridY),
                    end = Offset(width - paddingRight, gridY),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
            }

            // 2. Build Smooth Path & Area Fill Path
            val strokePath = Path()
            val fillPath = Path()

            if (dataPoints.size > 1) {
                val firstX = getX(0)
                val firstY = getY(dataPoints[0])
                strokePath.moveTo(firstX, firstY)
                fillPath.moveTo(firstX, height - paddingBottom)
                fillPath.lineTo(firstX, firstY)

                for (i in 1 until dataPoints.size) {
                    val prevX = getX(i - 1)
                    val prevY = getY(dataPoints[i - 1])
                    val currX = getX(i)
                    val currY = getY(dataPoints[i])

                    // Control points for cubic bezier curves (smooth rendering)
                    val controlX1 = prevX + (currX - prevX) / 2f
                    val controlY1 = prevY
                    val controlX2 = prevX + (currX - prevX) / 2f
                    val controlY2 = currY

                    strokePath.cubicTo(
                        controlX1, controlY1,
                        controlX2, controlY2,
                        currX, currY
                    )

                    fillPath.cubicTo(
                        controlX1, controlY1,
                        controlX2, controlY2,
                        currX, currY
                    )
                }

                val lastX = getX(dataPoints.size - 1)
                fillPath.lineTo(lastX, height - paddingBottom)
                fillPath.close()
            }

            // 3. Draw Gradient Fill Area
            val areaBrush = Brush.verticalGradient(
                colors = listOf(fillColor, Color.Transparent),
                startY = paddingTop,
                endY = height - paddingBottom
            )
            drawPath(path = fillPath, brush = areaBrush)

            // 4. Draw Line Stroke
            drawPath(
                path = strokePath,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            // 5. Draw End Point Highlight Node
            if (dataPoints.isNotEmpty()) {
                val lastX = getX(dataPoints.size - 1)
                val lastY = getY(dataPoints.last())
                drawCircle(
                    color = lineColor,
                    radius = 6.dp.toPx(),
                    center = Offset(lastX, lastY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.dp.toPx(),
                    center = Offset(lastX, lastY)
                )
            }
        }
    }
}
