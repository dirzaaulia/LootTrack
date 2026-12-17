package com.dirzaaulia.loottrack.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirzaaulia.loottrack.model.PriceObservation
import kotlin.math.max
import kotlin.math.min

@Composable
internal fun PriceHistoryCard(
    history: List<PriceObservation>,
    formatPrice: (String) -> String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = StitchColors.SurfaceCard,
        border = BorderStroke(DetailTokens.borderThin, StitchColors.PurpleBorderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PriceHistoryHeader(history = history, formatPrice = formatPrice)
            PriceHistoryCanvas(history = history)
            PriceHistoryFooter()
        }
    }
}

@Composable
private fun PriceHistoryHeader(
    history: List<PriceObservation>,
    formatPrice: (String) -> String,
) {
    val prices = history.map { it.priceUsd }
    val minPrice = prices.minOrNull()
    val maxPrice = prices.maxOrNull()
    val currentPrice = prices.lastOrNull()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(StitchColors.NeonEmerald),
            )
            Text(
                text = "PRICE HISTORY (30 DAYS)",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = StitchColors.TextPurpleSub,
            )
        }

        if (minPrice != null && currentPrice != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Lowest",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = StitchColors.TextMuted,
                    )
                    Text(
                        text = formatPrice(minPrice.toString()),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = StitchColors.NeonEmerald,
                    )
                }
                if (maxPrice != null && maxPrice > minPrice) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Peak",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = StitchColors.TextMuted,
                        )
                        Text(
                            text = formatPrice(maxPrice.toString()),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = StitchColors.Rose400,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceHistoryCanvas(
    history: List<PriceObservation>,
) {
    if (history.size < 2) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(StitchColors.SurfaceElevated.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Live price observation active • Daily updates from 14 stores",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = StitchColors.TextMuted,
            )
        }
        return
    }

    val prices = history.map { it.priceUsd }
    val times = history.map { it.observedAt }

    val minPrice = prices.minOrNull() ?: 0.0
    val maxPrice = prices.maxOrNull() ?: 1.0
    val priceRange = max(maxPrice - minPrice, 0.01)

    val minTime = times.minOrNull() ?: 0L
    val maxTime = times.maxOrNull() ?: 1L
    val timeRange = max(maxTime - minTime, 1L).toDouble()

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(StitchColors.SurfaceElevated.copy(alpha = 0.3f))
            .padding(horizontal = 8.dp, vertical = 12.dp),
    ) {
        val width = size.width
        val height = size.height

        // Subtle horizontal guide lines
        val linePaint = StitchColors.PurpleBorderSubtle
        drawLine(linePaint, Offset(0f, 0f), Offset(width, 0f), strokeWidth = 1f)
        drawLine(linePaint, Offset(0f, height / 2f), Offset(width, height / 2f), strokeWidth = 1f)
        drawLine(linePaint, Offset(0f, height), Offset(width, height), strokeWidth = 1f)

        // Compute points
        val points = history.map { obs ->
            val x = ((obs.observedAt - minTime).toDouble() / timeRange).toFloat() * width
            val normalizedPrice = ((obs.priceUsd - minPrice) / priceRange).toFloat()
            val y = height - (normalizedPrice * height)
            Offset(x.coerceIn(0f, width), y.coerceIn(0f, height))
        }

        if (points.isNotEmpty()) {
            val strokePath = Path()
            val fillPath = Path()

            strokePath.moveTo(points.first().x, points.first().y)
            fillPath.moveTo(points.first().x, height)
            fillPath.lineTo(points.first().x, points.first().y)

            for (i in 1 until points.size) {
                val prev = points[i - 1]
                val curr = points[i]
                // Step-line for price changes
                strokePath.lineTo(curr.x, prev.y)
                strokePath.lineTo(curr.x, curr.y)

                fillPath.lineTo(curr.x, prev.y)
                fillPath.lineTo(curr.x, curr.y)
            }

            fillPath.lineTo(points.last().x, height)
            fillPath.close()

            // Fill area with gradient
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        StitchColors.NeonEmerald.copy(alpha = 0.25f),
                        Color.Transparent,
                    ),
                    startY = 0f,
                    endY = height,
                ),
            )

            // Draw line
            drawPath(
                path = strokePath,
                color = StitchColors.NeonEmerald,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
            )

            // Draw current point dot
            val lastPoint = points.last()
            drawCircle(
                color = StitchColors.Midnight,
                radius = 5.dp.toPx(),
                center = lastPoint,
            )
            drawCircle(
                color = StitchColors.NeonEmerald,
                radius = 3.5.dp.toPx(),
                center = lastPoint,
            )
        }
    }
}

@Composable
private fun PriceHistoryFooter() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Tracked across 14 verified storefronts",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
            color = StitchColors.TextMuted,
        )
        Text(
            text = "LootTrack Data Bank",
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = StitchColors.TextPurpleSub.copy(alpha = 0.7f),
        )
    }
}
