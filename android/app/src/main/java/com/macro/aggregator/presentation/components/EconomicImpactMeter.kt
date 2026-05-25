package com.macro.aggregator.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.macro.aggregator.presentation.theme.ImpactLow
import com.macro.aggregator.presentation.theme.ImpactHigh
import com.macro.aggregator.presentation.theme.ImpactCritical
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun EconomicImpactMeter(
    score: Float, // 0 to 100
    modifier: Modifier = Modifier
) {
    // Animate the score for a smooth loading feel
    val animatedScore by animateFloatAsState(
        targetValue = score,
        animationSpec = tween(durationMillis = 1200),
        label = "scoreAnimation"
    )

    val label = when {
        score < 30 -> "LOW RISK"
        score < 65 -> "MODERATE"
        score < 85 -> "HIGH IMPACT"
        else -> "CRITICAL"
    }

    val meterColor = when {
        score < 30 -> ImpactLow
        score < 65 -> Color(0xFFFFD600) // Medium
        score < 85 -> ImpactHigh
        else -> ImpactCritical
    }

    Box(
        modifier = modifier.aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            val width = size.width
            val height = size.height
            val center = Offset(width / 2f, height / 2f)
            val radius = (width.coerceAtMost(height) / 2f) - 24.dp.toPx()

            // 1. Draw Background Track (270 degrees arc from 135 to 45)
            drawArc(
                color = Color(0xFF1E293B),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
            )

            // 2. Draw Active Score Arc
            val sweepAngle = (animatedScore / 100f) * 270f
            val gradient = Brush.sweepGradient(
                colors = listOf(
                    ImpactLow,
                    Color(0xFFFFD600),
                    ImpactHigh,
                    ImpactCritical
                ),
                center = center
            )

            drawArc(
                brush = gradient,
                startAngle = 135f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
            )

            // 3. Draw Needle / Current Value Pointer Node
            val angleRad = Math.toRadians((135 + sweepAngle).toDouble())
            val needleLength = radius - 8.dp.toPx()
            val pointerOffset = Offset(
                x = center.x + (needleLength * cos(angleRad)).toFloat(),
                y = center.y + (needleLength * sin(angleRad)).toFloat()
            )

            // Pointer center node
            drawCircle(
                color = Color.White,
                radius = 6.dp.toPx(),
                center = pointerOffset
            )

            drawCircle(
                color = meterColor,
                radius = 4.dp.toPx(),
                center = pointerOffset
            )
        }

        // 4. Center Content (Score and label)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${score.toInt()}",
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = meterColor,
                letterSpacing = 1.sp
            )
        }
    }
}
