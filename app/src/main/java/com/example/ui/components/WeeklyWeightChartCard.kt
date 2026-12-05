package com.example.ui.components

import androidx.compose.animation.core.EaseInOutCubic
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.util.ExerciseWeeklyStats
import com.example.domain.util.ProgressiveOverloadAnalyzer
import com.example.ui.theme.MonoFontFamily
import ir.ehsannarmani.compose_charts.LineChart
import ir.ehsannarmani.compose_charts.models.AnimationMode
import ir.ehsannarmani.compose_charts.models.DotProperties
import ir.ehsannarmani.compose_charts.models.DrawStyle
import ir.ehsannarmani.compose_charts.models.GridProperties
import ir.ehsannarmani.compose_charts.models.HorizontalIndicatorProperties
import ir.ehsannarmani.compose_charts.models.LabelHelperProperties
import ir.ehsannarmani.compose_charts.models.LabelProperties
import ir.ehsannarmani.compose_charts.models.Line
import ir.ehsannarmani.compose_charts.models.PopupProperties

@Composable
fun WeeklyWeightChartCard(
    exerciseStats: ExerciseWeeklyStats,
    modifier: Modifier = Modifier
) {
    val points = exerciseStats.weeklyPoints
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val labelTextStyle = MaterialTheme.typography.labelSmall.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontFamily = MonoFontFamily
    )
    val popupContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)

    val chartLines = remember(points, primaryColor, secondaryColor) {
        if (points.size < 2) {
            emptyList()
        } else {
            listOf(
                Line(
                    label = "Máx semanal (kg)",
                    values = points.map { it.maxWeightKg.toDouble() },
                    color = SolidColor(primaryColor),
                    firstGradientFillColor = primaryColor.copy(alpha = 0.35f),
                    secondGradientFillColor = primaryColor.copy(alpha = 0.02f),
                    strokeAnimationSpec = tween(700, easing = EaseInOutCubic),
                    gradientAnimationDelay = 200,
                    drawStyle = DrawStyle.Stroke(width = 3.dp),
                    dotProperties = DotProperties(
                        enabled = true,
                        color = SolidColor(secondaryColor),
                        strokeWidth = 2.dp,
                        radius = 4.dp,
                        strokeColor = SolidColor(primaryColor)
                    )
                )
            )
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
            .testTag("weekly_weight_chart_card_${exerciseStats.exerciseId}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ShowChart,
                        contentDescription = null,
                        tint = primaryColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = exerciseStats.exerciseName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${exerciseStats.primaryMuscle.labelEs} · ${points.size} ${if (points.size == 1) "semana" else "semanas"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val gain = exerciseStats.overallGainKg
                val gainText = if (gain > 0.05f) {
                    "+${ProgressiveOverloadAnalyzer.formatKg(gain)} kg"
                } else if (gain < -0.05f) {
                    "${ProgressiveOverloadAnalyzer.formatKg(gain)} kg"
                } else {
                    "Base ${ProgressiveOverloadAnalyzer.formatKg(exerciseStats.latestWeightKg)} kg"
                }

                Surface(
                    color = if (gain > 0.05f) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = gainText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (gain > 0.05f) primaryColor
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (points.size >= 2) {
                val minVal = (points.minOf { it.maxWeightKg } - 5f).coerceAtLeast(0f).toDouble()
                val maxVal = (points.maxOf { it.maxWeightKg } + 5f).toDouble()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(horizontal = 12.dp, vertical = 14.dp)
                ) {
                    LineChart(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .testTag("compose_charts_weekly_line_${exerciseStats.exerciseId}"),
                        data = chartLines,
                        minValue = minVal,
                        maxValue = maxVal,
                        curvedEdges = true,
                        animationMode = AnimationMode.Together(delayBuilder = { it * 150L }),
                        gridProperties = GridProperties(
                            enabled = true,
                            xAxisProperties = GridProperties.AxisProperties(
                                enabled = true,
                                color = SolidColor(gridColor)
                            ),
                            yAxisProperties = GridProperties.AxisProperties(
                                enabled = false
                            )
                        ),
                        labelHelperProperties = LabelHelperProperties(
                            enabled = true,
                            textStyle = labelTextStyle
                        ),
                        indicatorProperties = HorizontalIndicatorProperties(
                            enabled = true,
                            textStyle = labelTextStyle,
                            contentBuilder = { value -> "${value.toInt()}kg" }
                        ),
                        labelProperties = LabelProperties(
                            enabled = true,
                            textStyle = labelTextStyle,
                            labels = points.map { it.weekLabel }
                        ),
                        popupProperties = PopupProperties(
                            enabled = true,
                            textStyle = labelTextStyle,
                            containerColor = popupContainerColor,
                            contentBuilder = { value ->
                                "${ProgressiveOverloadAnalyzer.formatKg(value.toFloat())} kg"
                            }
                        )
                    )
                }
            } else if (points.size == 1) {
                val single = points.first()
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Semana ${single.weekLabel} · ${ProgressiveOverloadAnalyzer.formatKg(single.maxWeightKg)} kg máx",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                            color = primaryColor
                        )
                        Text(
                            text = "Registra este ejercicio en otra semana para trazar la gráfica semanal de progreso.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // KPI Summary Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WeeklyKpiMini(
                    label = "Inicio",
                    value = "${ProgressiveOverloadAnalyzer.formatKg(exerciseStats.startWeightKg)} kg",
                    modifier = Modifier.weight(1f)
                )
                WeeklyKpiMini(
                    label = "Última sem.",
                    value = "${ProgressiveOverloadAnalyzer.formatKg(exerciseStats.latestWeightKg)} kg",
                    modifier = Modifier.weight(1f)
                )
                WeeklyKpiMini(
                    label = "Récord (PR)",
                    value = "${ProgressiveOverloadAnalyzer.formatKg(exerciseStats.allTimeMaxWeightKg)} kg",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun WeeklyKpiMini(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
