package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

internal data class TempoState(
    val progress: Float, // 0f = start/top, 1f = peak stretch/bottom
    val isEccentric: Boolean
)

/**
 * Asymmetric hypertrophy tempo curve:
 * 0.00..0.52 -> Eccentric (controlled lowering/stretch 0 -> 1)
 * 0.52..0.62 -> Brief isometric pause at max stretch (1)
 * 0.62..0.92 -> Concentric (explosive drive 1 -> 0)
 * 0.92..1.00 -> Peak lockout pause (0)
 */
internal fun computeHypertrophyTempo(rawPhase: Float): TempoState {
    val p = ((rawPhase % 1f) + 1f) % 1f
    return when {
        p < 0.52f -> {
            val t = p / 0.52f
            val eased = 0.5f - 0.5f * cos(t * PI.toFloat())
            TempoState(progress = eased, isEccentric = true)
        }
        p < 0.62f -> TempoState(progress = 1f, isEccentric = true)
        p < 0.92f -> {
            val t = (p - 0.62f) / 0.30f
            val eased = 0.5f - 0.5f * cos(t * PI.toFloat())
            TempoState(progress = 1f - eased, isEccentric = false)
        }
        else -> TempoState(progress = 0f, isEccentric = false)
    }
}

internal fun lerpOffset(a: Offset, b: Offset, t: Float): Offset =
    Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)

internal fun DrawScope.drawBlueprintBackdrop(
    gridColor: Color,
    floorColor: Color,
    floorY: Float
) {
    val step = size.minDimension / 8f
    var x = step
    while (x < size.width) {
        drawLine(
            color = gridColor,
            start = Offset(x, 0f),
            end = Offset(x, floorY),
            strokeWidth = 1f
        )
        x += step
    }
    var y = step
    while (y < floorY) {
        drawLine(
            color = gridColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1f
        )
        y += step
    }
    drawLine(
        color = floorColor,
        start = Offset(size.width * 0.06f, floorY),
        end = Offset(size.width * 0.94f, floorY),
        strokeWidth = 3.5f,
        cap = StrokeCap.Round
    )
}

internal fun DrawScope.drawLimb(
    start: Offset,
    end: Offset,
    thickness: Float,
    color: Color,
    highlightColor: Color? = null,
    highlightIntensity: Float = 0f
) {
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = thickness,
        cap = StrokeCap.Round
    )
    if (highlightColor != null && highlightIntensity > 0.05f) {
        drawLine(
            color = highlightColor.copy(alpha = (0.35f + 0.55f * highlightIntensity).coerceIn(0f, 1f)),
            start = lerpOffset(start, end, 0.15f),
            end = lerpOffset(start, end, 0.85f),
            strokeWidth = thickness * 0.62f,
            cap = StrokeCap.Round
        )
    }
}

internal fun DrawScope.drawJoint(center: Offset, radius: Float, color: Color) {
    drawCircle(color = color, radius = radius, center = center)
}

internal fun DrawScope.drawAthleteHead(
    center: Offset,
    radius: Float,
    fillColor: Color,
    outlineColor: Color
) {
    drawCircle(color = fillColor, radius = radius, center = center)
    drawCircle(
        color = outlineColor,
        radius = radius,
        center = center,
        style = Stroke(width = radius * 0.22f)
    )
}

