package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MonoFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class TimerMode(val label: String) {
    COUNTDOWN("Descanso"),
    STOPWATCH("Cronómetro")
}

@Composable
fun RestStopwatchCard(
    restSecondsRemaining: Int,
    restTotalSeconds: Int,
    isRestRunning: Boolean,
    stopwatchSeconds: Long,
    isStopwatchRunning: Boolean,
    onStartRest: (Int) -> Unit,
    onPauseRest: () -> Unit,
    onResumeRest: () -> Unit,
    onAdjustRest: (Int) -> Unit,
    onResetRest: () -> Unit,
    onToggleStopwatch: () -> Unit,
    onResetStopwatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(TimerMode.COUNTDOWN) }
    val presets = remember { listOf(60, 90, 120, 180) }

    val activeTotal = restTotalSeconds.coerceAtLeast(15)
    val displayedCountdownSecs = if (restSecondsRemaining > 0 || isRestRunning) {
        restSecondsRemaining
    } else {
        activeTotal
    }

    val rawProgress = when (mode) {
        TimerMode.COUNTDOWN -> (displayedCountdownSecs.toFloat() / activeTotal.toFloat()).coerceIn(0f, 1f)
        TimerMode.STOPWATCH -> ((stopwatchSeconds % 60L).toFloat() / 60f)
    }

    val animatedSweep by animateFloatAsState(
        targetValue = rawProgress * 360f,
        animationSpec = tween(durationMillis = 320),
        label = "stopwatch_sweep"
    )

    val isActiveRunning = when (mode) {
        TimerMode.COUNTDOWN -> isRestRunning
        TimerMode.STOPWATCH -> isStopwatchRunning
    }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isActiveRunning) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                },
                RoundedCornerShape(22.dp)
            )
            .testTag("rest_stopwatch_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header & Mode Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Control de Descanso",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        TimerMode.entries.forEach { item ->
                            val selected = mode == item
                            Surface(
                                onClick = { mode = item },
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("timer_mode_${item.name}")
                            ) {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Circular Stopwatch Dial
            val dialColor = if (mode == TimerMode.COUNTDOWN) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.secondary
            }
            val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
            val tickColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)

            Box(
                modifier = Modifier.size(164.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 10.dp.toPx()
                    val inset = strokeWidth + 6.dp.toPx()
                    val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                    val topLeft = Offset(inset, inset)

                    // Outer tick ring (60 ticks)
                    val radius = size.minDimension / 2f
                    val center = Offset(radius, radius)
                    for (i in 0 until 60) {
                        val angleRad = (i * 6.0 - 90.0) * PI / 180.0
                        val isMajor = i % 5 == 0
                        val rOuter = radius - 2.dp.toPx()
                        val rInner = rOuter - if (isMajor) 7.dp.toPx() else 3.5.dp.toPx()
                        drawLine(
                            color = if (isMajor) dialColor.copy(alpha = 0.7f) else tickColor,
                            start = Offset(
                                center.x + (rInner * cos(angleRad)).toFloat(),
                                center.y + (rInner * sin(angleRad)).toFloat()
                            ),
                            end = Offset(
                                center.x + (rOuter * cos(angleRad)).toFloat(),
                                center.y + (rOuter * sin(angleRad)).toFloat()
                            ),
                            strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }

                    // Background track ring
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Active progress arc
                    drawArc(
                        color = dialColor,
                        startAngle = -90f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val formattedTime = when (mode) {
                        TimerMode.COUNTDOWN -> formatSecondsMMSS(displayedCountdownSecs.toLong())
                        TimerMode.STOPWATCH -> formatSecondsMMSS(stopwatchSeconds)
                    }
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("stopwatch_time_text")
                    )
                    Text(
                        text = when {
                            isActiveRunning -> "EN CURSO"
                            mode == TimerMode.COUNTDOWN && restSecondsRemaining > 0 -> "PAUSADO"
                            mode == TimerMode.STOPWATCH && stopwatchSeconds > 0L -> "PAUSADO"
                            else -> "LISTO"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isActiveRunning) dialColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Preset Chips (Countdown Mode)
            if (mode == TimerMode.COUNTDOWN) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { presetSecs ->
                        val selectedPreset = activeTotal == presetSecs
                        Surface(
                            onClick = { onStartRest(presetSecs) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedPreset) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("rest_preset_${presetSecs}")
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${presetSecs}s",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selectedPreset) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Primary Controls Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (mode == TimerMode.COUNTDOWN) {
                    OutlinedButton(
                        onClick = { onAdjustRest(-15) },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("rest_minus_15")
                    ) {
                        Text("-15s", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Button(
                    onClick = {
                        when (mode) {
                            TimerMode.COUNTDOWN -> {
                                when {
                                    isRestRunning -> onPauseRest()
                                    restSecondsRemaining > 0 -> onResumeRest()
                                    else -> onStartRest(activeTotal)
                                }
                            }
                            TimerMode.STOPWATCH -> onToggleStopwatch()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = dialColor,
                        contentColor = if (mode == TimerMode.COUNTDOWN) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSecondary
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("stopwatch_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isActiveRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isActiveRunning) "Pausar" else "Iniciar",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isActiveRunning) "Pausar" else "Iniciar",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                if (mode == TimerMode.COUNTDOWN) {
                    OutlinedButton(
                        onClick = { onAdjustRest(15) },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("rest_plus_15")
                    ) {
                        Text("+15s", style = MaterialTheme.typography.labelMedium)
                    }
                }

                FilledTonalIconButton(
                    onClick = {
                        when (mode) {
                            TimerMode.COUNTDOWN -> onResetRest()
                            TimerMode.STOPWATCH -> onResetStopwatch()
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("stopwatch_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reiniciar temporizador"
                    )
                }
            }
        }
    }
}

private fun formatSecondsMMSS(totalSeconds: Long): String {
    val mins = totalSeconds / 60L
    val secs = totalSeconds % 60L
    return String.format("%02d:%02d", mins, secs)
}
