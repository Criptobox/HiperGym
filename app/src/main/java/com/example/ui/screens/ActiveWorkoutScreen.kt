package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.SolidColor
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
import com.example.domain.util.ProgressiveOverloadAnalyzer
import com.example.ui.MainUiState
import com.example.ui.components.ExerciseAnimationPlayer

@Composable
fun ActiveWorkoutScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onToggleAnimationPreview: (String) -> Unit,
    onUpdateSet: (String, Int, String, String) -> Unit,
    onToggleSetComplete: (String, Int) -> Unit,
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
    var showCancelDialog by remember { mutableStateOf(false) }
    var swapTargetEntry by remember { mutableStateOf<ActiveExerciseEntry?>(null) }

    BackHandler { onBack() }

    if (active == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No hay entreno activo")
        }
        return
    }

    val totalSetsCount = active.exercises.sumOf { it.sets.size }
    val completedSetsCount = active.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }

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
                                text = "${formatElapsed(uiState.elapsedWorkoutSeconds)} · $completedSetsCount/$totalSetsCount series",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(
                            onClick = { showCancelDialog = true },
                            modifier = Modifier.testTag("cancel_workout_button")
                        ) {
                            Text(
                                text = stringResource(R.string.cancel_workout),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Button(
                            onClick = onFinishWorkout,
                            shape = RoundedCornerShape(12.dp),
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
                                        style = MaterialTheme.typography.titleMedium,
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
                    isAnimationExpanded = active.expandedExerciseId == entry.exercise.id,
                    onToggleAnimation = { onToggleAnimationPreview(entry.exercise.id) },
                    onUpdateSet = { setNum, kg, reps ->
                        onUpdateSet(entry.exercise.id, setNum, kg, reps)
                    },
                    onToggleComplete = { setNum ->
                        onToggleSetComplete(entry.exercise.id, setNum)
                    },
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
            text = { Text("Se perderán las series marcadas en esta sesión actual.") },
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
                        alternatives.take(5).forEach { alt ->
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
    isAnimationExpanded: Boolean,
    onToggleAnimation: () -> Unit,
    onUpdateSet: (Int, String, String) -> Unit,
    onToggleComplete: (Int) -> Unit,
    onAddSet: () -> Unit,
    onRemoveSet: () -> Unit,
    onApplyOverload: () -> Unit,
    onRequestSwap: () -> Unit,
    onStartRest: () -> Unit
) {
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

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onRequestSwap,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("swap_exercise_${entry.exercise.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "Sustituir ejercicio",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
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
                                    text = "Última: ${ProgressiveOverloadAnalyzer.formatKg(suggestion.previousWeightKg)} kg × ${suggestion.previousReps}",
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
                                text = "${ProgressiveOverloadAnalyzer.formatKg(suggestion.suggestedWeightKg)}kg×${suggestion.suggestedReps}",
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

            Spacer(modifier = Modifier.height(12.dp))

            // Table Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SERIE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(46.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "KG",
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
                        onUpdate = { kg, reps -> onUpdateSet(setItem.setNumber, kg, reps) },
                        onToggleComplete = { onToggleComplete(setItem.setNumber) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onAddSet,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Serie", style = MaterialTheme.typography.labelMedium)
                    }
                    if (entry.sets.size > 1) {
                        OutlinedButton(
                            onClick = onRemoveSet,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.height(38.dp)
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Quitar última serie", modifier = Modifier.size(16.dp))
                        }
                    }
                }

                TextButton(onClick = onStartRest) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Descanso ${entry.restSeconds}s", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun ActiveSetRow(
    exerciseId: String,
    setItem: ActiveSetEntry,
    onUpdate: (String, String) -> Unit,
    onToggleComplete: () -> Unit
) {
    val rowBg = if (setItem.isCompleted) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(rowBg)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${setItem.setNumber}",
            style = MaterialTheme.typography.titleSmall,
            color = if (setItem.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(46.dp),
            textAlign = TextAlign.Center
        )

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
                    raw.filter { it.isDigit() || it == '.' }.take(6)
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
                fontWeight = FontWeight.Bold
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
        String.format("%02d:%02d:%02d", hrs, mins % 60L, secs)
    } else {
        String.format("%02d:%02d", mins, secs)
    }
}

private fun formatRest(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format("%d:%02d", m, s)
}
