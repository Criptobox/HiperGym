package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.CalculatorProfile
import com.example.domain.model.TrainingGoal
import com.example.domain.util.CubanGoldenTip
import com.example.domain.util.CubanMealSlot
import com.example.domain.util.CubanNutritionGuide
import com.example.domain.util.MealTimeOverridesCodec
import com.example.notifications.ReminderNotificationHelper
import com.example.ui.MainUiState
import com.example.ui.components.CalorieMacroCalculatorCard
import com.example.ui.components.CubanProteinEquivalentsCard
import com.example.ui.components.DailyHabitChecklistCard
import com.example.ui.theme.MonoFontFamily
import java.util.Locale

@Composable
fun NutritionScreen(
    uiState: MainUiState,
    onSelectGoal: (TrainingGoal) -> Unit,
    onToggleMealNotifications: (Boolean) -> Unit,
    onAdjustWater: (Int) -> Unit,
    onToggleCreatine: () -> Unit,
    onToggleProtein: () -> Unit,
    onGoToRoutines: () -> Unit,
    modifier: Modifier = Modifier,
    onSaveCalculatorProfile: (CalculatorProfile) -> Unit = {},
    onUpdateMealTime: (TrainingGoal, Int, Int, Int) -> Unit = { _, _, _, _ -> },
    onResetMealTimes: (TrainingGoal) -> Unit = {}
) {
    val plan = remember(uiState.selectedGoal) {
        CubanNutritionGuide.getPlanForGoal(uiState.selectedGoal)
    }
    val effectiveSlots = remember(plan, uiState.selectedGoal, uiState.mealTimeOverrides) {
        CubanNutritionGuide.applyTimeOverrides(
            goal = uiState.selectedGoal,
            slots = plan.mealSlots,
            overrides = uiState.mealTimeOverrides
        )
    }
    val hasCustomTimesForGoal = remember(uiState.selectedGoal, uiState.mealTimeOverrides) {
        val prefix = "${uiState.selectedGoal.name}_"
        uiState.mealTimeOverrides.keys.any { it.startsWith(prefix) }
    }
    var editingSlot by remember { mutableStateOf<Pair<Int, CubanMealSlot>?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .testTag("nutrition_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Comidas y Horarios",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Plan práctico adaptado a alimentos reales de Cuba según tu objetivo",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Goal Switcher
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrainingGoal.entries.forEach { goal ->
                        val selected = uiState.selectedGoal == goal
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectGoal(goal) },
                            label = { Text(goal.shortLabel) },
                            modifier = Modifier.testTag("nutrition_goal_chip_${goal.name.lowercase()}")
                        )
                    }
                }
            }

            // Meal Timing Notifications Card
            item {
                MealNotificationsCard(
                    enabled = uiState.mealNotificationsEnabled,
                    mealSlots = effectiveSlots,
                    onToggle = onToggleMealNotifications
                )
            }

            // Daily Hydration, Creatine & Protein Habit Checklist
            item {
                DailyHabitChecklistCard(
                    habit = uiState.todayHabit,
                    onAdjustWater = onAdjustWater,
                    onToggleCreatine = onToggleCreatine,
                    onToggleProtein = onToggleProtein
                )
            }

            // Daily Calorie & Macronutrient Calculator Tool (persisted in Room + sync latest body weight)
            item {
                CalorieMacroCalculatorCard(
                    goal = uiState.selectedGoal,
                    savedProfile = uiState.calculatorProfile,
                    prefsLoaded = uiState.prefsLoaded,
                    latestBodyWeightKg = uiState.bodyWeights.firstOrNull()?.weightKg,
                    onProfileChanged = onSaveCalculatorProfile
                )
            }

            // Cuban real-world protein equivalents card
            item {
                CubanProteinEquivalentsCard()
            }

            // Summary Strategy Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                            RoundedCornerShape(22.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Restaurant,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = plan.goal.titleEs,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = plan.calorieSummary,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NutritionTargetBadge(
                                icon = Icons.Rounded.FitnessCenter,
                                text = plan.proteinPerKg,
                                modifier = Modifier.weight(1f)
                            )
                            NutritionTargetBadge(
                                icon = Icons.Rounded.WaterDrop,
                                text = plan.hydrationLabel,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = plan.timingRule,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Meal Schedule Section Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Horarios recomendados",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (hasCustomTimesForGoal) {
                                IconButton(
                                    onClick = { onResetMealTimes(uiState.selectedGoal) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RestartAlt,
                                        contentDescription = "Restablecer horarios",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = plan.mealsPerDayLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "Toca cualquier hora para ajustarla a tu rutina diaria y notificaciones",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            itemsIndexed(effectiveSlots) { idx, slot ->
                val isCustomized = uiState.mealTimeOverrides.containsKey(
                    MealTimeOverridesCodec.keyFor(uiState.selectedGoal, idx)
                )
                MealScheduleCard(
                    slot = slot,
                    isCustomized = isCustomized,
                    onEditTime = { editingSlot = idx to slot }
                )
            }

            // Practical Tips with Cuban Foods
            item {
                Text(
                    text = "Claves prácticas para Cuba",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(plan.goldenTips) { tip ->
                GoldenNutritionTipCard(tip = tip)
            }

            item {
                OutlinedButton(
                    onClick = onGoToRoutines,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Ver rutinas recomendadas para ${plan.goal.shortLabel}")
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    editingSlot?.let { (slotIndex, slot) ->
        MealTimeEditDialog(
            mealName = slot.mealName,
            initialHour24 = slot.hour24,
            initialMinute = slot.minute,
            onDismiss = { editingSlot = null },
            onConfirm = { h, m ->
                onUpdateMealTime(uiState.selectedGoal, slotIndex, h, m)
                editingSlot = null
            }
        )
    }
}

@Composable
private fun NutritionTargetBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun MealScheduleCard(
    slot: CubanMealSlot,
    isCustomized: Boolean = false,
    onEditTime: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                RoundedCornerShape(20.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = slot.mealName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    onClick = onEditTime,
                    color = if (isCustomized) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isCustomized) Icons.Rounded.Edit else Icons.Rounded.AccessTime,
                            contentDescription = "Cambiar hora",
                            tint = if (isCustomized) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = slot.timeWindow,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isCustomized) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                slot.foods.forEach { food ->
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = food,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = slot.portionNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun MealTimeEditDialog(
    mealName: String,
    initialHour24: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    var hour by remember { mutableIntStateOf(initialHour24.coerceIn(0, 23)) }
    var minute by remember { mutableIntStateOf(initialMinute.coerceIn(0, 59)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.AccessTime,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("Hora: $mealName") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = MealTimeOverridesCodec.formatClock12h(hour, minute),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Hora (0-23)", style = MaterialTheme.typography.labelLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { hour = (hour + 23) % 24 }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Restar hora")
                        }
                        Text(
                            text = String.format(Locale.US, "%02d", hour),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily)
                        )
                        IconButton(onClick = { hour = (hour + 1) % 24 }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Sumar hora")
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Minutos (±15)", style = MaterialTheme.typography.labelLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { minute = (minute + 45) % 60 }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Restar minutos")
                        }
                        Text(
                            text = String.format(Locale.US, "%02d", minute),
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily)
                        )
                        IconButton(onClick = { minute = (minute + 15) % 60 }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Sumar minutos")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(hour, minute) }) {
                Text("Guardar hora")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun GoldenNutritionTipCard(tip: CubanGoldenTip) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tip.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = tip.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MealNotificationsCard(
    enabled: Boolean,
    mealSlots: List<CubanMealSlot>,
    onToggle: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var feedbackText by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingAction?.invoke()
            feedbackText = "Notificaciones de comida activadas."
        } else {
            feedbackText = "Concede permiso de notificaciones para recibir avisos en tus horas de comida."
        }
        pendingAction = null
    }

    fun runWithPermission(action: () -> Unit) {
        if (ReminderNotificationHelper.hasNotificationPermission(context)) {
            action()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingAction = action
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f),
                RoundedCornerShape(20.dp)
            )
            .testTag("meal_notifications_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Alertas en horarios de comida",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Avisa diariamente a la hora de cada comida de tu objetivo",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Switch(
                    checked = enabled,
                    onCheckedChange = { checked ->
                        if (checked) {
                            runWithPermission { onToggle(true) }
                        } else {
                            onToggle(false)
                        }
                    },
                    modifier = Modifier.testTag("meal_notifications_switch")
                )
            }

            val scheduleSummary = mealSlots.joinToString(" · ") {
                String.format("%02d:%02d", it.hour24, it.minute)
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Horas programadas: $scheduleSummary",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            OutlinedButton(
                onClick = {
                    val sampleSlot = mealSlots.firstOrNull()
                    if (sampleSlot != null) {
                        runWithPermission {
                            ReminderNotificationHelper.showMealTimingNotification(
                                context = context,
                                slotIndex = 0,
                                mealName = sampleSlot.mealName,
                                timeWindow = sampleSlot.timeWindow,
                                foodSuggestion = sampleSlot.foods.take(2).joinToString(" · ")
                            )
                            feedbackText = "Aviso de comida de prueba enviado."
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("test_meal_notification_button")
            ) {
                Text("Probar aviso de comida")
            }

            if (feedbackText != null) {
                Text(
                    text = feedbackText.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
