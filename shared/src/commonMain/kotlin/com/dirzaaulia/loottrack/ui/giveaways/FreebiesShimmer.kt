package com.dirzaaulia.loottrack.ui.giveaways

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

fun Modifier.shimmer(): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "shimmerTransition")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerOffset",
    )
    val shimmerColors = listOf(
        Color(0xFF1E1A33),
        Color(0xFF332D52),
        Color(0xFF1E1A33),
    )
    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 600f, translateAnim - 600f),
        end = Offset(translateAnim, translateAnim),
    )
    background(brush)
}

@Composable
internal fun GiveawaySpotlightSkeleton(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(GiveawaysTokens.compactSpacing)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(width = 110.dp, height = 16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .shimmer(),
            )
            Box(
                Modifier
                    .size(width = 90.dp, height = 14.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .shimmer(),
            )
        }
        Surface(
            shape = RoundedCornerShape(GiveawaysTokens.cardCorner),
            color = GiveawaysTokens.obsidian850,
            border = BorderStroke(GiveawaysTokens.borderWidth, GiveawaysTokens.obsidian700),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(GiveawaysTokens.spotlightHeight)
                        .shimmer(),
                )
                Column(
                    modifier = Modifier.fillMaxWidth().padding(GiveawaysTokens.contentPadding),
                    verticalArrangement = Arrangement.spacedBy(GiveawaysTokens.compactSpacing),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(0.7f)
                            .height(20.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .shimmer(),
                    )
                    Box(
                        Modifier
                            .fillMaxWidth(0.9f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .shimmer(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(width = 80.dp, height = 24.dp)
                                .clip(RoundedCornerShape(GiveawaysTokens.badgeCorner))
                                .shimmer(),
                        )
                        Box(
                            Modifier
                                .size(width = 100.dp, height = 36.dp)
                                .clip(RoundedCornerShape(GiveawaysTokens.badgeCorner))
                                .shimmer(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun GiveawayRowSkeleton(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(GiveawaysTokens.cardCorner),
        color = GiveawaysTokens.obsidian850,
        border = BorderStroke(GiveawaysTokens.borderWidth, GiveawaysTokens.obsidian700),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(GiveawaysTokens.cardPadding),
            horizontalArrangement = Arrangement.spacedBy(GiveawaysTokens.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(GiveawaysTokens.rowThumbSize)
                    .clip(RoundedCornerShape(GiveawaysTokens.innerCorner))
                    .shimmer(),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(GiveawaysTokens.compactSpacing),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(0.75f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .shimmer(),
                )
                Box(
                    Modifier
                        .fillMaxWidth(0.5f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .shimmer(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(width = 60.dp, height = 18.dp)
                            .clip(RoundedCornerShape(GiveawaysTokens.badgeCorner))
                            .shimmer(),
                    )
                    Box(
                        Modifier
                            .size(width = 72.dp, height = 28.dp)
                            .clip(RoundedCornerShape(GiveawaysTokens.badgeCorner))
                            .shimmer(),
                    )
                }
            }
        }
    }
}
