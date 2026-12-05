package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.ProgressStats
import com.example.ui.theme.MonoFontFamily
import ir.ehsannarmani.compose_charts.PieChart
import ir.ehsannarmani.compose_charts.models.Pie
import kotlin.math.roundToInt

@Composable
fun WeeklyGoalPieChartCard(
    programName: String,
    stats: ProgressStats,
    modifier: Modifier = Modifier
) {
    val completedSets = stats.weeklyCompletedSets.coerceAtLeast(0)
    val targetSets = stats.weeklyTargetSets.coerceAtLeast(1)
    val remainingSets = (targetSets - completedSets).coerceAtLeast(0)
    val percentInt = stats.weeklyGoalCompletionPercent.roundToInt().coerceIn(0, 100)

    val completedColor = MaterialTheme.colorScheme.primary
    val completedSelectedColor = MaterialTheme.colorScheme.secondary
    val remainingColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val remainingSelectedColor = MaterialTheme.colorScheme.outline

    var selectedSliceLabel by remember(completedSets, targetSets) {
        mutableStateOf<String?>(null)
    }

    val pieData = remember(
        completedSets,
        remainingSets,
        selectedSliceLabel,
        completedColor,
        completedSelectedColor,
        remainingColor,
        remainingSelectedColor
    ) {
        buildList {
            if (completedSets > 0) {
                add(
                    Pie(
                        label = "Completadas",
                        data = completedSets.toDouble(),
                        color = completedColor,
                        selectedColor = completedSelectedColor,
                        selected = selectedSliceLabel == "Completadas"
                    )
                )
            }
            if (remainingSets > 0 || completedSets == 0) {
                add(
                    Pie(
                        label = "Pendientes",
                        data = remainingSets.coerceAtLeast(1).toDouble(),
                        color = remainingColor,
                        selectedColor = remainingSelectedColor,
                        selected = selectedSliceLabel == "Pendientes"
                    )
                )
            }
        }
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                RoundedCornerShape(22.dp)
            )
            .testTag("weekly_goal_pie_chart_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.TrackChanges,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Meta Semanal de Hipertrofia",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = programName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    color = when {
                        percentInt >= 100 -> MaterialTheme.colorScheme.primaryContainer
                        percentInt >= 50 -> MaterialTheme.colorScheme.secondaryContainer
                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = when {
                            percentInt >= 100 -> "¡Cumplida!"
                            percentInt >= 50 -> "Buen ritmo"
                            percentInt > 0 -> "En progreso"
                            else -> "Sin iniciar"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            percentInt >= 100 -> MaterialTheme.colorScheme.primary
                            percentInt >= 50 -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Compose-Charts Donut PieChart with center percentage readout
                Box(
                    modifier = Modifier.size(146.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PieChart(
                        modifier = Modifier
                            .size(140.dp)
                            .testTag("weekly_goal_pie_chart"),
                        data = pieData,
                        onPieClick = { clickedPie ->
                            selectedSliceLabel = if (selectedSliceLabel == clickedPie.label) {
                                null
                            } else {
                                clickedPie.label
                            }
                        },
                        selectedScale = 1.08f,
                        scaleAnimEnterSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        colorAnimEnterSpec = tween(300),
                        colorAnimExitSpec = tween(300),
                        scaleAnimExitSpec = tween(300),
                        spaceDegreeAnimExitSpec = tween(300),
                        spaceDegree = if (pieData.size > 1) 4f else 0f,
                        selectedPaddingDegree = 3f,
                        style = Pie.Style.Stroke(width = 16.dp)
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$percentInt%",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("weekly_goal_percent_text")
                        )
                        Text(
                            text = "cumplido",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Legend & Weekly Targets Breakdown
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LegendMetricRow(
                        dotColor = completedColor,
                        label = "Series completadas",
                        value = "$completedSets / $targetSets",
                        highlighted = selectedSliceLabel == "Completadas"
                    )
                    LegendMetricRow(
                        dotColor = remainingColor,
                        label = "Series restantes",
                        value = "$remainingSets",
                        highlighted = selectedSliceLabel == "Pendientes"
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Sesiones semana",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${stats.weeklyCompletedSessions}/${stats.weeklyTargetSessions}",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendMetricRow(
    dotColor: androidx.compose.ui.graphics.Color,
    label: String,
    value: String,
    highlighted: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (highlighted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                else MaterialTheme.colorScheme.surfaceContainer
            )
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
