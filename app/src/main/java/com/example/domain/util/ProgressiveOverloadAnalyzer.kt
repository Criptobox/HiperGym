package com.example.domain.util

import com.example.domain.model.EquipmentType
import com.example.domain.model.Exercise
import com.example.domain.model.LoggedSet
import com.example.domain.model.MuscleGroup
import com.example.domain.model.OverloadSuggestion
import com.example.domain.model.WorkoutLog
import kotlin.math.abs

enum class OverloadTrend {
    IMPROVED,
    MAINTAINED,
    DECREASED,
    BASELINE
}

data class ExerciseSessionRecord(
    val workoutId: Long,
    val completedAtMillis: Long,
    val programName: String,
    val dayTitle: String,
    val sets: List<LoggedSet>,
    val topWeightKg: Float,
    val totalReps: Int,
    val totalVolumeKg: Float,
    val bestEstimated1RmKg: Float,
    val weightDeltaKg: Float?,
    val repsDelta: Int?,
    val volumeDeltaKg: Float?,
    val trend: OverloadTrend
)

data class ExerciseOverloadSummary(
    val exerciseId: String,
    val exerciseName: String,
    val primaryMuscle: MuscleGroup,
    val sessions: List<ExerciseSessionRecord>, // Newest first
    val allTimeMaxWeightKg: Float,
    val allTimeBestEstimated1RmKg: Float,
    val allTimeBestSessionVolumeKg: Float,
    val latestWeightDeltaKg: Float?,
    val latestVolumeDeltaKg: Float?,
    val latestTrend: OverloadTrend
)

data class SessionExerciseGroup(
    val exerciseId: String,
    val exerciseName: String,
    val primaryMuscle: MuscleGroup,
    val sets: List<LoggedSet>,
    val topWeightKg: Float,
    val totalReps: Int,
    val totalVolumeKg: Float,
    val previousWeightDeltaKg: Float?,
    val previousRepsDelta: Int?,
    val trend: OverloadTrend
)

data class DetailedSessionHistoryItem(
    val log: WorkoutLog,
    val exerciseGroups: List<SessionExerciseGroup>
)

object ProgressiveOverloadAnalyzer {

    /**
     * Epley 1RM estimation formula: w * (1 + r / 30).
     */
    fun estimateOneRepMax(weightKg: Float, reps: Int): Float {
        if (weightKg <= 0f || reps <= 0) return 0f
        if (reps == 1) return weightKg
        return weightKg * (1f + reps / 30f)
    }

    fun formatKg(weight: Float): String {
        return if (weight % 1f == 0f) weight.toInt().toString()
        else String.format(java.util.Locale.US, "%.1f", weight)
    }

    fun formatSignedKg(delta: Float): String {
        val sign = if (delta > 0f) "+" else ""
        return "$sign${formatKg(delta)} kg"
    }

    fun formatSignedInt(delta: Int, unit: String): String {
        val sign = if (delta > 0) "+" else ""
        return "$sign$delta $unit"
    }

    /**
     * Suggests next weight and reps using double-progression:
     * - If last reps reached or exceeded the upper target range, increase load (+2.5kg barbell/machine/cable, +1.25kg dumbbell)
     *   and reset reps to the lower target range.
     * - Otherwise maintain load and add +1 rep.
     */
    fun computeOverloadSuggestion(
        exercise: Exercise,
        targetRepsRange: String,
        previousWeightKg: Float,
        previousReps: Int
    ): OverloadSuggestion? {
        if (previousReps <= 0 || previousWeightKg < 0f) return null
        val nums = targetRepsRange.split("-")
            .mapNotNull { it.trim().toIntOrNull() }
        val minReps = nums.firstOrNull() ?: 8
        val maxReps = nums.lastOrNull() ?: 12

        return if (previousReps >= maxReps) {
            val stepKg = when (exercise.equipment) {
                EquipmentType.DUMBBELL -> 1.25f
                EquipmentType.BODYWEIGHT -> 2.5f
                else -> 2.5f
            }
            val nextWeight = previousWeightKg + stepKg
            OverloadSuggestion(
                previousWeightKg = previousWeightKg,
                previousReps = previousReps,
                suggestedWeightKg = nextWeight,
                suggestedReps = minReps,
                reasonEs = "Alcanzaste el tope ($previousReps reps): sube +${formatKg(stepKg)} kg"
            )
        } else {
            OverloadSuggestion(
                previousWeightKg = previousWeightKg,
                previousReps = previousReps,
                suggestedWeightKg = previousWeightKg,
                suggestedReps = (previousReps + 1).coerceAtMost(maxReps),
                reasonEs = "Mantén carga y suma +1 rep hacia $maxReps reps"
            )
        }
    }

