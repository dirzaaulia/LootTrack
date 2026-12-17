package com.dirzaaulia.loottrack.ui.detail

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
internal fun CheckmarkIcon(modifier: Modifier = Modifier, tint: Color = StitchColors.NeonEmerald) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * ICON_P20, size.height * ICON_P52)
            lineTo(size.width * ICON_P42, size.height * ICON_P74)
            lineTo(size.width * ICON_P82, size.height * ICON_P28)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = size.width * ICON_STROKE_MEDIUM, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
internal fun ChartTrendIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.width * ICON_STROKE_THIN, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = StitchColors.Purple400,
            topLeft = Offset(size.width * ICON_P16, size.height * ICON_P16),
            size = Size(size.width * ICON_P68, size.height * ICON_P52),
            cornerRadius = CornerRadius(size.width * ICON_STROKE_THIN),
            style = stroke,
        )
        val path = Path().apply {
            moveTo(size.width * ICON_P28, size.height * ICON_P50)
            lineTo(size.width * ICON_P42, size.height * ICON_P36)
            lineTo(size.width * ICON_P54, size.height * ICON_P48)
            lineTo(size.width * ICON_P72, size.height * ICON_P30)
            moveTo(size.width * ICON_P34, size.height * ICON_P86)
            lineTo(size.width * ICON_P50, size.height * ICON_P68)
            lineTo(size.width * ICON_P66, size.height * ICON_P86)
        }
        drawPath(path = path, color = StitchColors.Purple400, style = stroke)
    }
}

@Composable
internal fun ShareNodesIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.width * ICON_STROKE_THIN
        val r = size.width * ICON_NODE_RADIUS
        val left = Offset(size.width * ICON_P25, size.height * ICON_P50)
        val topRight = Offset(size.width * ICON_P75, size.height * ICON_P22)
        val bottomRight = Offset(size.width * ICON_P75, size.height * ICON_P78)
        drawLine(StitchColors.Purple400, left, topRight, strokeWidth)
        drawLine(StitchColors.Purple400, left, bottomRight, strokeWidth)
        drawCircle(StitchColors.Purple400, radius = r, center = left, style = Stroke(strokeWidth))
        drawCircle(StitchColors.Purple400, radius = r, center = topRight, style = Stroke(strokeWidth))
        drawCircle(StitchColors.Purple400, radius = r, center = bottomRight, style = Stroke(strokeWidth))
    }
}

@Composable
internal fun BellIcon(tint: Color, isFilled: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.width * ICON_STROKE_THIN, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(size.width * ICON_P28, size.height * ICON_P70)
            cubicTo(
                size.width * ICON_P28,
                size.height * ICON_P40,
                size.width * ICON_P35,
                size.height * ICON_P20,
                size.width * ICON_P50,
                size.height * ICON_P20,
            )
            cubicTo(
                size.width * ICON_P65,
                size.height * ICON_P20,
                size.width * ICON_P72,
                size.height * ICON_P40,
                size.width * ICON_P72,
                size.height * ICON_P70,
            )
            lineTo(size.width * ICON_P82, size.height * ICON_P80)
            lineTo(size.width * ICON_P18, size.height * ICON_P80)
            close()
        }
        if (isFilled) drawPath(path = path, color = tint) else drawPath(path = path, color = tint, style = stroke)
        drawCircle(
            color = tint,
            radius = size.width * ICON_STROKE_THIN,
            center = Offset(size.width * ICON_P50, size.height * ICON_P88),
        )
    }
}

@Composable
internal fun ExternalLinkIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.width * ICON_STROKE_MEDIUM, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(size.width * ICON_P42, size.height * ICON_P25)
            lineTo(size.width * ICON_P22, size.height * ICON_P25)
            lineTo(size.width * ICON_P22, size.height * ICON_P78)
            lineTo(size.width * ICON_P75, size.height * ICON_P78)
            lineTo(size.width * ICON_P75, size.height * ICON_P58)
            moveTo(size.width * ICON_P58, size.height * ICON_P18)
            lineTo(size.width * ICON_P82, size.height * ICON_P18)
            lineTo(size.width * ICON_P82, size.height * ICON_P42)
            moveTo(size.width * ICON_P82, size.height * ICON_P18)
            lineTo(size.width * ICON_P42, size.height * ICON_P58)
        }
        drawPath(path = path, color = Color.White, style = stroke)
    }
}

private const val ICON_STROKE_THIN = 0.09f
private const val ICON_STROKE_MEDIUM = 0.11f
private const val ICON_NODE_RADIUS = 0.11f
private const val ICON_P16 = 0.16f
private const val ICON_P18 = 0.18f
private const val ICON_P20 = 0.20f
private const val ICON_P22 = 0.22f
private const val ICON_P25 = 0.25f
private const val ICON_P28 = 0.28f
private const val ICON_P30 = 0.30f
private const val ICON_P34 = 0.34f
private const val ICON_P35 = 0.35f
private const val ICON_P36 = 0.36f
private const val ICON_P40 = 0.40f
private const val ICON_P42 = 0.42f
private const val ICON_P48 = 0.48f
private const val ICON_P50 = 0.50f
private const val ICON_P52 = 0.52f
private const val ICON_P54 = 0.54f
private const val ICON_P58 = 0.58f
private const val ICON_P65 = 0.65f
private const val ICON_P66 = 0.66f
private const val ICON_P68 = 0.68f
private const val ICON_P70 = 0.70f
private const val ICON_P72 = 0.72f
private const val ICON_P74 = 0.74f
private const val ICON_P75 = 0.75f
private const val ICON_P78 = 0.78f
private const val ICON_P80 = 0.80f
private const val ICON_P82 = 0.82f
private const val ICON_P86 = 0.86f
private const val ICON_P88 = 0.88f