internal fun DrawScope.drawMuscleGlow(
    center: Offset,
    radius: Float,
    accentColor: Color,
    intensity: Float
) {
    val alpha = (0.20f + 0.40f * intensity).coerceIn(0f, 0.65f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accentColor.copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

internal fun DrawScope.drawBarbellSide(
    barCenter: Offset,
    plateRadius: Float,
    plateColor: Color,
    accentRim: Color
) {
    drawCircle(
        color = plateColor,
        radius = plateRadius,
        center = barCenter
    )
    drawCircle(
        color = accentRim,
        radius = plateRadius,
        center = barCenter,
        style = Stroke(width = plateRadius * 0.18f)
    )
    drawCircle(
        color = accentRim,
        radius = plateRadius * 0.26f,
        center = barCenter
    )
}

internal fun DrawScope.drawBarbellFront(
    leftHand: Offset,
    rightHand: Offset,
    barColor: Color,
    plateColor: Color,
    accentRim: Color
) {
    val dx = rightHand.x - leftHand.x
    val dy = rightHand.y - leftHand.y
    val leftTip = Offset(leftHand.x - dx * 0.32f, leftHand.y - dy * 0.32f)
    val rightTip = Offset(rightHand.x + dx * 0.32f, rightHand.y + dy * 0.32f)
    drawLine(
        color = barColor,
        start = leftTip,
        end = rightTip,
        strokeWidth = size.minDimension * 0.022f,
        cap = StrokeCap.Round
    )
    val plateH = size.minDimension * 0.14f
    val plateW = size.minDimension * 0.032f
    listOf(
        lerpOffset(leftHand, leftTip, 0.55f),
        lerpOffset(leftHand, leftTip, 0.80f),
        lerpOffset(rightHand, rightTip, 0.55f),
        lerpOffset(rightHand, rightTip, 0.80f)
    ).forEach { pos ->
        drawRoundRect(
            color = plateColor,
            topLeft = Offset(pos.x - plateW / 2f, pos.y - plateH / 2f),
            size = Size(plateW, plateH),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = accentRim,
            topLeft = Offset(pos.x - plateW / 2f, pos.y - plateH / 2f),
            size = Size(plateW, plateH),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 1.5f)
        )
    }
}

internal fun DrawScope.drawDumbbell(
    hand: Offset,
    barColor: Color,
    plateColor: Color,
    accentRim: Color,
    scale: Float = 1f
) {
    val r = size.minDimension * 0.036f * scale
    drawCircle(color = plateColor, radius = r, center = hand)
    drawCircle(color = accentRim, radius = r, center = hand, style = Stroke(width = 2f))
    drawCircle(color = barColor, radius = r * 0.38f, center = hand)
}

internal fun DrawScope.drawBench(
    left: Offset,
    right: Offset,
    floorY: Float,
    benchColor: Color,
    legColor: Color
) {
    drawLine(
        color = legColor,
        start = lerpOffset(left, right, 0.18f),
        end = Offset(lerpOffset(left, right, 0.18f).x, floorY),
        strokeWidth = size.minDimension * 0.025f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = legColor,
        start = lerpOffset(left, right, 0.82f),
        end = Offset(lerpOffset(left, right, 0.82f).x, floorY),
        strokeWidth = size.minDimension * 0.025f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = benchColor,
        start = left,
        end = right,
        strokeWidth = size.minDimension * 0.042f,
        cap = StrokeCap.Round
    )
}

internal fun DrawScope.drawMotionArrow(
    from: Offset,
    to: Offset,
    color: Color
) {
    drawLine(
        color = color.copy(alpha = 0.72f),
        start = from,
        end = to,
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
    val angle = atan2((to.y - from.y).toDouble(), (to.x - from.x).toDouble())
    val headLen = size.minDimension * 0.038f
    val p1 = Offset(
        (to.x - headLen * cos(angle - 0.5)).toFloat(),
        (to.y - headLen * sin(angle - 0.5)).toFloat()
    )
    val p2 = Offset(
        (to.x - headLen * cos(angle + 0.5)).toFloat(),
        (to.y - headLen * sin(angle + 0.5)).toFloat()
    )
    val path = Path().apply {
        moveTo(to.x, to.y)
        lineTo(p1.x, p1.y)
        moveTo(to.x, to.y)
        lineTo(p2.x, p2.y)
    }
    drawPath(path, color = color.copy(alpha = 0.85f), style = Stroke(width = 3f, cap = StrokeCap.Round))
}
