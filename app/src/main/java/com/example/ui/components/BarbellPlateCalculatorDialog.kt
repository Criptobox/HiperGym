package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.model.WeightUnit
import com.example.domain.util.DecimalInputUtils
import com.example.domain.util.PlateCount
import com.example.domain.util.WeightUnitConverter
import com.example.ui.theme.MonoFontFamily

@Composable
fun BarbellPlateCalculatorDialog(
    initialWeightDisplay: Float,
    unit: WeightUnit,
    exerciseName: String,
    onDismiss: () -> Unit
) {
    val barOptions = remember(unit) { WeightUnitConverter.defaultBarWeights(unit) }
    var barWeight by remember(unit) { mutableFloatStateOf(barOptions.first()) }
    var targetText by remember(initialWeightDisplay, unit) {
        val fallback = if (initialWeightDisplay > 0f) initialWeightDisplay else barOptions.first() * 2f
        mutableStateOf(WeightUnitConverter.formatValue(fallback))
    }

    val targetValue = DecimalInputUtils.parseDecimalOrNull(targetText) ?: 0f
    val platePlan = remember(targetValue, barWeight, unit) {
        WeightUnitConverter.calculateBarbellPlates(
            targetTotal = targetValue,
            barWeight = barWeight,
            unit = unit
        )
    }
    val warmupSets = remember(targetValue, barWeight, unit) {
        WeightUnitConverter.calculateWarmupRamp(
            workingWeight = targetValue,
            barWeight = barWeight,
            unit = unit
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Calculate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Discos y Calentamiento")
                Text(
                    text = exerciseName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { raw ->
                        targetText = DecimalInputUtils.sanitizeDecimalInput(raw, maxLength = 6)
                    },
                    label = { Text("Peso objetivo total (${unit.symbol})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Peso de la barra",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        barOptions.forEach { option ->
                            FilterChip(
                                selected = barWeight == option,
                                onClick = { barWeight = option },
                                label = {
                                    Text("${WeightUnitConverter.formatValue(option)} ${unit.symbol}")
                                }
                            )
                        }
                        FilterChip(
                            selected = barWeight == 0f,
                            onClick = { barWeight = 0f },
                            label = { Text("Sin barra") }
                        )
                    }
                }

                // Visual one-side barbell preview
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.FitnessCenter,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Discos por lado",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "Total: ${WeightUnitConverter.formatValue(platePlan.achievedTotal)} ${unit.symbol}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        BarbellSideVisual(
                            platesPerSide = platePlan.platesPerSide,
                            unit = unit
                        )

                        if (platePlan.platesPerSide.isEmpty()) {
                            Text(
                                text = if (targetValue <= barWeight) {
                                    "Solo barra (${WeightUnitConverter.formatValue(barWeight)} ${unit.symbol}). No necesitas discos."
                                } else {
                                    "Peso insuficiente para el disco más pequeño disponible."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = platePlan.platesPerSide.joinToString("  +  ") {
                                    "${it.countPerSide}×${WeightUnitConverter.formatValue(it.plateWeight)}${unit.symbol}"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (platePlan.remainderPerSide >= 0.05f) {
                                Text(
                                    text = "Nota: faltan ~${WeightUnitConverter.formatValue(platePlan.remainderPerSide * 2f)} ${unit.symbol} totales para el peso exacto.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }

                // Warm-up Ramp Section
                if (warmupSets.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Series de aproximación sugeridas",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            warmupSets.forEach { step ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainer)
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${step.label} (${step.percent}%)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${WeightUnitConverter.formatValue(step.weight)} ${unit.symbol} × ${step.reps} · ${step.restSeconds}s",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

@Composable
private fun BarbellSideVisual(
    platesPerSide: List<PlateCount>,
    unit: WeightUnit
) {
    val expanded = remember(platesPerSide) {
        platesPerSide.flatMap { pc -> List(pc.countPerSide.coerceAtMost(6)) { pc.plateWeight } }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Shaft
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(8.dp)
                .background(Color(0xFF94A3B8), RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
        )
        // Collar
        Box(
            modifier = Modifier
                .width(8.dp)
                .height(22.dp)
                .background(Color(0xFF64748B), RoundedCornerShape(2.dp))
        )
        if (expanded.isEmpty()) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(10.dp)
                    .background(Color(0xFFCBD5E1), RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
            )
        } else {
            expanded.forEach { weight ->
                Spacer(modifier = Modifier.width(2.dp))
                val (heightDp, color) = plateVisualStyle(weight, unit)
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(heightDp.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(color)
                        .border(1.dp, Color.Black.copy(alpha = 0.25f), RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = WeightUnitConverter.formatValue(weight).take(2),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = Modifier.width(2.dp))
            // Sleeve tip
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(10.dp)
                    .background(Color(0xFFCBD5E1), RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
            )
        }
    }
}

private fun plateVisualStyle(weight: Float, unit: WeightUnit): Pair<Int, Color> {
    val kgApprox = WeightUnitConverter.toKg(weight, unit)
    return when {
        kgApprox >= 24f -> 58 to Color(0xFFDC2626) // Red
        kgApprox >= 19f -> 56 to Color(0xFF2563EB) // Blue
        kgApprox >= 14f -> 50 to Color(0xFFCA8A04) // Yellow/Gold
        kgApprox >= 9f -> 44 to Color(0xFF16A34A)  // Green
        kgApprox >= 4.5f -> 36 to Color(0xFF475569) // Slate
        kgApprox >= 2f -> 30 to Color(0xFF7C3AED)   // Purple
        else -> 24 to Color(0xFF0EA5E9)             // Cyan
    }
}
