package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.ActiveExerciseEntry
import com.example.domain.model.ActiveSetEntry
import com.example.domain.model.Exercise
import com.example.domain.model.SetType
import com.example.domain.model.WeightUnit
import com.example.domain.util.DecimalInputUtils
import com.example.domain.util.WeightUnitConverter
import com.example.ui.MainUiState
import com.example.ui.components.BarbellPlateCalculatorDialog
import com.example.ui.components.ExerciseAnimationPlayer
import com.example.ui.theme.MonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ActiveWorkoutScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onToggleAnimationPreview: (String) -> Unit,
    onUpdateSet: (String, Int, String, String) -> Unit,
    onToggleSetComplete: (String, Int) -> Unit,
    onCycleSetType: (String, Int) -> Unit = { _, _ -> },
    onCopyPreviousSet: (String) -> Unit = {},
    onUpdateExerciseNotes: (String, String) -> Unit = { _, _ -> },
    onToggleKeepScreenOn: () -> Unit = {},
    onAddSet: (String) -> Unit,
    onRemoveSet: (String) -> Unit,
    onApplyOverloadSuggestion: (String) -> Unit,
    onGetAlternatives: (Exercise) -> List<Exercise>,
    onSwapExercise: (String, Exercise) -> Unit,
    onStartRest: (Int) -> Unit,
    onAdjustRest: (Int) -> Unit,
    onSkipRest: () -> Unit,
    onFinishWorkout: () -> Unit,
    onCancelWorkout: () -> Unit
) {
    val active = uiState.activeWorkout
    val unit = uiState.weightUnit
    val view = LocalView.current

    DisposableEffect(view, uiState.keepScreenOn) {
        val previous = view.keepScreenOn
        view.keepScreenOn = uiState.keepScreenOn
        onDispose {
            view.keepScreenOn = previous
        }
    }

    var showCancelDialog by remember { mutableStateOf(false) }
    var showEmptyFinishDialog by remember { mutableStateOf(false) }
    var showConfirmFinishDialog by remember { mutableStateOf(false) }
    var swapTargetEntry by remember { mutableStateOf<ActiveExerciseEntry?>(null) }
    var plateCalcTarget by remember { mutableStateOf<Pair<String, Float>?>(null) }
    var historyPeekExercise by remember { mutableStateOf<Exercise?>(null) }

    BackHandler { onBack() }

    if (active == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No hay entreno activo")
        }
        return
    }

    val totalSetsCount = active.exercises.sumOf { it.sets.size }
    val completedSetsCount = active.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
    val completedEffectiveSets = active.exercises.sumOf { ex ->
        ex.sets.count { it.isCompleted && it.setType.countsAsEffective }
    }
    val completedWarmupSets = completedSetsCount - completedEffectiveSets

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Action Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Volver a rutinas"
                            )
                        }
                        Column {
                            Text(
                                text = active.dayTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatElapsed(uiState.elapsedWorkoutSeconds)} · $completedEffectiveSets/$totalSetsCount efect.",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onToggleKeepScreenOn,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("keep_screen_on_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BrightnessHigh,
                                contentDescription = if (uiState.keepScreenOn) {
                                    "Pantalla siempre encendida: activado"
                                } else {
                                    "Mantener pantalla encendida"
                                },
                                tint = if (uiState.keepScreenOn) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        TextButton(
                            onClick = { showCancelDialog = true },
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier.testTag("cancel_workout_button")
                        ) {
                            Text(
                                text = stringResource(R.string.cancel_workout),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Button(
                            onClick = {
                                if (completedSetsCount == 0) {
                                    showEmptyFinishDialog = true
                                } else if (completedSetsCount < totalSetsCount) {
                                    showConfirmFinishDialog = true
                                } else {
                                    onFinishWorkout()
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("finish_workout_button")
                        ) {
                            Text(
                                text = "Finalizar",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                // Rest Timer Banner
                AnimatedVisibility(visible = uiState.isRestRunning || uiState.restSecondsRemaining > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .testTag("rest_timer_banner")
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = "Temporizador de descanso",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Descanso: ${formatRest(uiState.restSecondsRemaining)}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    OutlinedButton(
                                        onClick = { onAdjustRest(-15) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text("-15s", style = MaterialTheme.typography.labelSmall)
                                    }
                                    OutlinedButton(
                                        onClick = { onAdjustRest(15) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text("+15s", style = MaterialTheme.typography.labelSmall)
                                    }
                                    TextButton(
                                        onClick = onSkipRest,
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text("Saltar", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            val progress = if (uiState.restTotalSeconds > 0) {
                                uiState.restSecondsRemaining.toFloat() / uiState.restTotalSeconds.toFloat()
                            } else 0f
                            LinearProgressIndicator(
                                progress = { progress.coerceIn(0f, 1f) },
                                color = MaterialTheme.colorScheme.secondary,
                                trackColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }
        }

        // Exercises List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 760.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(active.exercises, key = { it.exercise.id }) { entry ->
                ActiveExerciseCard(
                    entry = entry,
                    unit = unit,
                    isAnimationExpanded = active.expandedExerciseId == entry.exercise.id,
                    onToggleAnimation = { onToggleAnimationPreview(entry.exercise.id) },
                    onUpdateSet = { setNum, weightText, reps ->
                        onUpdateSet(entry.exercise.id, setNum, weightText, reps)
                    },
                    onToggleComplete = { setNum ->
                        onToggleSetComplete(entry.exercise.id, setNum)
                    },
                    onCycleSetType = { setNum ->
                        onCycleSetType(entry.exercise.id, setNum)
                    },
                    onCopyPrevious = { onCopyPreviousSet(entry.exercise.id) },
                    onUpdateNotes = { note -> onUpdateExerciseNotes(entry.exercise.id, note) },
                    onOpenPlateCalculator = {
                        val firstWorking = entry.sets
                            .firstOrNull { it.setType != SetType.WARMUP }
                            ?: entry.sets.firstOrNull()
                        val w = firstWorking?.let { DecimalInputUtils.parseDecimalOrNull(it.weightKg) }
                            ?: WeightUnitConverter.fromKg(entry.exercise.defaultWeightKg, unit)
                        plateCalcTarget = entry.exercise.name to w
                    },
                    onOpenHistoryPeek = { historyPeekExercise = entry.exercise },
                    onAddSet = { onAddSet(entry.exercise.id) },
                    onRemoveSet = { onRemoveSet(entry.exercise.id) },
                    onApplyOverload = { onApplyOverloadSuggestion(entry.exercise.id) },
                    onRequestSwap = { swapTargetEntry = entry },
                    onStartRest = { onStartRest(entry.restSeconds) }
                )
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("¿Cancelar entrenamiento?") },
            text = { Text("Se descartarán las series marcadas y el borrador guardado de esta sesión.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                        onCancelWorkout()
                    }
                ) {
                    Text("Sí, cancelar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("Seguir entrenando")
                }
            }
        )
    }

    if (showEmptyFinishDialog) {
        AlertDialog(
            onDismissRequest = { showEmptyFinishDialog = false },
            title = { Text("No marcaste ninguna serie") },
            text = {
                Text("Toca el botón de check (✓) en al menos una serie para guardar tu progreso en el historial, o sal sin guardar.")
            },
            confirmButton = {
                Button(onClick = { showEmptyFinishDialog = false }) {
                    Text("Seguir entrenando")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showEmptyFinishDialog = false
                        onCancelWorkout()
                    }
                ) {
                    Text("Salir sin guardar", color = MaterialTheme.colorScheme.error)
                }
            }
        )
    }

    if (showConfirmFinishDialog) {
        val warmupText = if (completedWarmupSets > 0) " (+$completedWarmupSets de calentamiento)" else ""
        AlertDialog(
            onDismissRequest = { showConfirmFinishDialog = false },
            title = { Text("¿Finalizar y guardar entreno?") },
            text = {
                Text("Llevas $completedEffectiveSets series efectivas$warmupText de $totalSetsCount planificadas. Solo se guardarán las series marcadas con check (✓).")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmFinishDialog = false
                        onFinishWorkout()
                    }
                ) {
                    Text("Guardar ($completedSetsCount)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmFinishDialog = false }) {
                    Text("Seguir")
                }
            }
        )
    }

    plateCalcTarget?.let { (exName, initialW) ->
        BarbellPlateCalculatorDialog(
            initialWeightDisplay = initialW,
            unit = unit,
            exerciseName = exName,
            onDismiss = { plateCalcTarget = null }
        )
    }

    historyPeekExercise?.let { targetEx ->
        val matchingSessions = remember(targetEx.id, uiState.workoutHistory) {
            uiState.workoutHistory.mapNotNull { log ->
                val exSets = log.sets.filter { it.exerciseId == targetEx.id }
                if (exSets.isEmpty()) null else (log.completedAtMillis to exSets)
            }.take(4)
        }
        val dateFmt = remember { SimpleDateFormat("dd MMM", Locale("es", "ES")) }
        AlertDialog(
            onDismissRequest = { historyPeekExercise = null },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("Historial: ${targetEx.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (matchingSessions.isEmpty()) {
                        Text(
                            text = "Aún no tienes registros previos de este ejercicio. ¡Hoy estableces tu marca base!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        matchingSessions.forEach { (millis, sets) ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = dateFmt.format(Date(millis)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = sets.joinToString("  ·  ") { s ->
                                            val tag = if (s.setType != SetType.NORMAL) "[${s.setType.shortCode}] " else ""
                                            "$tag${WeightUnitConverter.formatFromKg(s.weightKg, unit)}${unit.symbol}×${s.reps}"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { historyPeekExercise = null }) {
                    Text("Cerrar")
                }
            }
        )
    }

    swapTargetEntry?.let { target ->
        val alternatives = remember(target.exercise.id) { onGetAlternatives(target.exercise) }
        AlertDialog(
            onDismissRequest = { swapTargetEntry = null },
            title = { Text("Sustituir: ${target.exercise.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Alternativas compatibles para ${target.exercise.primaryMuscle.labelEs}:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (alternatives.isEmpty()) {
                        Text(
                            text = "No hay otros ejercicios disponibles para este grupo muscular.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        alternatives.take(6).forEach { alt ->
                            Surface(
                                onClick = {
                                    onSwapExercise(target.exercise.id, alt)
                                    swapTargetEntry = null
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("swap_option_${alt.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = alt.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = alt.equipment.labelEs,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.SwapHoriz,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { swapTargetEntry = null }) {
                    Text("Cerrar")
                }
            }
        )
    }
}

@Composable
private fun ActiveExerciseCard(
    entry: ActiveExerciseEntry,
    unit: WeightUnit,
    isAnimationExpanded: Boolean,
    onToggleAnimation: () -> Unit,
    onUpdateSet: (Int, String, String) -> Unit,
    onToggleComplete: (Int) -> Unit,
    onCycleSetType: (Int) -> Unit,
    onCopyPrevious: () -> Unit,
    onUpdateNotes: (String) -> Unit,
    onOpenPlateCalculator: () -> Unit,
    onOpenHistoryPeek: () -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: () -> Unit,
    onApplyOverload: () -> Unit,
    onRequestSwap: () -> Unit,
    onStartRest: () -> Unit
) {
    var showNoteField by remember(entry.exercise.id) { mutableStateOf(entry.notes.isNotBlank()) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                RoundedCornerShape(20.dp)
            )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Meta: ${entry.targetReps} reps · ${entry.rirTarget} · Descanso ${entry.restSeconds}s",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Surface(
                    onClick = onToggleAnimation,
                    shape = RoundedCornerShape(50),
                    color = if (isAnimationExpanded) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    modifier = Modifier.testTag("toggle_anim_${entry.exercise.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircle,
                            contentDescription = "Ver animación de técnica",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isAnimationExpanded) "Ocultar" else "Técnica",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Compact quick utility toolbar for the exercise
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SmallExerciseToolChip(
                    icon = Icons.Rounded.Calculate,
                    label = "Discos",
                    onClick = onOpenPlateCalculator
                )
                SmallExerciseToolChip(
                    icon = Icons.Rounded.History,
                    label = "Historial",
                    onClick = onOpenHistoryPeek
                )
                SmallExerciseToolChip(
                    icon = Icons.Rounded.EditNote,
                    label = if (entry.notes.isNotBlank()) "Nota*" else "Nota",
                    highlighted = showNoteField || entry.notes.isNotBlank(),
                    onClick = { showNoteField = !showNoteField }
                )
                SmallExerciseToolChip(
                    icon = Icons.Rounded.SwapHoriz,
                    label = "Cambiar",
                    onClick = onRequestSwap,
                    modifier = Modifier.testTag("swap_exercise_${entry.exercise.id}")
                )
            }

            AnimatedVisibility(visible = showNoteField) {
                OutlinedTextField(
                    value = entry.notes,
                    onValueChange = onUpdateNotes,
                    placeholder = { Text("Ej. asiento hueco 4, pausa 1s abajo...") },
                    label = { Text("Nota de sesión") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
            }

            entry.overloadSuggestion?.let { suggestion ->
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Última: ${WeightUnitConverter.formatWithUnitFromKg(suggestion.previousWeightKg, unit)} × ${suggestion.previousReps}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = suggestion.reasonEs,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            onClick = onApplyOverload,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("apply_overload_${entry.exercise.id}")
                        ) {
                            Text(
                                text = "${WeightUnitConverter.formatFromKg(suggestion.suggestedWeightKg, unit)}${unit.symbol}×${suggestion.suggestedReps}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isAnimationExpanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    ExerciseAnimationPlayer(
                        exercise = entry.exercise,
                        height = 190.dp,
                        showControls = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = entry.exercise.hypertrophyTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Table Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TIPO",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(48.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = unit.symbol.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "REPS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "LISTO",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(52.dp),
                    textAlign = TextAlign.Center
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                entry.sets.forEach { setItem ->
                    ActiveSetRow(
                        exerciseId = entry.exercise.id,
                        setItem = setItem,
                        onUpdate = { w, reps -> onUpdateSet(setItem.setNumber, w, reps) },
                        onToggleComplete = { onToggleComplete(setItem.setNumber) },
                        onCycleSetType = { onCycleSetType(setItem.setNumber) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Toca el nº de serie para cambiar tipo: C calent. · D drop-set · F al fallo",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onAddSet,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Serie", style = MaterialTheme.typography.labelMedium)
                    }
                    if (entry.sets.size > 1) {
                        OutlinedButton(
                            onClick = onRemoveSet,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Quitar última serie", modifier = Modifier.size(16.dp))
                        }
                        if (entry.sets.any { !it.isCompleted }) {
                            OutlinedButton(
                                onClick = onCopyPrevious,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Igualar series", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Igualar", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                TextButton(
                    onClick = onStartRest,
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("${entry.restSeconds}s", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun SmallExerciseToolChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (highlighted) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlighted) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActiveSetRow(
    exerciseId: String,
    setItem: ActiveSetEntry,
    onUpdate: (String, String) -> Unit,
    onToggleComplete: () -> Unit,
    onCycleSetType: () -> Unit
) {
    val rowBg = when {
        setItem.isCompleted && setItem.setType == SetType.WARMUP ->
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        setItem.isCompleted ->
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        else ->
            MaterialTheme.colorScheme.surfaceContainerHigh
    }

    val (badgeText, badgeBg, badgeFg) = when (setItem.setType) {
        SetType.NORMAL -> Triple(
            "${setItem.setNumber}",
            MaterialTheme.colorScheme.surfaceContainerLowest,
            if (setItem.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
        SetType.WARMUP -> Triple(
            "C",
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.secondary
        )
        SetType.DROP_SET -> Triple(
            "D",
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.tertiary
        )
        SetType.FAILURE -> Triple(
            "F",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.error
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(rowBg)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.width(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(badgeBg)
                    .clickable(onClick = onCycleSetType)
                    .testTag("set_type_${exerciseId}_${setItem.setNumber}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                    fontWeight = FontWeight.Bold,
                    color = badgeFg
                )
            }
        }

        NumericSetInput(
            value = setItem.weightKg,
            onValueChange = { onUpdate(it, setItem.reps) },
            isDecimal = true,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
        )

        NumericSetInput(
            value = setItem.reps,
            onValueChange = { onUpdate(setItem.weightKg, it) },
            isDecimal = false,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
        )

        Box(
            modifier = Modifier.width(52.dp),
            contentAlignment = Alignment.Center
        ) {
            FilledIconButton(
                onClick = onToggleComplete,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (setItem.isCompleted) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    },
                    contentColor = if (setItem.isCompleted) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                ),
                modifier = Modifier
                    .size(40.dp)
                    .testTag("complete_set_${exerciseId}_${setItem.setNumber}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Completar serie ${setItem.setNumber}",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun NumericSetInput(
    value: String,
    onValueChange: (String) -> Unit,
    isDecimal: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                RoundedCornerShape(10.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = { raw ->
                val filtered = if (isDecimal) {
                    DecimalInputUtils.sanitizeDecimalInput(raw, maxLength = 6)
                } else {
                    raw.filter { it.isDigit() }.take(3)
                }
                onValueChange(filtered)
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number
            ),
            textStyle = MaterialTheme.typography.titleSmall.copy(
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontFamily = MonoFontFamily
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp)
        )
    }
}

private fun formatElapsed(seconds: Long): String {
    val mins = seconds / 60L
    val secs = seconds % 60L
    val hrs = mins / 60L
    return if (hrs > 0) {
        String.format(Locale.US, "%02d:%02d:%02d", hrs, mins % 60L, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }
}

private fun formatRest(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format(Locale.US, "%d:%02d", m, s)
}
