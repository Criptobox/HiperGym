package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.TrendingFlat
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.util.DetailedSessionHistoryItem
import com.example.domain.util.ExerciseOverloadSummary
import com.example.domain.util.OverloadTrend
import com.example.domain.util.ProgressiveOverloadAnalyzer
import com.example.ui.MainUiState
import com.example.ui.components.OverloadTrendChart
import com.example.ui.components.PlateauAlertsCard
import com.example.ui.theme.MonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class HistoryViewMode(val label: String) {
    OVERLOAD("Sobrecarga"),
    SESSIONS("Sesiones")
}

@Composable
fun HistoryScreen(
    uiState: MainUiState,
    onSearchChange: (String) -> Unit,
    onDeleteLog: (Long) -> Unit,
    onOpenExerciseById: (String) -> Unit,
    onGoToRoutines: () -> Unit,
    modifier: Modifier = Modifier
) {
    var viewMode by remember { mutableStateOf(HistoryViewMode.OVERLOAD) }
    var expandedExerciseId by remember { mutableStateOf<String?>(null) }
    var pendingDeleteLogId by remember { mutableStateOf<Long?>(null) }
    var expandedSessionIds by remember(uiState.detailedSessionHistory.firstOrNull()?.log?.id) {
        mutableStateOf(
            uiState.detailedSessionHistory.firstOrNull()?.let { setOf(it.log.id) } ?: emptySet()
        )
    }

    val improvedCount = remember(uiState.exerciseOverloadSummaries) {
        uiState.exerciseOverloadSummaries.count { it.latestTrend == OverloadTrend.IMPROVED }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            // Sticky Header + Search + Mode Selector
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Historial y Sobrecarga",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Pesos, repeticiones y evolución por sesión",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (improvedCount > 0) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TrendingUp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "$improvedCount en progreso",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                if (uiState.workoutHistory.isNotEmpty()) {
                    OutlinedTextField(
                        value = uiState.historySearchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                text = "Buscar ejercicio, músculo o sesión...",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (uiState.historySearchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Limpiar búsqueda"
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_search_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HistoryViewMode.entries.forEach { mode ->
                            val selected = viewMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { viewMode = mode },
                                label = {
                                    val count = if (mode == HistoryViewMode.OVERLOAD) {
                                        uiState.exerciseOverloadSummaries.size
                                    } else {
                                        uiState.detailedSessionHistory.size
                                    }
                                    Text("${mode.label} ($count)")
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (mode == HistoryViewMode.OVERLOAD) {
                                            Icons.Rounded.Timeline
                                        } else {
                                            Icons.Rounded.History
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("history_mode_${mode.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (uiState.workoutHistory.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    EmptyHistoryCard(onGoToRoutines = onGoToRoutines)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (viewMode == HistoryViewMode.OVERLOAD) {
                        if (uiState.plateauAlerts.isNotEmpty() && uiState.historySearchQuery.isBlank()) {
                            item(key = "plateau_alerts_header") {
                                PlateauAlertsCard(
                                    alerts = uiState.plateauAlerts,
                                    unit = uiState.weightUnit,
                                    onOpenExercise = onOpenExerciseById
                                )
                            }
                        }
                        if (uiState.exerciseOverloadSummaries.isEmpty()) {
                            item {
                                NoHistoryMatchCard(onClear = { onSearchChange("") })
                            }
                        } else {
                            items(
                                items = uiState.exerciseOverloadSummaries,
                                key = { "overload_${it.exerciseId}" }
                            ) { summary ->
                                val isExpanded = expandedExerciseId == summary.exerciseId ||
                                    (expandedExerciseId == null &&
                                        summary.exerciseId == uiState.exerciseOverloadSummaries.first().exerciseId)
                                ExerciseOverloadCard(
                                    summary = summary,
                                    expanded = isExpanded,
                                    onToggleExpand = {
                                        expandedExerciseId = if (isExpanded) "" else summary.exerciseId
                                    },
                                    onOpenExercise = { onOpenExerciseById(summary.exerciseId) }
                                )
                            }
                        }
                    } else {
                        if (uiState.detailedSessionHistory.isEmpty()) {
                            item {
                                NoHistoryMatchCard(onClear = { onSearchChange("") })
                            }
                        } else {
                            items(
                                items = uiState.detailedSessionHistory,
                                key = { "session_${it.log.id}" }
                            ) { item ->
                                val isExpanded = expandedSessionIds.contains(item.log.id)
                                DetailedSessionCard(
                                    item = item,
                                    expanded = isExpanded,
                                    onToggleExpand = {
                                        expandedSessionIds = if (isExpanded) {
                                            expandedSessionIds - item.log.id
                                        } else {
                                            expandedSessionIds + item.log.id
                                        }
                                    },
                                    onDelete = { pendingDeleteLogId = item.log.id },
                                    onOpenExercise = onOpenExerciseById
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDeleteLogId?.let { logId ->
        AlertDialog(
            onDismissRequest = { pendingDeleteLogId = null },
            title = { Text("¿Eliminar sesión?") },
            text = { Text("Esta acción eliminará el entrenamiento y sus series del historial local.") },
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseOverloadCard(
    summary: ExerciseOverloadSummary,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenExercise: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd MMM · HH:mm", Locale("es", "ES")) }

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
            .testTag("overload_card_${summary.exerciseId}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = summary.primaryMuscle.labelEs,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = "${summary.sessions.size} ${if (summary.sessions.size == 1) "sesión" else "sesiones"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = summary.exerciseName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricTextChip(
                            label = "Máx",
                            value = "${ProgressiveOverloadAnalyzer.formatKg(summary.allTimeMaxWeightKg)} kg"
                        )
                        MetricTextChip(
                            label = "1RM est.",
                            value = "${ProgressiveOverloadAnalyzer.formatKg(summary.allTimeBestEstimated1RmKg)} kg"
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    TrendDeltaBadge(
                        trend = summary.latestTrend,
                        weightDeltaKg = summary.latestWeightDeltaKg,
                        repsDelta = summary.sessions.firstOrNull()?.repsDelta
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Contraer" else "Expandir",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OverloadTrendChart(sessionsNewestFirst = summary.sessions)

                    Text(
                        text = "Comparativa por sesión (más reciente arriba)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    summary.sessions.forEachIndexed { idx, record ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (idx == 0) {
                                                "Última · ${formatter.format(Date(record.completedAtMillis))}"
                                            } else {
                                                formatter.format(Date(record.completedAtMillis))
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${record.dayTitle} · Vol: ${record.totalVolumeKg.toInt()} kg",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    TrendDeltaBadge(
                                        trend = record.trend,
                                        weightDeltaKg = record.weightDeltaKg,
                                        repsDelta = record.repsDelta
                                    )
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    record.sets.forEach { set ->
                                        SetValueChip(
                                            setNumber = set.setNumber,
                                            weightKg = set.weightKg,
                                            reps = set.reps
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenExercise,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowOutward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ver animación y registrar nueva serie")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailedSessionCard(
    item: DetailedSessionHistoryItem,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onDelete: () -> Unit,
    onOpenExercise: (String) -> Unit
) {
    val log = item.log
    val formatter = remember { SimpleDateFormat("dd MMM yyyy · HH:mm", Locale("es", "ES")) }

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
            .testTag("history_session_card_${log.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(16.dp),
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
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${formatter.format(Date(log.completedAtMillis))} · ${log.durationMinutes} min",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricTextChip(label = "Series", value = "${log.totalSets}")
                        MetricTextChip(label = "Volumen", value = "${log.totalVolumeKg.toInt()} kg")
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("history_delete_session_${log.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Eliminar sesión",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) "Contraer sesión" else "Ver series de la sesión",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item.exerciseGroups.forEach { group ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenExercise(group.exerciseId) }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = group.exerciseName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${group.primaryMuscle.labelEs} · ${group.totalReps} reps totales · ${group.totalVolumeKg.toInt()} kg",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    TrendDeltaBadge(
                                        trend = group.trend,
                                        weightDeltaKg = group.previousWeightDeltaKg,
                                        repsDelta = group.previousRepsDelta
                                    )
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    group.sets.forEach { set ->
                                        SetValueChip(
                                            setNumber = set.setNumber,
                                            weightKg = set.weightKg,
                                            reps = set.reps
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
}

@Composable
private fun SetValueChip(
    setNumber: Int,
    weightKg: Float,
    reps: Int
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.border(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
            RoundedCornerShape(10.dp)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "S$setNumber",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${ProgressiveOverloadAnalyzer.formatKg(weightKg)}kg × $reps",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun MetricTextChip(label: String, value: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun TrendDeltaBadge(
    trend: OverloadTrend,
    weightDeltaKg: Float?,
    repsDelta: Int?
) {
    val (containerColor, contentColor, icon, text) = when (trend) {
        OverloadTrend.IMPROVED -> {
            val label = when {
                weightDeltaKg != null && weightDeltaKg > 0.05f ->
                    ProgressiveOverloadAnalyzer.formatSignedKg(weightDeltaKg)
                repsDelta != null && repsDelta > 0 ->
                    ProgressiveOverloadAnalyzer.formatSignedInt(repsDelta, "reps")
                else -> "Sobrecarga +"
            }
            Quad(
                MaterialTheme.colorScheme.primaryContainer,
                MaterialTheme.colorScheme.primary,
                Icons.Rounded.TrendingUp,
                label
            )
        }
        OverloadTrend.MAINTAINED -> Quad(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.secondary,
            Icons.AutoMirrored.Rounded.TrendingFlat,
            "Igualado"
        )
        OverloadTrend.DECREASED -> {
            val label = when {
                weightDeltaKg != null && weightDeltaKg < -0.05f ->
                    ProgressiveOverloadAnalyzer.formatSignedKg(weightDeltaKg)
                repsDelta != null && repsDelta < 0 ->
                    ProgressiveOverloadAnalyzer.formatSignedInt(repsDelta, "reps")
                else -> "Descarga"
            }
            Quad(
                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                MaterialTheme.colorScheme.error,
                Icons.Rounded.TrendingDown,
                label
            )
        }
        OverloadTrend.BASELINE -> Quad(
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Icons.Rounded.Timeline,
            "Base"
        )
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = contentColor
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun EmptyHistoryCard(onGoToRoutines: () -> Unit) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_empty_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.Timeline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(52.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.history_empty_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.history_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onGoToRoutines,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("history_empty_cta")
            ) {
                Text("Explorar Rutinas")
            }
        }
    }
}

@Composable
private fun NoHistoryMatchCard(onClear: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "No se encontraron registros con ese filtro",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedButton(onClick = onClear, shape = RoundedCornerShape(12.dp)) {
                Text("Mostrar todo el historial")
            }
        }
    }
}
