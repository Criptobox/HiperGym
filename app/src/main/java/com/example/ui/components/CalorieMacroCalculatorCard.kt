package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.model.CalculatorProfile
import com.example.domain.model.TrainingGoal
import com.example.domain.util.ActivityLevel
import com.example.domain.util.BiologicalSex
import com.example.domain.util.CalorieMacroCalculator
import com.example.domain.util.DecimalInputUtils
import com.example.domain.util.WeightUnitConverter
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay

@Composable
fun CalorieMacroCalculatorCard(
    goal: TrainingGoal,
    modifier: Modifier = Modifier,
    savedProfile: CalculatorProfile = CalculatorProfile(),
    prefsLoaded: Boolean = false,
    latestBodyWeightKg: Float? = null,
    onProfileChanged: (CalculatorProfile) -> Unit = {}
) {
    var expanded by rememberSaveable { mutableStateOf(true) }
    var hydrated by rememberSaveable { mutableStateOf(false) }
    var weightText by rememberSaveable { mutableStateOf(WeightUnitConverter.formatValue(savedProfile.weightKg)) }
    var heightText by rememberSaveable { mutableStateOf(savedProfile.heightCm.toInt().toString()) }
    var ageText by rememberSaveable { mutableStateOf(savedProfile.ageYears.toString()) }
    var sex by rememberSaveable {
        mutableStateOf(
            runCatching { BiologicalSex.valueOf(savedProfile.sexName) }.getOrDefault(BiologicalSex.MALE)
        )
    }
    var activity by rememberSaveable {
        mutableStateOf(
            runCatching { ActivityLevel.valueOf(savedProfile.activityName) }.getOrDefault(ActivityLevel.MODERATE)
        )
    }

    LaunchedEffect(prefsLoaded) {
        if (prefsLoaded && !hydrated) {
            weightText = WeightUnitConverter.formatValue(savedProfile.weightKg)
            heightText = savedProfile.heightCm.toInt().toString()
            ageText = savedProfile.ageYears.toString()
            sex = runCatching { BiologicalSex.valueOf(savedProfile.sexName) }
                .getOrDefault(BiologicalSex.MALE)
            activity = runCatching { ActivityLevel.valueOf(savedProfile.activityName) }
                .getOrDefault(ActivityLevel.MODERATE)
            hydrated = true
        }
    }

    val parsedWeight = DecimalInputUtils.parseDecimalOrNull(weightText) ?: savedProfile.weightKg
    val parsedHeight = DecimalInputUtils.parseDecimalOrNull(heightText) ?: savedProfile.heightCm
    val parsedAge = ageText.toIntOrNull() ?: savedProfile.ageYears

    LaunchedEffect(weightText, heightText, ageText, sex, activity, hydrated) {
        if (!hydrated) return@LaunchedEffect
        val w = DecimalInputUtils.parseDecimalOrNull(weightText) ?: return@LaunchedEffect
        val h = DecimalInputUtils.parseDecimalOrNull(heightText) ?: return@LaunchedEffect
        val a = ageText.toIntOrNull() ?: return@LaunchedEffect
        if (w !in 25f..300f || h !in 100f..240f || a !in 12..99) return@LaunchedEffect
        delay(400L)
        onProfileChanged(
            CalculatorProfile(
                weightKg = w,
                heightCm = h,
                ageYears = a,
                sexName = sex.name,
                activityName = activity.name
            )
        )
    }

    val result = remember(parsedWeight, parsedHeight, parsedAge, sex, activity, goal) {
        CalorieMacroCalculator.calculate(
            weightKg = parsedWeight,
            heightCm = parsedHeight,
            ageYears = parsedAge,
            sex = sex,
            activity = activity,
            goal = goal
        )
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
            .testTag("calorie_macro_calculator_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Calculate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Calculadora de Calorías y Macros",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${result.targetCaloriesKcal} kcal/día · ${goal.shortLabel}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Contraer calculadora" else "Expandir calculadora",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Sex selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BiologicalSex.entries.forEach { option ->
                            FilterChip(
                                selected = sex == option,
                                onClick = { sex = option },
                                label = { Text(option.labelEs) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("calc_sex_${option.name.lowercase()}")
                            )
                        }
                    }

                    // Weight, Height, Age inputs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { raw ->
                                weightText = DecimalInputUtils.sanitizeDecimalInput(raw, maxLength = 5)
                            },
                            label = { Text("Peso (kg)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("calc_weight_input")
                        )
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { raw ->
                                heightText = raw.filter { it.isDigit() }.take(3)
                            },
                            label = { Text("Altura (cm)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("calc_height_input")
                        )
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { raw ->
                                ageText = raw.filter { it.isDigit() }.take(2)
                            },
                            label = { Text("Edad") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(0.85f)
                                .testTag("calc_age_input")
                        )
                    }

                    if (latestBodyWeightKg != null && kotlin.math.abs(parsedWeight - latestBodyWeightKg) >= 0.1f) {
                        val formattedLatest = WeightUnitConverter.formatValue(latestBodyWeightKg)
                        Surface(
                            onClick = { weightText = formattedLatest },
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("calc_sync_latest_weight_chip")
                        ) {
                            Text(
                                text = "Usar mi último pesaje: $formattedLatest kg",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Activity level chips
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Frecuencia de entreno",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ActivityLevel.entries.forEach { level ->
                                FilterChip(
                                    selected = activity == level,
                                    onClick = { activity = level },
                                    label = { Text(level.shortLabel) },
                                    modifier = Modifier.testTag("calc_activity_${level.name.lowercase()}")
                                )
                            }
                        }
                    }

                    // Result Summary Box
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Meta diaria (${goal.shortLabel})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${result.targetCaloriesKcal} kcal",
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.testTag("calc_target_calories")
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    val deltaPrefix = if (result.calorieDeltaKcal > 0) "+" else ""
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = "$deltaPrefix${result.calorieDeltaKcal} kcal vs TDEE",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "TMB ${result.bmrKcal} · Mant. ${result.maintenanceTdeeKcal}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Proportional Stacked Macro Bar
                            val pWeight = result.proteinPercent.coerceAtLeast(1).toFloat()
                            val cWeight = result.carbsPercent.coerceAtLeast(1).toFloat()
                            val fWeight = result.fatPercent.coerceAtLeast(1).toFloat()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(50)),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(pWeight)
                                        .fillMaxHeight()
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(cWeight)
                                        .fillMaxHeight()
                                        .background(MaterialTheme.colorScheme.secondary)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(fWeight)
                                        .fillMaxHeight()
                                        .background(MaterialTheme.colorScheme.tertiary)
                                )
                            }

                            // 3 Macro Target Columns
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MacroMetricPill(
                                    title = "Proteína",
                                    grams = result.proteinGrams,
                                    percent = result.proteinPercent,
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                                MacroMetricPill(
                                    title = "Carbos",
                                    grams = result.carbsGrams,
                                    percent = result.carbsPercent,
                                    accentColor = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.weight(1f)
                                )
                                MacroMetricPill(
                                    title = "Grasas",
                                    grams = result.fatGrams,
                                    percent = result.fatPercent,
                                    accentColor = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Text(
                                text = "Referencia práctica: ~${result.proteinGrams} g de proteína equivalen aprox. a ${
                                    (result.proteinGrams / 35).coerceAtLeast(2)
                                } raciones repartidas entre huevos, pollo, picadillo o frijoles con arroz.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroMetricPill(
    title: String,
    grams: Int,
    percent: Int,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${grams} g",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = accentColor
            )
        }
    }
}
