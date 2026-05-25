package com.macro.aggregator.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.macro.aggregator.presentation.theme.ImpactLow
import com.macro.aggregator.presentation.theme.ImpactMedium
import com.macro.aggregator.presentation.theme.ImpactHigh
import com.macro.aggregator.presentation.theme.ImpactCritical
import com.macro.aggregator.presentation.theme.SentimentBullish
import com.macro.aggregator.presentation.theme.SentimentBearish

@Composable
fun ImpactBadge(
    impact: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (impact.uppercase()) {
        "LOW" -> Pair(ImpactLow.copy(alpha = 0.15f), ImpactLow)
        "MEDIUM" -> Pair(ImpactMedium.copy(alpha = 0.15f), ImpactMedium)
        "HIGH" -> Pair(ImpactHigh.copy(alpha = 0.15f), ImpactHigh)
        "CRITICAL" -> Pair(ImpactCritical.copy(alpha = 0.15f), ImpactCritical)
        else -> Pair(Color(0xFF64748B).copy(alpha = 0.15f), Color(0xFF94A3B8))
    }

    Box(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = impact.uppercase(),
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun SentimentBadge(
    sentiment: String,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, label) = when (sentiment.uppercase()) {
        "BULLISH", "POSITIVE" -> Triple(SentimentBullish.copy(alpha = 0.15f), SentimentBullish, "BULLISH")
        "BEARISH", "NEGATIVE" -> Triple(SentimentBearish.copy(alpha = 0.15f), SentimentBearish, "BEARISH")
        else -> Triple(Color(0xFF64748B).copy(alpha = 0.15f), Color(0xFF94A3B8), "NEUTRAL")
    }

    Box(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}
