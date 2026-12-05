package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.Exercise
import com.example.domain.model.ExerciseAnimationType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ExerciseAnimationPlayer(
    exercise: Exercise,
    modifier: Modifier = Modifier,
    height: Dp = 230.dp,
    showControls: Boolean = true
) {
    var isPlaying by remember { mutableStateOf(true) }
    var slowMotion by remember { mutableStateOf(false) }
    var frozenPhase by remember { mutableFloatStateOf(0.35f) }

    val durationMs = if (slowMotion) 4800 else 2800
    val infiniteTransition = rememberInfiniteTransition(label = "exercise_motion_${exercise.id}")
    val animatedPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase_${exercise.id}"
    )

    val effectivePhase = if (isPlaying) {
        frozenPhase = animatedPhase
        animatedPhase
    } else {
        frozenPhase
    }
    val tempo = computeHypertrophyTempo(effectivePhase)

    val primaryAccent = MaterialTheme.colorScheme.primary
    val secondaryAccent = MaterialTheme.colorScheme.secondary
    val bodyColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
    val limbBackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.42f)
    val equipmentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
    val plateColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
    val floorColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.70f)
    val surfaceBg = MaterialTheme.colorScheme.surfaceContainerLowest

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(surfaceBg)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val floorY = size.height * 0.88f
                drawBlueprintBackdrop(gridColor, floorColor, floorY)
                drawExerciseChoreography(
                    type = exercise.animationType,
                    t = tempo.progress,
                    isEccentric = tempo.isEccentric,
                    floorY = floorY,
                    bodyColor = bodyColor,
                    limbBackColor = limbBackColor,
                    primaryAccent = primaryAccent,
                    secondaryAccent = secondaryAccent,
                    equipmentColor = equipmentColor,
                    plateColor = plateColor
                )
            }

            // Live Phase Pill (Top-Left)
            Surface(
                color = if (tempo.isEccentric) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f)
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f)
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (tempo.isEccentric) secondaryAccent else primaryAccent)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (tempo.isEccentric) exercise.eccentricNote else exercise.concentricNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (tempo.isEccentric) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Muscle Badge (Top-Right)
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Text(
                    text = exercise.primaryMuscle.labelEs.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = primaryAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        if (showControls) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("anim_play_pause_${exercise.id}")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pausar animación" else "Reproducir animación",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPlaying) "Animación técnica" else "Pausado",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    onClick = { slowMotion = !slowMotion },
                    shape = RoundedCornerShape(50),
                    color = if (slowMotion) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    modifier = Modifier.testTag("anim_speed_toggle_${exercise.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = "Cambiar velocidad",
                            tint = if (slowMotion) primaryAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (slowMotion) "0.5x Lento" else "1.0x Normal",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (slowMotion) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseMiniThumbnail(
    animationType: ExerciseAnimationType,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mini_$animationType")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mini_phase_$animationType"
    )
    val tempo = computeHypertrophyTempo(phase)
    val primaryAccent = MaterialTheme.colorScheme.primary
    val secondaryAccent = MaterialTheme.colorScheme.secondary
    val bodyColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
    val limbBackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.40f)
    val equipmentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.50f)
    val plateColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val gridColor = Color.Transparent
    val floorColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

    Canvas(modifier = modifier) {
        val floorY = size.height * 0.88f
        drawBlueprintBackdrop(gridColor, floorColor, floorY)
        drawExerciseChoreography(
            type = animationType,
            t = tempo.progress,
            isEccentric = tempo.isEccentric,
            floorY = floorY,
            bodyColor = bodyColor,
            limbBackColor = limbBackColor,
            primaryAccent = primaryAccent,
            secondaryAccent = secondaryAccent,
            equipmentColor = equipmentColor,
            plateColor = plateColor
        )
    }
}

