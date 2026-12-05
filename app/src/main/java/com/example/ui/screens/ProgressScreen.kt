package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.MuscleGroup
import com.example.domain.model.WeightUnit
import com.example.domain.model.WorkoutLog
import com.example.domain.util.WeightUnitConverter
import com.example.ui.MainUiState
import com.example.ui.components.AppUpdateCard
import com.example.ui.components.BodyMeasurementsCard
import com.example.ui.components.BodyWeightTrackerCard
import com.example.ui.components.LocalBackupCard
import com.example.ui.components.WeeklyGoalPieChartCard
import com.example.ui.components.WeeklyWeightChartCard
import com.example.ui.components.WorkoutConsistencyCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgressScreen(
    uiState: MainUiState,
    onDeleteLog: (Long) -> Unit,
    onToggleVibration: () -> Unit,
    onAddBodyWeight: (Float, String) -> Unit,
    onDeleteBodyWeight: (Long) -> Unit,
    onUpdateWeeklyWeightReminder: (Boolean, Int, Int) -> Unit,
    onAddBodyMeasurement: (Float?, Float?, Float?) -> Unit,
    onDeleteBodyMeasurement: (Long) -> Unit,
    onBuildBackupJson: suspend () -> String,
    onBackupExportSuccess: () -> Unit,
    onImportBackupJson: (String) -> Unit,
    onDismissBackupStatus: () -> Unit,
    onCheckForUpdate: (String) -> Unit,
    onGoToRoutines: () -> Unit,
    onOpenHistory: () -> Unit = {},
    onOpenStats: () -> Unit = {},
    modifier: Modifier = Modifier,
    onSetWeightUnit: (WeightUnit) -> Unit = {},
    onToggleKeepScreenOn: () -> Unit = {},
    onBuildHistoryCsv: (() -> String)? = null,
    onCsvExportSuccess: () -> Unit = {}
) {
    val stats = uiState.progressStats
    val unit = uiState.weightUnit
    var pendingDeleteLogId by remember { mutableStateOf<Long?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Tu Progreso Local",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Guardado directamente en tu dispositivo · Sin login",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // KPI Summary Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatKpiCard(
                        title = "Sesiones",
                        value = "${stats.totalWorkouts}",
                        icon = Icons.Rounded.FitnessCenter,
                        modifier = Modifier.weight(1f)
                    )
                    val totalVolDisplay = WeightUnitConverter.fromKg(stats.totalVolumeKg, unit).toInt()
                    StatKpiCard(
                        title = "Volumen",
                        value = "$totalVolDisplay ${unit.symbol}",
                        icon = Icons.Rounded.LocalFireDepartment,
                        modifier = Modifier.weight(1f)
                    )
                    StatKpiCard(
                        title = "Series",
                        value = "${stats.totalSets}",
                        icon = Icons.Rounded.EmojiEvents,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Weekly Goal Compliance Circular Chart (Compose-Charts)
            item {
                WeeklyGoalPieChartCard(
                    programName = uiState.selectedProgram?.name ?: "Rutina activa",
                    stats = stats
                )
            }

            // 12-week Consistency Heatmap & Weekly Streak
            item {
                WorkoutConsistencyCard(summary = uiState.consistencySummary)
            }

            // Body Weight Tracker & Weekly Weigh-in Notification
            item {
                BodyWeightTrackerCard(
                    entries = uiState.bodyWeights,
                    selectedGoal = uiState.selectedGoal,
                    reminderEnabled = uiState.weeklyWeightReminderEnabled,
                    reminderDayOfWeek = uiState.weightReminderDayOfWeek,
                    reminderHour = uiState.weightReminderHour,
                    onAddBodyWeight = onAddBodyWeight,
                    onDeleteBodyWeight = onDeleteBodyWeight,
                    onUpdateWeeklyReminder = onUpdateWeeklyWeightReminder
                )
            }

            // Body Measurements (Waist / Arm / Chest)
            item {
                BodyMeasurementsCard(
                    entries = uiState.bodyMeasurements,
                    onAddMeasurement = onAddBodyMeasurement,
                    onDeleteMeasurement = onDeleteBodyMeasurement
                )
            }

            // Weekly Lifted Weight Statistics Entry + Preview (Compose-Charts LineChart)
            item {
                val topMainStat = uiState.weeklyExerciseStats.firstOrNull()
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = onOpenStats,
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                RoundedCornerShape(18.dp)
                            )
                            .testTag("progress_open_stats_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ShowChart,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Estadísticas de Peso Semanal",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Gráfica de progreso por semanas en ejercicios principales",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            TextButton(onClick = onOpenStats) {
                                Text("Abrir")
                            }
                        }
                    }

                    if (topMainStat != null) {
                        WeeklyWeightChartCard(exerciseStats = topMainStat)
                    }
                }
            }

            // Training Preferences Card (Units, Vibration, Keep Screen On)
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            RoundedCornerShape(18.dp)
                        )
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Unidad de peso",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Discos y cargas en kg o libras",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                WeightUnit.entries.forEach { option ->
                                    FilterChip(
                                        selected = unit == option,
                                        onClick = { onSetWeightUnit(option) },
                                        label = { Text(option.symbol.uppercase()) },
                                        modifier = Modifier.testTag("unit_chip_${option.name.lowercase()}")
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Vibration,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Vibración al terminar descanso",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Aviso háptico al llegar a 0:00",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.vibrationEnabled,
                                onCheckedChange = { onToggleVibration() },
                                modifier = Modifier.testTag("vibration_switch")
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BrightnessHigh,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Pantalla encendida al entrenar",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Evita bloqueo automático durante tu sesión",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.keepScreenOn,
                                onCheckedChange = { onToggleKeepScreenOn() },
                                modifier = Modifier.testTag("keep_screen_on_switch")
                            )
                        }
                    }
                }
            }

            // Local JSON Backup & Restore + CSV Export
            item {
                LocalBackupCard(
                    statusMessage = uiState.backupStatusMessage,
                    onBuildBackupJson = onBuildBackupJson,
                    onExportCompleted = onBackupExportSuccess,
                    onImportJson = onImportBackupJson,
                    onDismissStatus = onDismissBackupStatus,
                    onBuildHistoryCsv = onBuildHistoryCsv,
                    onCsvExportCompleted = onCsvExportSuccess,
                    hasWorkoutHistory = uiState.workoutHistory.isNotEmpty()
                )
            }

            // In-App GitHub Releases Update Checker
            item {
                AppUpdateCard(
                    savedRepoSlug = uiState.githubRepoSlug,
                    updateState = uiState.updateCheckState,
                    onCheckUpdate = onCheckForUpdate
                )
            }

            if (uiState.workoutHistory.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(52.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.no_workouts_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.no_workouts_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onGoToRoutines,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("empty_progress_cta")
                            ) {
                                Text("Explorar Rutinas")
                            }
                        }
                    }
                }
            } else {
                // Muscle Volume Breakdown Chart
                if (stats.muscleSetCounts.isNotEmpty()) {
                    item {
                        MuscleVolumeChartCard(muscleCounts = stats.muscleSetCounts)
                    }
                }

                // Personal Records
                if (stats.personalRecords.isNotEmpty()) {
                    item {
                        Text(
                            text = "Récords Personales (PRs)",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            stats.personalRecords.forEach { pr ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = pr.exerciseName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = pr.muscle.labelEs,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(
                                                text = "${WeightUnitConverter.formatWithUnitFromKg(pr.maxWeightKg, unit)} máx",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // History List
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Historial de entrenamientos",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TextButton(
                            onClick = onOpenHistory,
                            modifier = Modifier.testTag("progress_open_history_button")
                        ) {
                            Text("Ver sobrecarga")
                        }
                    }
                }

                items(uiState.workoutHistory, key = { it.id }) { log ->
                    WorkoutHistoryCard(
                        log = log,
                        unit = unit,
                        onDelete = { pendingDeleteLogId = log.id }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    pendingDeleteLogId?.let { logId ->
        AlertDialog(
            onDismissRequest = { pendingDeleteLogId = null },
            title = { Text("¿Eliminar entrenamiento?") },
            text = { Text("Esta sesión y sus series se eliminarán de tu historial local.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteLog(logId)
                        pendingDeleteLogId = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteLogId = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun StatKpiCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.border(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
            RoundedCornerShape(18.dp)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MuscleVolumeChartCard(muscleCounts: Map<MuscleGroup, Int>) {
    val entries = muscleCounts.entries.sortedByDescending { it.value }
    val maxSets = (entries.maxOfOrNull { it.value } ?: 1).coerceAtLeast(1)
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Series completadas por músculo",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            entries.forEach { (muscle, count) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = muscle.shortLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(74.dp)
                    )
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(12.dp)
                    ) {
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset.Zero,
                            size = size,
                            cornerRadius = CornerRadius(16f, 16f)
                        )
                        val fillWidth = (count.toFloat() / maxSets.toFloat()) * size.width
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset.Zero,
                            size = Size(fillWidth, size.height),
                            cornerRadius = CornerRadius(16f, 16f)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${count}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(32.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkoutHistoryCard(
    log: WorkoutLog,
    unit: WeightUnit,
    onDelete: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd MMM · HH:mm", Locale("es", "ES")) }
    val dateStr = formatter.format(Date(log.completedAtMillis))
    val volDisp = WeightUnitConverter.fromKg(log.totalVolumeKg, unit).toInt()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                RoundedCornerShape(18.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = log.programName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = log.dayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$dateStr · ${log.durationMinutes} min",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${log.totalSets} series",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "$volDisp ${unit.symbol} totales",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_workout_${log.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Eliminar registro",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
