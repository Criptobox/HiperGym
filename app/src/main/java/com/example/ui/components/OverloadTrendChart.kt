package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.domain.util.ExerciseSessionRecord
import com.example.domain.util.ProgressiveOverloadAnalyzer
import com.example.ui.theme.MonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OverloadTrendChart(
    sessionsNewestFirst: List<ExerciseSessionRecord>,
    modifier: Modifier = Modifier
) {
    val chronological = sessionsNewestFirst.reversed()
    if (chronological.isEmpty()) return

    val lineColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val formatter = SimpleDateFormat("dd/MM", Locale("es", "ES"))

    val weights = chronological.map { it.topWeightKg }
    val minWeight = (weights.minOrNull() ?: 0f)
    val maxWeight = (weights.maxOrNull() ?: 0f)
    val range = (maxWeight - minWeight).let { if (it < 1f) 10f else it }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(surfaceColor)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Evolución de carga máxima (kg)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${ProgressiveOverloadAnalyzer.formatKg(minWeight)} → ${ProgressiveOverloadAnalyzer.formatKg(maxWeight)} kg",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                color = lineColor
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
        ) {
            val leftPad = 14f
            val rightPad = 14f
            val topPad = 14f
            val bottomPad = 14f
            val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
            val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            // Horizontal guide lines
            listOf(0f, 0.5f, 1f).forEach { fraction ->
                val y = topPad + fraction * chartH
                drawLine(
                    color = gridColor,
                    start = Offset(leftPad, y),
                    end = Offset(size.width - rightPad, y),
                    strokeWidth = 1.5f
                )
            }

            val points = chronological.mapIndexed { idx, record ->
                val x = if (chronological.size == 1) {
                    leftPad + chartW / 2f
                } else {
                    leftPad + (idx.toFloat() / (chronological.size - 1).toFloat()) * chartW
                }
                val normY = if (maxWeight - minWeight < 0.05f) {
                    0.5f
                } else {
                    (record.topWeightKg - minWeight) / range
                }
                val y = topPad + chartH - (normY * chartH)
                Offset(x, y)
            }

            if (points.size >= 2) {
                val fillPath = Path().apply {
                    moveTo(points.first().x, topPad + chartH)
                    points.forEach { pt -> lineTo(pt.x, pt.y) }
                    lineTo(points.last().x, topPad + chartH)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lineColor.copy(alpha = 0.28f),
                            lineColor.copy(alpha = 0.02f)
                        ),
                        startY = topPad,
                        endY = topPad + chartH
                    )
                )

                val strokePath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    points.drop(1).forEach { pt -> lineTo(pt.x, pt.y) }
                }
                drawPath(
                    path = strokePath,
                    color = lineColor,
                    style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            points.forEachIndexed { idx, pt ->
                val isLast = idx == points.lastIndex
                drawCircle(
                    color = if (isLast) secondaryColor else lineColor,
                    radius = if (isLast) 9f else 6f,
                    center = pt
                )
                drawCircle(
                    color = surfaceColor,
                    radius = if (isLast) 4f else 2.5f,
                    center = pt
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val firstDate = formatter.format(Date(chronological.first().completedAtMillis))
            val lastDate = formatter.format(Date(chronological.last().completedAtMillis))
            Text(
                text = firstDate,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (chronological.size > 1) {
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = lastDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
