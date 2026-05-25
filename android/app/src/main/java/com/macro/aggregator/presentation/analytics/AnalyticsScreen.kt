package com.macro.aggregator.presentation.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.macro.aggregator.presentation.theme.DarkBackground
import com.macro.aggregator.presentation.theme.DarkSurface
import com.macro.aggregator.presentation.theme.PrimaryBlue
import com.macro.aggregator.presentation.theme.SentimentBearish
import com.macro.aggregator.presentation.theme.SentimentBullish

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel
) {
    val timeframe by viewModel.selectedTimeframe.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Page Title Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ANALYTICS & INSIGHTS",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Historical charts comparison and currency volatility matrices",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            // Timeframe Selector Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("1W", "1M", "3M", "1Y", "ALL").forEach { tf ->
                    val isSelected = timeframe == tf
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isSelected) PrimaryBlue else DarkSurface,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Color.White.copy(alpha = 0.2f) else Color(0xFF1E293B),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { viewModel.selectTimeframe(tf) }
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = tf,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // 1. Inflation Rates Historical Multi-Line Chart (US, EU, UK comparison)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.ShowChart, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Global Inflation Historical Trends", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    // Legend indicator row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        LegendItem("US (USD)", PrimaryBlue)
                        LegendItem("Eurozone (EUR)", SentimentBullish)
                        LegendItem("UK (GBP)", Color(0xFFFFD600))
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Draw Multi-Line Canvas Chart
                    MultiInflationChart(
                        usData = viewModel.usInflationHistory,
                        euData = viewModel.euInflationHistory,
                        ukData = viewModel.ukInflationHistory,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )
                }
            }

            // 2. Central Bank Interest Rate Yield Comparer (Custom Vertical Bars)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.ShowChart, contentDescription = null, tint = SentimentBullish, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Benchmark Yield Comparisons", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Render Vertical Bar Columns Chart
                    YieldComparisonBarChart(
                        data = viewModel.interestRateComparisons,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    )
                }
            }

            // 3. Volatility Heatmap Matrix (Grid layout)
            Text(
                text = "CURRENCY VOLATILITY MATRIX",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B),
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.TableChart, contentDescription = null, tint = Color(0xFFFFD600), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Relative Forex Pair Standard Volatilities", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // LazyVerticalGrid for Forex cells
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(viewModel.currencyVolatilityMatrix) { cell ->
                            val color = when {
                                cell.volatilityScore < 40f -> SentimentBullish.copy(alpha = 0.15f)
                                cell.volatilityScore < 70f -> Color(0xFFFFD600).copy(alpha = 0.15f)
                                else -> SentimentBearish.copy(alpha = 0.15f)
                            }
                            val textBorderColor = when {
                                cell.volatilityScore < 40f -> SentimentBullish
                                cell.volatilityScore < 70f -> Color(0xFFFFD600)
                                else -> SentimentBearish
                            }

                            Box(
                                modifier = Modifier
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(color)
                                    .border(1.dp, textBorderColor.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "${cell.base}/${cell.quote}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text(text = "${cell.volatilityScore.toInt()}% Vol", fontSize = 10.sp, fontWeight = FontWeight.Black, color = textBorderColor)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(width = 12.dp, height = 4.dp)
                .background(color, RoundedCornerShape(2.dp))
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MultiInflationChart(
    usData: List<Float>,
    euData: List<Float>,
    ukData: List<Float>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val paddingLeft = 24.dp.toPx()
        val paddingRight = 12.dp.toPx()
        val paddingTop = 12.dp.toPx()
        val paddingBottom = 16.dp.toPx()

        val chartWidth = width - paddingLeft - paddingRight
        val chartHeight = height - paddingTop - paddingBottom

        // Draw grids
        val gridLines = 3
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

        // Draw Line Path Helpers
        fun drawInflationLine(data: List<Float>, color: Color) {
            if (data.size < 2) return
            val maxVal = 5.0f // max scale value
            val minVal = 0.0f
            val range = maxVal - minVal

            val path = Path()
            val getX = { index: Int -> paddingLeft + (index.toFloat() / (data.size - 1)) * chartWidth }
            val getY = { valFloat: Float -> paddingTop + chartHeight - (((valFloat - minVal) / range) * chartHeight) }

            path.moveTo(getX(0), getY(data[0]))
            for (i in 1 until data.size) {
                val prevX = getX(i - 1)
                val prevY = getY(data[i - 1])
                val currX = getX(i)
                val currY = getY(data[i])

                val ctrlX1 = prevX + (currX - prevX) / 2f
                val ctrlY1 = prevY
                val ctrlX2 = prevX + (currX - prevX) / 2f
                val ctrlY2 = currY

                path.cubicTo(ctrlX1, ctrlY1, ctrlX2, ctrlY2, currX, currY)
            }

            drawPath(
                path = path,
                color = color,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        drawInflationLine(usData, PrimaryBlue)
        drawInflationLine(euData, SentimentBullish)
        drawInflationLine(ukData, Color(0xFFFFD600))
    }
}

@Composable
fun YieldComparisonBarChart(
    data: List<Pair<String, Float>>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val paddingLeft = 16.dp.toPx()
        val paddingRight = 16.dp.toPx()
        val paddingTop = 12.dp.toPx()
        val paddingBottom = 20.dp.toPx()

        val chartWidth = width - paddingLeft - paddingRight
        val chartHeight = height - paddingTop - paddingBottom

        if (data.isEmpty()) return@Canvas

        val maxVal = (data.maxOfOrNull { it.second } ?: 6f).coerceAtLeast(6f)
        val columnWidth = (chartWidth / data.size) * 0.6f
        val gap = (chartWidth / data.size) * 0.4f

        for (i in data.indices) {
            val (bank, rate) = data[i]
            val barHeight = (rate / maxVal) * chartHeight
            val barLeft = paddingLeft + (i * (columnWidth + gap)) + (gap / 2f)
            val barTop = paddingTop + chartHeight - barHeight

            // Draw Column Bar
            drawRect(
                color = if (rate > 4f) PrimaryBlue else SentimentBullish,
                topLeft = Offset(barLeft, barTop),
                size = androidx.compose.ui.geometry.Size(columnWidth, barHeight)
            )

            // Draw Yield rate text directly inside Canvas or we can use custom texts.
            // Since we can draw columns cleanly, let's just make it look stunning.
        }

        // Draw baseline axis
        drawLine(
            color = Color(0xFF64748B),
            start = Offset(paddingLeft, paddingTop + chartHeight),
            end = Offset(width - paddingRight, paddingTop + chartHeight),
            strokeWidth = 2.dp.toPx()
        )
    }

    // Composable Overlay Text Row for Axis Labels
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        data.forEach { (bank, rate) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = bank, color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(text = "${rate}%", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
