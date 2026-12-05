package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.model.BodyWeightEntry
import com.example.domain.model.TrainingGoal
import com.example.notifications.ReminderNotificationHelper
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val dayOptions = listOf(
    Calendar.SUNDAY to "Dom",
    Calendar.MONDAY to "Lun",
    Calendar.WEDNESDAY to "Mié",
    Calendar.SATURDAY to "Sáb"
)

private val hourOptions = listOf(7, 8, 9, 19)

@Composable
fun BodyWeightTrackerCard(
    entries: List<BodyWeightEntry>,
    selectedGoal: TrainingGoal,
    reminderEnabled: Boolean,
    reminderDayOfWeek: Int,
    reminderHour: Int,
    onAddBodyWeight: (Float, String) -> Unit,
    onDeleteBodyWeight: (Long) -> Unit,
    onUpdateWeeklyReminder: (Boolean, Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var weightInput by rememberSaveable { mutableStateOf("") }
    var noteInput by rememberSaveable { mutableStateOf("") }
    var inputError by rememberSaveable { mutableStateOf<String?>(null) }
    var notificationFeedback by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingAction?.invoke()
            notificationFeedback = "Permiso concedido y recordatorio activado."
        } else {
            notificationFeedback = "Activa el permiso de notificaciones en Ajustes para recibir avisos."
        }
        pendingAction = null
    }

    fun runWithNotificationPermission(action: () -> Unit) {
        if (ReminderNotificationHelper.hasNotificationPermission(context)) {
            action()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingAction = action
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    val sortedAsc = remember(entries) {
        entries.sortedBy { it.recordedAtMillis }.takeLast(12)
    }
    val latest = entries.firstOrNull()
    val oldest = sortedAsc.firstOrNull()
    val daysSinceLastWeighIn = latest?.let {
        ((System.currentTimeMillis() - it.recordedAtMillis) / (24L * 60L * 60L * 1000L)).toInt()
            .coerceAtLeast(0)
    }
    val needsWeeklyWeighIn = latest == null || (daysSinceLastWeighIn ?: 0) >= 7

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val labelTextStyle = MaterialTheme.typography.labelSmall.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontFamily = MonoFontFamily
    )
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val popupContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest

    val shortDateFormat = remember { SimpleDateFormat("dd/MM", Locale("es", "ES")) }
    val fullDateFormat = remember { SimpleDateFormat("dd MMM yyyy · HH:mm", Locale("es", "ES")) }

    val chartLines = remember(sortedAsc, secondaryColor, primaryColor) {
        if (sortedAsc.size < 2) {
            emptyList()
        } else {
            listOf(
                Line(
                    label = "Peso corporal (kg)",
                    values = sortedAsc.map { it.weightKg.toDouble() },
                    color = SolidColor(secondaryColor),
                    firstGradientFillColor = secondaryColor.copy(alpha = 0.32f),
                    secondGradientFillColor = secondaryColor.copy(alpha = 0.02f),
                    strokeAnimationSpec = tween(700, easing = EaseInOutCubic),
                    gradientAnimationDelay = 200,
                    drawStyle = DrawStyle.Stroke(width = 3.dp),
                    dotProperties = DotProperties(
                        enabled = true,
                        color = SolidColor(primaryColor),
                        strokeWidth = 2.dp,
                        radius = 4.dp,
                        strokeColor = SolidColor(secondaryColor)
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
            .testTag("body_weight_tracker_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + Weekly Status Badge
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
                        imageVector = Icons.Rounded.MonitorWeight,
                        contentDescription = null,
                        tint = primaryColor
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Control de Peso Corporal",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (latest == null) {
                                "Registra tu peso semanal en ayunas"
                            } else {
                                "Último: ${formatBodyKg(latest.weightKg)} kg"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    color = if (needsWeeklyWeighIn) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    val statusText = when {
                        latest == null -> "Primer pesaje"
                        needsWeeklyWeighIn -> "Toca pesarte"
                        daysSinceLastWeighIn == 0 -> "Pesado hoy"
                        else -> "Hace $daysSinceLastWeighIn d"
                    }
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (needsWeeklyWeighIn) primaryColor else secondaryColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Input Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = {
                        weightInput = it
                        inputError = null
                    },
                    label = { Text("Peso (kg)") },
                    placeholder = { Text("74.5") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = inputError != null,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("body_weight_input")
                )

                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("Nota (opcional)") },
                    placeholder = { Text("En ayunas") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("body_weight_note_input")
                )
            }

            if (inputError != null) {
                Text(
                    text = inputError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val parsed = weightInput.trim().replace(',', '.').toFloatOrNull()
                    if (parsed == null || parsed !in 25f..300f) {
                        inputError = "Ingresa un peso válido entre 25 y 300 kg."
                    } else {
                        onAddBodyWeight(parsed, noteInput)
                        weightInput = ""
                        noteInput = ""
                        inputError = null
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_body_weight_button")
            ) {
                Text("Registrar peso actual")
            }

            // KPI Summary Strip
            if (latest != null && oldest != null) {
                val delta = latest.weightKg - oldest.weightKg
                val deltaText = when {
                    delta > 0.05f -> "+${formatBodyKg(delta)} kg"
                    delta < -0.05f -> "${formatBodyKg(delta)} kg"
                    else -> "0.0 kg"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BodyWeightMiniStat(
                        label = "Inicio",
                        value = "${formatBodyKg(oldest.weightKg)} kg",
                        modifier = Modifier.weight(1f)
                    )
                    BodyWeightMiniStat(
                        label = "Actual",
                        value = "${formatBodyKg(latest.weightKg)} kg",
                        modifier = Modifier.weight(1f)
                    )
                    BodyWeightMiniStat(
                        label = "Cambio",
                        value = deltaText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Progress LineChart (Compose-Charts)
            if (sortedAsc.size >= 2) {
                val minVal = (sortedAsc.minOf { it.weightKg } - 2f).coerceAtLeast(20f).toDouble()
                val maxVal = (sortedAsc.maxOf { it.weightKg } + 2f).toDouble()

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
                            .height(175.dp)
                            .testTag("body_weight_line_chart"),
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
                            yAxisProperties = GridProperties.AxisProperties(enabled = false)
                        ),
                        labelHelperProperties = LabelHelperProperties(
                            enabled = true,
                            textStyle = labelTextStyle
                        ),
                        indicatorProperties = HorizontalIndicatorProperties(
                            enabled = true,
                            textStyle = labelTextStyle,
                            contentBuilder = { value -> "${formatBodyKg(value.toFloat())}kg" }
                        ),
                        labelProperties = LabelProperties(
                            enabled = true,
                            textStyle = labelTextStyle,
                            labels = sortedAsc.map { shortDateFormat.format(Date(it.recordedAtMillis)) }
                        ),
                        popupProperties = PopupProperties(
                            enabled = true,
                            textStyle = labelTextStyle,
                            containerColor = popupContainerColor,
                            contentBuilder = { value -> "${formatBodyKg(value.toFloat())} kg" }
                        )
                    )
                }
            } else if (sortedAsc.size == 1) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Agrega otro pesaje la próxima semana para visualizar tu curva de peso corporal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Weekly Weigh-In Notification Controls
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Recordatorio semanal de pesaje",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Notificación semanal para anotar tu peso",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = reminderEnabled,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    runWithNotificationPermission {
                                        onUpdateWeeklyReminder(true, reminderDayOfWeek, reminderHour)
                                    }
                                } else {
                                    onUpdateWeeklyReminder(false, reminderDayOfWeek, reminderHour)
                                }
                            },
                            modifier = Modifier.testTag("weekly_weight_reminder_switch")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        dayOptions.forEach { (dayConst, label) ->
                            FilterChip(
                                selected = reminderDayOfWeek == dayConst,
                                onClick = {
                                    onUpdateWeeklyReminder(reminderEnabled, dayConst, reminderHour)
                                },
                                label = { Text(label) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        hourOptions.forEach { hour ->
                            FilterChip(
                                selected = reminderHour == hour,
                                onClick = {
                                    onUpdateWeeklyReminder(reminderEnabled, reminderDayOfWeek, hour)
                                },
                                label = { Text(String.format("%02d:00", hour)) }
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            runWithNotificationPermission {
                                ReminderNotificationHelper.showWeeklyWeightNotification(
                                    context = context,
                                    goal = selectedGoal
                                )
                                notificationFeedback = "Notificación de pesaje enviada."
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("test_weekly_weight_notification_button")
                    ) {
                        Text("Probar aviso de pesaje ahora")
                    }

                    if (notificationFeedback != null) {
                        Text(
                            text = notificationFeedback.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = primaryColor
                        )
                    }
                }
            }

            // Recent Weigh-ins History
            if (entries.isNotEmpty()) {
                Text(
                    text = "Últimos registros",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    entries.take(5).forEach { entry ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${formatBodyKg(entry.weightKg)} kg",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val dateText = fullDateFormat.format(Date(entry.recordedAtMillis))
                                    val subtitle = if (entry.note.isNotBlank()) {
                                        "$dateText · ${entry.note}"
                                    } else {
                                        dateText
                                    }
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteBodyWeight(entry.id) },
                                    modifier = Modifier.testTag("delete_body_weight_${entry.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Eliminar registro de peso",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BodyWeightMiniStat(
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

private fun formatBodyKg(weight: Float): String {
    return if (weight % 1f == 0f) weight.toInt().toString() else String.format("%.1f", weight)
}