    /**
     * Builds progressive overload timelines for every exercise present in [history].
     * Returned list is sorted by most recently trained exercise first.
     */
    fun buildExerciseOverloadSummaries(history: List<WorkoutLog>): List<ExerciseOverloadSummary> {
        if (history.isEmpty()) return emptyList()

        // Sort oldest -> newest so deltas compare chronologically against the immediately preceding session
        val chronologicalLogs = history.sortedBy { it.completedAtMillis }

        val rawSessionsByExercise = linkedMapOf<String, MutableList<RawExerciseSession>>()
        chronologicalLogs.forEach { log ->
            val groupedByEx = log.sets.groupBy { it.exerciseId }
            groupedByEx.forEach { (exerciseId, sets) ->
                val orderedSets = sets.sortedBy { it.setNumber }
                val first = orderedSets.first()
                rawSessionsByExercise.getOrPut(exerciseId) { mutableListOf() }.add(
                    RawExerciseSession(
                        workoutId = log.id,
                        completedAtMillis = log.completedAtMillis,
                        programName = log.programName,
                        dayTitle = log.dayTitle,
                        exerciseId = exerciseId,
                        exerciseName = first.exerciseName,
                        primaryMuscle = first.primaryMuscle,
                        sets = orderedSets
                    )
                )
            }
        }

        return rawSessionsByExercise.values.map { rawList ->
            val recordsChronological = mutableListOf<ExerciseSessionRecord>()
            rawList.forEachIndexed { index, raw ->
                val topWeight = raw.sets.maxOfOrNull { it.weightKg } ?: 0f
                val totalReps = raw.sets.sumOf { it.reps }
                val totalVolume = raw.sets.sumOf { (it.weightKg * it.reps).toDouble() }.toFloat()
                val best1Rm = raw.sets.maxOfOrNull { estimateOneRepMax(it.weightKg, it.reps) } ?: 0f

                val prev = recordsChronological.getOrNull(index - 1)
                val weightDelta = prev?.let { topWeight - it.topWeightKg }
                val repsDelta = prev?.let { totalReps - it.totalReps }
                val volumeDelta = prev?.let { totalVolume - it.totalVolumeKg }

                val trend = classifyTrend(
                    weightDelta = weightDelta,
                    repsDelta = repsDelta,
                    volumeDelta = volumeDelta
                )

                recordsChronological.add(
                    ExerciseSessionRecord(
                        workoutId = raw.workoutId,
                        completedAtMillis = raw.completedAtMillis,
                        programName = raw.programName,
                        dayTitle = raw.dayTitle,
                        sets = raw.sets,
                        topWeightKg = topWeight,
                        totalReps = totalReps,
                        totalVolumeKg = totalVolume,
                        bestEstimated1RmKg = best1Rm,
                        weightDeltaKg = weightDelta,
                        repsDelta = repsDelta,
                        volumeDeltaKg = volumeDelta,
                        trend = trend
                    )
                )
            }

            val newestFirst = recordsChronological.reversed()
            val latest = newestFirst.first()
            val sample = rawList.last()
            ExerciseOverloadSummary(
                exerciseId = sample.exerciseId,
                exerciseName = sample.exerciseName,
                primaryMuscle = sample.primaryMuscle,
                sessions = newestFirst,
                allTimeMaxWeightKg = recordsChronological.maxOf { it.topWeightKg },
                allTimeBestEstimated1RmKg = recordsChronological.maxOf { it.bestEstimated1RmKg },
                allTimeBestSessionVolumeKg = recordsChronological.maxOf { it.totalVolumeKg },
                latestWeightDeltaKg = latest.weightDeltaKg,
                latestVolumeDeltaKg = latest.volumeDeltaKg,
                latestTrend = latest.trend
            )
        }.sortedByDescending { it.sessions.first().completedAtMillis }
    }

    /**
     * Builds session-by-session detailed breakdown including each exercise's sets and
     * overload comparison relative to the prior time that exercise was performed.
     */
    fun buildDetailedSessionHistory(history: List<WorkoutLog>): List<DetailedSessionHistoryItem> {
        if (history.isEmpty()) return emptyList()

        val summaries = buildExerciseOverloadSummaries(history)
        // Map (workoutId, exerciseId) -> ExerciseSessionRecord for O(1) delta lookup
        val lookup = HashMap<Pair<Long, String>, ExerciseSessionRecord>()
        summaries.forEach { summary ->
            summary.sessions.forEach { record ->
                lookup[record.workoutId to summary.exerciseId] = record
            }
        }

        return history.sortedByDescending { it.completedAtMillis }.map { log ->
            val groups = log.sets.groupBy { it.exerciseId }.values.map { rawSets ->
                val sets = rawSets.sortedBy { it.setNumber }
                val first = sets.first()
                val record = lookup[log.id to first.exerciseId]
                SessionExerciseGroup(
                    exerciseId = first.exerciseId,
                    exerciseName = first.exerciseName,
                    primaryMuscle = first.primaryMuscle,
                    sets = sets,
                    topWeightKg = record?.topWeightKg ?: (sets.maxOfOrNull { it.weightKg } ?: 0f),
                    totalReps = record?.totalReps ?: sets.sumOf { it.reps },
                    totalVolumeKg = record?.totalVolumeKg
                        ?: sets.sumOf { (it.weightKg * it.reps).toDouble() }.toFloat(),
                    previousWeightDeltaKg = record?.weightDeltaKg,
                    previousRepsDelta = record?.repsDelta,
                    trend = record?.trend ?: OverloadTrend.BASELINE
                )
            }
            DetailedSessionHistoryItem(
                log = log,
                exerciseGroups = groups
            )
        }
    }

    private fun classifyTrend(
        weightDelta: Float?,
        repsDelta: Int?,
        volumeDelta: Float?
    ): OverloadTrend {
        if (weightDelta == null || repsDelta == null || volumeDelta == null) {
            return OverloadTrend.BASELINE
        }
        return when {
            weightDelta > 0.05f || volumeDelta > 0.5f || (abs(weightDelta) <= 0.05f && repsDelta > 0) ->
                OverloadTrend.IMPROVED
            weightDelta < -0.05f && volumeDelta < -0.5f ->
                OverloadTrend.DECREASED
            else ->
                OverloadTrend.MAINTAINED
        }
    }

    private data class RawExerciseSession(
        val workoutId: Long,
        val completedAtMillis: Long,
        val programName: String,
        val dayTitle: String,
        val exerciseId: String,
        val exerciseName: String,
        val primaryMuscle: MuscleGroup,
        val sets: List<LoggedSet>
    )
}