private fun DrawScope.drawExerciseChoreography(
    type: ExerciseAnimationType,
    t: Float,
    isEccentric: Boolean,
    floorY: Float,
    bodyColor: Color,
    limbBackColor: Color,
    primaryAccent: Color,
    secondaryAccent: Color,
    equipmentColor: Color,
    plateColor: Color
) {
    val w = size.width
    val h = size.height
    val limb = size.minDimension * 0.056f
    val headR = size.minDimension * 0.062f
    val glowIntensity = if (isEccentric) t else (1f - t * 0.4f)
    val arrowColor = if (isEccentric) secondaryAccent else primaryAccent

    when (type) {
        ExerciseAnimationType.BENCH_PRESS -> {
            val benchY = floorY - h * 0.22f
            drawBench(Offset(w * 0.24f, benchY), Offset(w * 0.72f, benchY), floorY, equipmentColor, equipmentColor)
            val shoulder = Offset(w * 0.36f, benchY - limb * 0.5f)
            val hip = Offset(w * 0.56f, benchY - limb * 0.4f)
            val knee = Offset(w * 0.72f, benchY + h * 0.02f)
            val foot = Offset(w * 0.75f, floorY - limb * 0.25f)
            val head = Offset(w * 0.25f, benchY - headR * 0.9f)

            drawMuscleGlow(Offset(shoulder.x + w * 0.03f, shoulder.y - h * 0.03f), size.minDimension * 0.14f, primaryAccent, glowIntensity)
            drawLimb(hip, knee, limb, limbBackColor)
            drawLimb(knee, foot, limb * 0.85f, limbBackColor)
            drawLimb(shoulder, hip, limb * 1.25f, bodyColor, primaryAccent, glowIntensity * 0.7f)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)

            val handTop = Offset(w * 0.38f, benchY - h * 0.34f)
            val handBot = Offset(w * 0.40f, benchY - h * 0.12f)
            val hand = lerpOffset(handTop, handBot, t)
            val elbow = Offset(shoulder.x + (hand.x - shoulder.x) * 0.45f, lerpOffset(Offset(0f, shoulder.y + h * 0.02f), Offset(0f, shoulder.y + h * 0.14f), t).y)
            drawLimb(shoulder, elbow, limb * 0.85f, bodyColor)
            drawLimb(elbow, hand, limb * 0.78f, bodyColor)
            drawBarbellSide(hand, size.minDimension * 0.095f, plateColor, primaryAccent)
            drawMotionArrow(
                if (isEccentric) Offset(w * 0.52f, handTop.y) else Offset(w * 0.52f, handBot.y),
                if (isEccentric) Offset(w * 0.52f, handBot.y) else Offset(w * 0.52f, handTop.y),
                arrowColor
            )
        }

        ExerciseAnimationType.INCLINE_DUMBBELL_PRESS -> {
            val seatPivot = Offset(w * 0.46f, floorY - h * 0.20f)
            val backTop = Offset(w * 0.28f, floorY - h * 0.44f)
            val seatFront = Offset(w * 0.62f, floorY - h * 0.18f)
            drawLine(equipmentColor, Offset(w * 0.34f, floorY - h * 0.36f), Offset(w * 0.34f, floorY), limb * 0.45f, StrokeCap.Round)
            drawLine(equipmentColor, seatPivot, Offset(seatPivot.x, floorY), limb * 0.45f, StrokeCap.Round)
            drawLine(equipmentColor, backTop, seatPivot, limb * 0.75f, StrokeCap.Round)
            drawLine(equipmentColor, seatPivot, seatFront, limb * 0.75f, StrokeCap.Round)

            val hip = Offset(seatPivot.x + w * 0.02f, seatPivot.y - limb * 0.6f)
            val shoulder = Offset(w * 0.36f, floorY - h * 0.40f)
            val head = Offset(w * 0.29f, floorY - h * 0.51f)
            val knee = Offset(w * 0.65f, floorY - h * 0.18f)
            val foot = Offset(w * 0.69f, floorY - limb * 0.25f)

            drawMuscleGlow(Offset(shoulder.x + w * 0.03f, shoulder.y), size.minDimension * 0.14f, primaryAccent, glowIntensity)
            drawLimb(hip, knee, limb, limbBackColor)
            drawLimb(knee, foot, limb * 0.85f, limbBackColor)
            drawLimb(shoulder, hip, limb * 1.25f, bodyColor, primaryAccent, glowIntensity * 0.7f)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)

            val handTop = Offset(w * 0.41f, floorY - h * 0.68f)
            val handBot = Offset(w * 0.44f, floorY - h * 0.44f)
            val hand = lerpOffset(handTop, handBot, t)
            val elbow = Offset(shoulder.x + w * 0.02f, lerpOffset(Offset(0f, shoulder.y - h * 0.10f), Offset(0f, shoulder.y + h * 0.06f), t).y)
            drawLimb(shoulder, elbow, limb * 0.85f, bodyColor)
            drawLimb(elbow, hand, limb * 0.78f, bodyColor)
            drawDumbbell(hand, bodyColor, plateColor, primaryAccent, 1.35f)
            drawMotionArrow(
                if (isEccentric) Offset(w * 0.56f, handTop.y) else Offset(w * 0.56f, handBot.y),
                if (isEccentric) Offset(w * 0.56f, handBot.y) else Offset(w * 0.56f, handTop.y),
                arrowColor
            )
        }

        ExerciseAnimationType.CABLE_FLY -> {
            // Front view dual pulley
            val towerL = w * 0.14f
            val towerR = w * 0.86f
            drawLine(equipmentColor, Offset(towerL, h * 0.12f), Offset(towerL, floorY), limb * 0.5f, StrokeCap.Round)
            drawLine(equipmentColor, Offset(towerR, h * 0.12f), Offset(towerR, floorY), limb * 0.5f, StrokeCap.Round)

            val cx = w * 0.5f
            val hip = Offset(cx, floorY - h * 0.36f)
            val shoulderL = Offset(cx - w * 0.09f, floorY - h * 0.60f)
            val shoulderR = Offset(cx + w * 0.09f, floorY - h * 0.60f)
            val head = Offset(cx, floorY - h * 0.71f)

            drawMuscleGlow(Offset(cx, floorY - h * 0.55f), size.minDimension * 0.15f, primaryAccent, glowIntensity)
            drawLimb(hip, Offset(cx - w * 0.08f, floorY - limb * 0.3f), limb * 0.9f, limbBackColor)
            drawLimb(hip, Offset(cx + w * 0.08f, floorY - limb * 0.3f), limb * 0.9f, limbBackColor)
            drawLimb(Offset(cx, floorY - h * 0.60f), hip, limb * 1.35f, bodyColor, primaryAccent, glowIntensity * 0.8f)
            drawLimb(shoulderL, shoulderR, limb * 1.0f, bodyColor)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)

            val handL = lerpOffset(Offset(cx - w * 0.02f, floorY - h * 0.49f), Offset(cx - w * 0.25f, floorY - h * 0.56f), t)
            val handR = lerpOffset(Offset(cx + w * 0.02f, floorY - h * 0.49f), Offset(cx + w * 0.25f, floorY - h * 0.56f), t)
            val elbowL = lerpOffset(shoulderL, handL, 0.52f) + Offset(-w * 0.03f, h * 0.04f)
            val elbowR = lerpOffset(shoulderR, handR, 0.52f) + Offset(w * 0.03f, h * 0.04f)

            drawLine(secondaryAccent.copy(alpha = 0.6f), Offset(towerL, h * 0.26f), handL, 2.5f)
            drawLine(secondaryAccent.copy(alpha = 0.6f), Offset(towerR, h * 0.26f), handR, 2.5f)
            drawLimb(shoulderL, elbowL, limb * 0.78f, bodyColor)
            drawLimb(elbowL, handL, limb * 0.72f, bodyColor)
            drawLimb(shoulderR, elbowR, limb * 0.78f, bodyColor)
            drawLimb(elbowR, handR, limb * 0.72f, bodyColor)
            drawJoint(handL, limb * 0.45f, primaryAccent)
            drawJoint(handR, limb * 0.45f, primaryAccent)
        }

        ExerciseAnimationType.DIPS -> {
            val barY = floorY - h * 0.44f
            drawLine(equipmentColor, Offset(w * 0.32f, barY), Offset(w * 0.62f, barY), limb * 0.55f, StrokeCap.Round)
            drawLine(equipmentColor, Offset(w * 0.36f, barY), Offset(w * 0.36f, floorY), limb * 0.5f, StrokeCap.Round)
            drawLine(equipmentColor, Offset(w * 0.58f, barY), Offset(w * 0.58f, floorY), limb * 0.5f, StrokeCap.Round)

            val hand = Offset(w * 0.47f, barY)
            val shoulder = lerpOffset(Offset(w * 0.50f, barY - h * 0.20f), Offset(w * 0.54f, barY - h * 0.04f), t)
            val hip = Offset(shoulder.x - w * 0.04f, shoulder.y + h * 0.22f)
            val knee = Offset(hip.x + w * 0.04f, hip.y + h * 0.14f)
            val foot = Offset(knee.x - w * 0.06f, knee.y + h * 0.10f)
            val head = Offset(shoulder.x + w * 0.04f, shoulder.y - headR * 1.3f)
            val elbow = Offset(w * 0.41f, lerpOffset(Offset(0f, barY - h * 0.10f), Offset(0f, barY - h * 0.15f), t).y)

            drawMuscleGlow(shoulder, size.minDimension * 0.14f, primaryAccent, glowIntensity)
            drawLimb(hip, knee, limb * 0.9f, limbBackColor)
            drawLimb(knee, foot, limb * 0.8f, limbBackColor)
            drawLimb(shoulder, hip, limb * 1.2f, bodyColor, primaryAccent, glowIntensity * 0.75f)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)
            drawLimb(shoulder, elbow, limb * 0.82f, bodyColor)
            drawLimb(elbow, hand, limb * 0.76f, bodyColor)
            drawJoint(hand, limb * 0.42f, primaryAccent)
            drawMotionArrow(
                if (isEccentric) Offset(w * 0.70f, barY - h * 0.22f) else Offset(w * 0.70f, barY - h * 0.04f),
                if (isEccentric) Offset(w * 0.70f, barY - h * 0.04f) else Offset(w * 0.70f, barY - h * 0.22f),
                arrowColor
            )
        }

        ExerciseAnimationType.PULL_UP -> {
            val barY = h * 0.14f
            drawLine(equipmentColor, Offset(w * 0.22f, barY), Offset(w * 0.78f, barY), limb * 0.55f, StrokeCap.Round)
            val cx = w * 0.5f
            val handL = Offset(cx - w * 0.16f, barY)
            val handR = Offset(cx + w * 0.16f, barY)

            // t = 0 top (chin over bar), t = 1 bottom (hanging extended)
            val drop = t * h * 0.26f
            val shoulderL = Offset(cx - w * 0.09f, barY + h * 0.09f + drop)
            val shoulderR = Offset(cx + w * 0.09f, barY + h * 0.09f + drop)
            val hip = Offset(cx, shoulderL.y + h * 0.24f)
            val knee = Offset(cx, hip.y + h * 0.18f)
            val foot = Offset(cx, knee.y + h * 0.14f)
            val head = Offset(cx, shoulderL.y - headR * 1.15f)

            drawMuscleGlow(Offset(cx, shoulderL.y + h * 0.08f), size.minDimension * 0.17f, primaryAccent, 1f - t * 0.5f)
            val elbowL = lerpOffset(Offset(cx - w * 0.19f, shoulderL.y + h * 0.05f), lerpOffset(shoulderL, handL, 0.5f), t)
            val elbowR = lerpOffset(Offset(cx + w * 0.19f, shoulderR.y + h * 0.05f), lerpOffset(shoulderR, handR, 0.5f), t)

            drawLimb(hip, knee, limb * 0.9f, limbBackColor)
            drawLimb(knee, foot, limb * 0.8f, limbBackColor)
            drawLimb(Offset(cx, shoulderL.y), hip, limb * 1.35f, bodyColor, primaryAccent, 1f - t * 0.4f)
            drawLimb(shoulderL, shoulderR, limb * 1.0f, bodyColor)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)
            drawLimb(shoulderL, elbowL, limb * 0.8f, bodyColor)
            drawLimb(elbowL, handL, limb * 0.74f, bodyColor)
            drawLimb(shoulderR, elbowR, limb * 0.8f, bodyColor)
            drawLimb(elbowR, handR, limb * 0.74f, bodyColor)
            drawJoint(handL, limb * 0.4f, primaryAccent)
            drawJoint(handR, limb * 0.4f, primaryAccent)
        }

        ExerciseAnimationType.BARBELL_ROW -> {
            val ankle = Offset(w * 0.42f, floorY - limb * 0.3f)
            val knee = Offset(w * 0.47f, floorY - h * 0.22f)
            val hip = Offset(w * 0.36f, floorY - h * 0.44f)
            val shoulder = Offset(w * 0.57f, floorY - h * 0.58f)
            val head = Offset(w * 0.65f, floorY - h * 0.64f)

            drawMuscleGlow(lerpOffset(shoulder, hip, 0.35f), size.minDimension * 0.16f, primaryAccent, 1f - t * 0.5f)
            drawLimb(hip, knee, limb, limbBackColor)
            drawLimb(knee, ankle, limb * 0.88f, limbBackColor)
            drawLimb(shoulder, hip, limb * 1.25f, bodyColor, primaryAccent, 1f - t * 0.4f)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)

            val handTop = Offset(w * 0.48f, floorY - h * 0.40f) // pulled to belly
            val handBot = Offset(w * 0.57f, floorY - h * 0.22f) // hanging extended
            val hand = lerpOffset(handTop, handBot, t)
            val elbow = lerpOffset(Offset(w * 0.44f, floorY - h * 0.60f), lerpOffset(shoulder, handBot, 0.5f), t)
            drawLimb(shoulder, elbow, limb * 0.82f, bodyColor)
            drawLimb(elbow, hand, limb * 0.76f, bodyColor)
            drawBarbellSide(hand, size.minDimension * 0.095f, plateColor, primaryAccent)
            drawMotionArrow(
                if (isEccentric) Offset(w * 0.70f, handTop.y) else Offset(w * 0.70f, handBot.y),
                if (isEccentric) Offset(w * 0.70f, handBot.y) else Offset(w * 0.70f, handTop.y),
                arrowColor
            )
        }

        ExerciseAnimationType.LAT_PULLDOWN -> {
            val seatY = floorY - h * 0.22f
            drawBench(Offset(w * 0.38f, seatY), Offset(w * 0.58f, seatY), floorY, equipmentColor, equipmentColor)
            val pulleyTop = Offset(w * 0.48f, h * 0.08f)
            drawLine(equipmentColor, Offset(w * 0.28f, h * 0.08f), Offset(w * 0.68f, h * 0.08f), limb * 0.45f, StrokeCap.Round)

            val cx = w * 0.48f
            val hip = Offset(cx, seatY - limb * 0.4f)
            val shoulderL = Offset(cx - w * 0.09f, seatY - h * 0.30f)
            val shoulderR = Offset(cx + w * 0.09f, seatY - h * 0.30f)
            val head = Offset(cx, seatY - h * 0.41f)

            drawMuscleGlow(Offset(cx, seatY - h * 0.22f), size.minDimension * 0.16f, primaryAccent, 1f - t * 0.4f)
            drawLimb(hip, Offset(cx - w * 0.10f, floorY - limb * 0.3f), limb * 0.85f, limbBackColor)
            drawLimb(hip, Offset(cx + w * 0.10f, floorY - limb * 0.3f), limb * 0.85f, limbBackColor)
            drawLimb(Offset(cx, seatY - h * 0.30f), hip, limb * 1.3f, bodyColor, primaryAccent, 1f - t * 0.4f)
            drawLimb(shoulderL, shoulderR, limb * 0.95f, bodyColor)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)

            // t = 0 bar at chest, t = 1 bar high stretched
            val barY = lerpOffset(Offset(0f, seatY - h * 0.28f), Offset(0f, h * 0.20f), t).y
            val handL = Offset(cx - w * 0.17f, barY)
            val handR = Offset(cx + w * 0.17f, barY)
            drawLine(secondaryAccent.copy(alpha = 0.65f), pulleyTop, Offset(cx, barY), 2.5f)
            drawLine(plateColor, Offset(handL.x - w * 0.05f, barY), Offset(handR.x + w * 0.05f, barY), limb * 0.42f, StrokeCap.Round)

            val elbowL = lerpOffset(Offset(cx - w * 0.18f, seatY - h * 0.14f), lerpOffset(shoulderL, handL, 0.48f), t)
            val elbowR = lerpOffset(Offset(cx + w * 0.18f, seatY - h * 0.14f), lerpOffset(shoulderR, handR, 0.48f), t)
            drawLimb(shoulderL, elbowL, limb * 0.78f, bodyColor)
            drawLimb(elbowL, handL, limb * 0.72f, bodyColor)
            drawLimb(shoulderR, elbowR, limb * 0.78f, bodyColor)
            drawLimb(elbowR, handR, limb * 0.72f, bodyColor)
        }

        ExerciseAnimationType.SEATED_CABLE_ROW -> {
            val seatY = floorY - h * 0.20f
            drawBench(Offset(w * 0.22f, seatY), Offset(w * 0.48f, seatY), floorY, equipmentColor, equipmentColor)
            val pulley = Offset(w * 0.84f, seatY - h * 0.05f)
            drawLine(equipmentColor, Offset(w * 0.84f, h * 0.22f), Offset(w * 0.84f, floorY), limb * 0.5f, StrokeCap.Round)

            val hip = Offset(w * 0.34f, seatY - limb * 0.45f)
            val shoulder = lerpOffset(Offset(w * 0.30f, seatY - h * 0.32f), Offset(w * 0.42f, seatY - h * 0.28f), t)
            val head = Offset(shoulder.x, shoulder.y - headR * 1.45f)
            val knee = Offset(w * 0.55f, seatY - h * 0.02f)
            val foot = Offset(w * 0.75f, seatY - h * 0.05f)

            drawMuscleGlow(lerpOffset(shoulder, hip, 0.35f), size.minDimension * 0.15f, primaryAccent, 1f - t * 0.4f)
            drawLimb(hip, knee, limb * 0.95f, limbBackColor)
            drawLimb(knee, foot, limb * 0.85f, limbBackColor)
            drawLimb(shoulder, hip, limb * 1.25f, bodyColor, primaryAccent, 1f - t * 0.4f)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)

            val hand = lerpOffset(Offset(w * 0.38f, seatY - h * 0.14f), Offset(w * 0.62f, seatY - h * 0.16f), t)
            val elbow = lerpOffset(Offset(w * 0.20f, seatY - h * 0.15f), lerpOffset(shoulder, hand, 0.5f), t)
            drawLine(secondaryAccent.copy(alpha = 0.7f), pulley, hand, 2.5f)
            drawLimb(shoulder, elbow, limb * 0.82f, bodyColor)
            drawLimb(elbow, hand, limb * 0.76f, bodyColor)
            drawJoint(hand, limb * 0.42f, primaryAccent)
        }

        ExerciseAnimationType.BARBELL_SQUAT -> {
            val ankle = Offset(w * 0.46f, floorY - limb * 0.3f)
            val knee = lerpOffset(Offset(w * 0.48f, floorY - h * 0.24f), Offset(w * 0.60f, floorY - h * 0.24f), t)
            val hip = lerpOffset(Offset(w * 0.44f, floorY - h * 0.46f), Offset(w * 0.34f, floorY - h * 0.23f), t)
            val shoulder = lerpOffset(Offset(w * 0.46f, floorY - h * 0.72f), Offset(w * 0.49f, floorY - h * 0.47f), t)
            val head = Offset(shoulder.x + w * 0.03f, shoulder.y - headR * 1.35f)

            drawMuscleGlow(lerpOffset(hip, knee, 0.45f), size.minDimension * 0.16f, primaryAccent, glowIntensity)
            drawLimb(hip, knee, limb * 1.15f, bodyColor, primaryAccent, glowIntensity)
            drawLimb(knee, ankle, limb * 0.92f, bodyColor)
            drawLimb(shoulder, hip, limb * 1.25f, bodyColor)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)

            val hand = Offset(shoulder.x - w * 0.02f, shoulder.y - limb * 0.2f)
            val elbow = Offset(shoulder.x - w * 0.07f, shoulder.y + h * 0.08f)
            drawLimb(shoulder, elbow, limb * 0.75f, limbBackColor)
            drawLimb(elbow, hand, limb * 0.70f, limbBackColor)
            drawBarbellSide(hand, size.minDimension * 0.105f, plateColor, primaryAccent)
            drawMotionArrow(
                if (isEccentric) Offset(w * 0.72f, floorY - h * 0.68f) else Offset(w * 0.72f, floorY - h * 0.44f),
                if (isEccentric) Offset(w * 0.72f, floorY - h * 0.44f) else Offset(w * 0.72f, floorY - h * 0.68f),
                arrowColor
            )
        }

        ExerciseAnimationType.ROMANIAN_DEADLIFT -> {
            val ankle = Offset(w * 0.48f, floorY - limb * 0.3f)
            val knee = lerpOffset(Offset(w * 0.48f, floorY - h * 0.24f), Offset(w * 0.46f, floorY - h * 0.24f), t)
            val hip = lerpOffset(Offset(w * 0.46f, floorY - h * 0.46f), Offset(w * 0.32f, floorY - h * 0.43f), t)
            val shoulder = lerpOffset(Offset(w * 0.48f, floorY - h * 0.72f), Offset(w * 0.62f, floorY - h * 0.46f), t)
            val head = lerpOffset(
                Offset(shoulder.x + w * 0.02f, shoulder.y - headR * 1.35f),
                Offset(shoulder.x + w * 0.08f, shoulder.y - headR * 0.6f),
                t
            )

            drawMuscleGlow(lerpOffset(hip, knee, 0.5f), size.minDimension * 0.16f, primaryAccent, glowIntensity)
            drawLimb(hip, knee, limb * 1.08f, bodyColor, primaryAccent, glowIntensity)
            drawLimb(knee, ankle, limb * 0.90f, bodyColor)
            drawLimb(shoulder, hip, limb * 1.25f, bodyColor)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)

            val hand = Offset(shoulder.x - w * 0.03f, lerpOffset(Offset(0f, hip.y + h * 0.06f), Offset(0f, floorY - h * 0.20f), t).y)
            drawLimb(shoulder, hand, limb * 0.78f, bodyColor)
            drawBarbellSide(hand, size.minDimension * 0.10f, plateColor, primaryAccent)
        }

        ExerciseAnimationType.LEG_PRESS -> {
            // 45 degree angled sled
            val seat = Offset(w * 0.24f, floorY - h * 0.18f)
            val backTop = Offset(w * 0.15f, floorY - h * 0.44f)
            drawLine(equipmentColor, backTop, seat, limb * 0.7f, StrokeCap.Round)
            drawLine(equipmentColor, Offset(w * 0.34f, floorY - h * 0.22f), Offset(w * 0.80f, h * 0.18f), limb * 0.35f, StrokeCap.Round)

            val hip = Offset(seat.x + w * 0.04f, seat.y - limb * 0.4f)
            val shoulder = Offset(backTop.x + w * 0.04f, backTop.y + limb * 0.4f)
            val head = Offset(shoulder.x - w * 0.03f, shoulder.y - headR * 1.3f)

            val footTop = Offset(w * 0.72f, h * 0.26f)
            val footBot = Offset(w * 0.52f, h * 0.46f)
            val foot = lerpOffset(footTop, footBot, t)
            val knee = lerpOffset(Offset(w * 0.50f, h * 0.46f), Offset(w * 0.34f, h * 0.44f), t)

            drawMuscleGlow(lerpOffset(hip, knee, 0.5f), size.minDimension * 0.15f, primaryAccent, glowIntensity)
            drawLimb(hip, knee, limb * 1.1f, bodyColor, primaryAccent, glowIntensity)
            drawLimb(knee, foot, limb * 0.92f, bodyColor)
            drawLimb(shoulder, hip, limb * 1.25f, bodyColor)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)

            // Sled plate
            drawLine(plateColor, Offset(foot.x - w * 0.05f, foot.y - h * 0.10f), Offset(foot.x + w * 0.06f, foot.y + h * 0.08f), limb * 0.85f, StrokeCap.Round)
            drawBarbellSide(Offset(foot.x + w * 0.06f, foot.y - h * 0.04f), size.minDimension * 0.075f, plateColor, primaryAccent)
        }

        ExerciseAnimationType.LEG_CURL -> {
            val seatY = floorY - h * 0.26f
            drawBench(Offset(w * 0.24f, seatY), Offset(w * 0.54f, seatY), floorY, equipmentColor, equipmentColor)
            val hip = Offset(w * 0.34f, seatY - limb * 0.45f)
            val shoulder = Offset(w * 0.28f, seatY - h * 0.30f)
            val head = Offset(shoulder.x, shoulder.y - headR * 1.4f)
            val knee = Offset(w * 0.56f, seatY - limb * 0.35f)

            // t = 0 curled under bench, t = 1 extended straight
            val ankleCurled = Offset(w * 0.48f, floorY - h * 0.05f)
            val ankleExtended = Offset(w * 0.78f, seatY - limb * 0.1f)
            val ankle = lerpOffset(ankleCurled, ankleExtended, t)

            drawMuscleGlow(lerpOffset(hip, knee, 0.5f), size.minDimension * 0.14f, primaryAccent, 1f - t * 0.4f)
            drawLimb(hip, knee, limb * 1.05f, bodyColor, primaryAccent, 1f - t * 0.4f)
            drawLimb(knee, ankle, limb * 0.9f, bodyColor)
            drawLimb(shoulder, hip, limb * 1.25f, bodyColor)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)
            drawLine(equipmentColor, knee, ankle, 3f)
            drawCircle(primaryAccent, limb * 0.55f, ankle)
        }

        ExerciseAnimationType.CALF_RAISE -> {
            val blockTop = floorY - h * 0.10f
            drawRoundRect(
                color = equipmentColor,
                topLeft = Offset(w * 0.40f, blockTop),
                size = Size(w * 0.20f, h * 0.10f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // t = 0 peak tiptoe, t = 1 deep heel drop
            val heelY = lerpOffset(Offset(0f, blockTop - h * 0.12f), Offset(0f, blockTop + h * 0.06f), t).y
            val bodyLift = blockTop - heelY
            val toe = Offset(w * 0.54f, blockTop)
            val ankle = Offset(w * 0.46f, heelY)
            val knee = Offset(w * 0.48f, floorY - h * 0.34f - bodyLift * 0.7f)
            val hip = Offset(w * 0.47f, floorY - h * 0.54f - bodyLift * 0.7f)
            val shoulder = Offset(w * 0.48f, floorY - h * 0.76f - bodyLift * 0.7f)
            val head = Offset(shoulder.x, shoulder.y - headR * 1.35f)

            drawMuscleGlow(lerpOffset(knee, ankle, 0.45f), size.minDimension * 0.13f, primaryAccent, 1f - t * 0.3f)
            drawLimb(ankle, toe, limb * 0.75f, bodyColor)
            drawLimb(knee, ankle, limb * 0.95f, bodyColor, primaryAccent, 1f - t * 0.3f)
            drawLimb(hip, knee, limb * 1.05f, bodyColor)
            drawLimb(shoulder, hip, limb * 1.2f, bodyColor)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)
        }

        ExerciseAnimationType.OVERHEAD_PRESS -> {
            val cx = w * 0.5f
            val hip = Offset(cx, floorY - h * 0.38f)
            val shoulderL = Offset(cx - w * 0.09f, floorY - h * 0.62f)
            val shoulderR = Offset(cx + w * 0.09f, floorY - h * 0.62f)
            val head = Offset(cx, floorY - h * 0.73f)

            drawMuscleGlow(shoulderL, size.minDimension * 0.11f, primaryAccent, 1f - t * 0.3f)
            drawMuscleGlow(shoulderR, size.minDimension * 0.11f, primaryAccent, 1f - t * 0.3f)
            drawLimb(hip, Offset(cx - w * 0.07f, floorY - limb * 0.3f), limb * 0.92f, limbBackColor)
            drawLimb(hip, Offset(cx + w * 0.07f, floorY - limb * 0.3f), limb * 0.92f, limbBackColor)
            drawLimb(Offset(cx, floorY - h * 0.62f), hip, limb * 1.3f, bodyColor)
            drawLimb(shoulderL, shoulderR, limb, bodyColor)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)

            // t = 0 bar overhead, t = 1 bar at collarbone
            val barY = lerpOffset(Offset(0f, h * 0.10f), Offset(0f, floorY - h * 0.60f), t).y
            val handL = Offset(cx - w * 0.13f, barY)
            val handR = Offset(cx + w * 0.13f, barY)
            val elbowL = lerpOffset(Offset(cx - w * 0.12f, h * 0.24f), Offset(cx - w * 0.14f, floorY - h * 0.50f), t)
            val elbowR = lerpOffset(Offset(cx + w * 0.12f, h * 0.24f), Offset(cx + w * 0.14f, floorY - h * 0.50f), t)

            drawLimb(shoulderL, elbowL, limb * 0.78f, bodyColor, primaryAccent, 1f - t * 0.4f)
            drawLimb(elbowL, handL, limb * 0.72f, bodyColor)
            drawLimb(shoulderR, elbowR, limb * 0.78f, bodyColor, primaryAccent, 1f - t * 0.4f)
            drawLimb(elbowR, handR, limb * 0.72f, bodyColor)
            drawBarbellFront(handL, handR, bodyColor, plateColor, primaryAccent)
        }

        ExerciseAnimationType.LATERAL_RAISE -> {
            val cx = w * 0.5f
            val hip = Offset(cx, floorY - h * 0.36f)
            val shoulderL = Offset(cx - w * 0.09f, floorY - h * 0.60f)
            val shoulderR = Offset(cx + w * 0.09f, floorY - h * 0.60f)
            val head = Offset(cx, floorY - h * 0.71f)

            val raiseLevel = 1f - t // t=0 top (arms out), t=1 bottom (at sides)
            drawMuscleGlow(shoulderL, size.minDimension * 0.12f, primaryAccent, raiseLevel)
            drawMuscleGlow(shoulderR, size.minDimension * 0.12f, primaryAccent, raiseLevel)

            drawLimb(hip, Offset(cx - w * 0.07f, floorY - limb * 0.3f), limb * 0.9f, limbBackColor)
            drawLimb(hip, Offset(cx + w * 0.07f, floorY - limb * 0.3f), limb * 0.9f, limbBackColor)
            drawLimb(Offset(cx, floorY - h * 0.60f), hip, limb * 1.3f, bodyColor)
            drawLimb(shoulderL, shoulderR, limb, bodyColor)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)

            val handL = lerpOffset(Offset(cx - w * 0.34f, shoulderL.y + h * 0.02f), Offset(cx - w * 0.14f, hip.y + h * 0.02f), t)
            val handR = lerpOffset(Offset(cx + w * 0.34f, shoulderR.y + h * 0.02f), Offset(cx + w * 0.14f, hip.y + h * 0.02f), t)
            val elbowL = lerpOffset(shoulderL, handL, 0.5f)
            val elbowR = lerpOffset(shoulderR, handR, 0.5f)
            drawLimb(shoulderL, elbowL, limb * 0.76f, bodyColor, primaryAccent, raiseLevel)
            drawLimb(elbowL, handL, limb * 0.70f, bodyColor)
            drawLimb(shoulderR, elbowR, limb * 0.76f, bodyColor, primaryAccent, raiseLevel)
            drawLimb(elbowR, handR, limb * 0.70f, bodyColor)
            drawDumbbell(handL, bodyColor, plateColor, primaryAccent)
            drawDumbbell(handR, bodyColor, plateColor, primaryAccent)
        }

        ExerciseAnimationType.FACE_PULL -> {
            val pulley = Offset(w * 0.80f, h * 0.25f)
            drawLine(equipmentColor, Offset(w * 0.80f, h * 0.10f), Offset(w * 0.80f, floorY), limb * 0.5f, StrokeCap.Round)

            val hip = Offset(w * 0.34f, floorY - h * 0.36f)
            val shoulder = Offset(w * 0.33f, floorY - h * 0.60f)
            val head = Offset(w * 0.34f, floorY - h * 0.72f)
            drawMuscleGlow(shoulder, size.minDimension * 0.13f, primaryAccent, 1f - t * 0.4f)
            drawLimb(hip, Offset(w * 0.29f, floorY - limb * 0.3f), limb * 0.9f, limbBackColor)
            drawLimb(hip, Offset(w * 0.40f, floorY - limb * 0.3f), limb * 0.9f, limbBackColor)
            drawLimb(shoulder, hip, limb * 1.25f, bodyColor)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)

            val hand = lerpOffset(Offset(w * 0.37f, h * 0.26f), Offset(w * 0.60f, h * 0.28f), t)
            val elbow = lerpOffset(Offset(w * 0.24f, h * 0.28f), lerpOffset(shoulder, hand, 0.5f), t)
            drawLine(secondaryAccent.copy(alpha = 0.7f), pulley, hand, 2.5f)
            drawLimb(shoulder, elbow, limb * 0.78f, bodyColor, primaryAccent, 1f - t * 0.4f)
            drawLimb(elbow, hand, limb * 0.72f, bodyColor)
            drawJoint(hand, limb * 0.4f, primaryAccent)
        }

        ExerciseAnimationType.BARBELL_CURL, ExerciseAnimationType.HAMMER_CURL -> {
            val ankle = Offset(w * 0.46f, floorY - limb * 0.3f)
            val knee = Offset(w * 0.47f, floorY - h * 0.23f)
            val hip = Offset(w * 0.46f, floorY - h * 0.44f)
            val shoulder = Offset(w * 0.46f, floorY - h * 0.70f)
            val head = Offset(w * 0.47f, floorY - h * 0.81f)
            val elbow = Offset(w * 0.48f, floorY - h * 0.50f)

            drawMuscleGlow(lerpOffset(shoulder, elbow, 0.5f), size.minDimension * 0.12f, primaryAccent, 1f - t * 0.4f)
            drawLimb(hip, knee, limb * 0.95f, limbBackColor)
            drawLimb(knee, ankle, limb * 0.85f, limbBackColor)
            drawLimb(shoulder, hip, limb * 1.25f, bodyColor)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)

            // Arc from curled (t=0) to extended down (t=1)
            val angle = lerpOffset(Offset(-1.15f, 0f), Offset(1.35f, 0f), t).x
            val forearmLen = h * 0.21f
            val hand = Offset(elbow.x + forearmLen * cos(angle), elbow.y + forearmLen * sin(angle))
            drawLimb(shoulder, elbow, limb * 0.86f, bodyColor, primaryAccent, 1f - t * 0.35f)
            drawLimb(elbow, hand, limb * 0.76f, bodyColor)
            if (type == ExerciseAnimationType.BARBELL_CURL) {
                drawBarbellSide(hand, size.minDimension * 0.075f, plateColor, primaryAccent)
            } else {
                drawDumbbell(hand, bodyColor, plateColor, primaryAccent, 1.25f)
            }
        }

        ExerciseAnimationType.TRICEPS_PUSHDOWN -> {
            val pulley = Offset(w * 0.64f, h * 0.12f)
            drawLine(equipmentColor, Offset(w * 0.64f, h * 0.08f), Offset(w * 0.64f, floorY), limb * 0.5f, StrokeCap.Round)

            val hip = Offset(w * 0.40f, floorY - h * 0.40f)
            val shoulder = Offset(w * 0.44f, floorY - h * 0.66f)
            val head = Offset(w * 0.46f, floorY - h * 0.78f)
            val elbow = Offset(w * 0.48f, floorY - h * 0.48f)

            drawMuscleGlow(lerpOffset(shoulder, elbow, 0.5f), size.minDimension * 0.12f, primaryAccent, 1f - t * 0.4f)
            drawLimb(hip, Offset(w * 0.37f, floorY - limb * 0.3f), limb * 0.9f, limbBackColor)
            drawLimb(shoulder, hip, limb * 1.25f, bodyColor)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)

            // t=0 extended down, t=1 flexed up
            val angle = lerpOffset(Offset(1.35f, 0f), Offset(-0.55f, 0f), t).x
            val forearmLen = h * 0.21f
            val hand = Offset(elbow.x + forearmLen * cos(angle), elbow.y + forearmLen * sin(angle))
            drawLine(secondaryAccent.copy(alpha = 0.7f), pulley, hand, 2.5f)
            drawLimb(shoulder, elbow, limb * 0.85f, bodyColor, primaryAccent, 1f - t * 0.35f)
            drawLimb(elbow, hand, limb * 0.75f, bodyColor)
            drawJoint(hand, limb * 0.4f, primaryAccent)
        }

        ExerciseAnimationType.SKULL_CRUSHER -> {
            val benchY = floorY - h * 0.22f
            drawBench(Offset(w * 0.24f, benchY), Offset(w * 0.72f, benchY), floorY, equipmentColor, equipmentColor)
            val shoulder = Offset(w * 0.36f, benchY - limb * 0.5f)
            val hip = Offset(w * 0.56f, benchY - limb * 0.4f)
            val knee = Offset(w * 0.72f, benchY + h * 0.02f)
            val foot = Offset(w * 0.75f, floorY - limb * 0.25f)
            val head = Offset(w * 0.25f, benchY - headR * 0.9f)

            drawMuscleGlow(Offset(shoulder.x - w * 0.02f, shoulder.y - h * 0.10f), size.minDimension * 0.13f, primaryAccent, 1f - t * 0.4f)
            drawLimb(hip, knee, limb, limbBackColor)
            drawLimb(knee, foot, limb * 0.85f, limbBackColor)
            drawLimb(shoulder, hip, limb * 1.25f, bodyColor)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)

            val elbow = Offset(shoulder.x - w * 0.04f, shoulder.y - h * 0.20f)
            val hand = lerpOffset(Offset(elbow.x - w * 0.02f, elbow.y - h * 0.18f), Offset(head.x - w * 0.05f, benchY - h * 0.14f), t)
            drawLimb(shoulder, elbow, limb * 0.85f, bodyColor, primaryAccent, 1f - t * 0.35f)
            drawLimb(elbow, hand, limb * 0.76f, bodyColor)
            drawBarbellSide(hand, size.minDimension * 0.075f, plateColor, primaryAccent)
        }

        ExerciseAnimationType.HIP_THRUST -> {
            val benchTop = Offset(w * 0.26f, floorY - h * 0.28f)
            drawRoundRect(
                color = equipmentColor,
                topLeft = Offset(w * 0.16f, benchTop.y),
                size = Size(w * 0.14f, floorY - benchTop.y),
                cornerRadius = CornerRadius(8f, 8f)
            )
            val shoulder = Offset(w * 0.31f, benchTop.y - limb * 0.3f)
            val head = Offset(w * 0.24f, benchTop.y - headR * 1.4f)
            val ankle = Offset(w * 0.72f, floorY - limb * 0.3f)
            val knee = Offset(w * 0.68f, floorY - h * 0.28f)

            // t=0 bridged up, t=1 hip lowered
            val hip = lerpOffset(Offset(w * 0.50f, benchTop.y - limb * 0.2f), Offset(w * 0.44f, floorY - h * 0.10f), t)
            drawMuscleGlow(hip, size.minDimension * 0.16f, primaryAccent, 1f - t * 0.4f)
            drawLimb(knee, ankle, limb * 0.92f, bodyColor)
            drawLimb(hip, knee, limb * 1.08f, bodyColor)
            drawLimb(shoulder, hip, limb * 1.25f, bodyColor, primaryAccent, 1f - t * 0.4f)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)
            drawBarbellSide(Offset(hip.x + w * 0.02f, hip.y - limb * 0.35f), size.minDimension * 0.095f, plateColor, primaryAccent)
        }

        ExerciseAnimationType.AB_WHEEL_CRUNCH -> {
            // Kneeling cable crunch
            val towerX = w * 0.20f
            drawLine(equipmentColor, Offset(towerX, h * 0.10f), Offset(towerX, floorY), limb * 0.5f, StrokeCap.Round)
            val knee = Offset(w * 0.58f, floorY - limb * 0.35f)
            val ankle = Offset(w * 0.72f, floorY - limb * 0.35f)
            val hip = Offset(w * 0.58f, floorY - h * 0.26f)

            // t=0 crunched down, t=1 upright extended
            val shoulder = lerpOffset(Offset(w * 0.40f, floorY - h * 0.24f), Offset(w * 0.53f, floorY - h * 0.52f), t)
            val head = lerpOffset(Offset(w * 0.35f, floorY - h * 0.16f), Offset(w * 0.51f, floorY - h * 0.62f), t)
            val hand = Offset(shoulder.x - w * 0.04f, shoulder.y + h * 0.04f)

            drawMuscleGlow(lerpOffset(shoulder, hip, 0.5f), size.minDimension * 0.15f, primaryAccent, 1f - t * 0.4f)
            drawLimb(knee, ankle, limb * 0.9f, limbBackColor)
            drawLimb(hip, knee, limb * 1.0f, limbBackColor)
            drawLimb(shoulder, hip, limb * 1.25f, bodyColor, primaryAccent, 1f - t * 0.4f)
            drawAthleteHead(head, headR, bodyColor, primaryAccent)
            drawLimb(shoulder, hand, limb * 0.75f, bodyColor)
            drawLine(secondaryAccent.copy(alpha = 0.7f), Offset(towerX, h * 0.14f), hand, 2.5f)
        }
    }
}
