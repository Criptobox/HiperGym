package com.example.domain.util

import com.example.domain.model.MuscleGroup
import com.example.domain.model.WorkoutLog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class WeeklyExercisePoint(
    val weekStartMillis: Long,
    val weekLabel: String,
    val maxWeightKg: Float,
    val avgWeightKg: Float,
    val totalVolumeKg: Float,
    val totalSets: Int,
    val totalReps: Int,
    val deltaFromPreviousWeekKg: Float?
)

data class ExerciseWeeklyStats(
    val exerciseId: String,
    val exerciseName: String,
    val primaryMuscle: MuscleGroup,
    val isMainExercise: Boolean,
    val weeklyPoints: List<WeeklyExercisePoint>, // Chronological oldest -> newest
    val startWeightKg: Float,
    val latestWeightKg: Float,
    val allTimeMaxWeightKg: Float,
    val overallGainKg: Float
)

object WeeklyWeightStatsAnalyzer {

    val mainExerciseIds: Set<String> = setOf(
        "bench_press",
        "barbell_squat",
        "romanian_deadlift",
        "overhead_press",
        "barbell_row",
        "incline_db_press",
        "leg_press",
        "hip_thrust"
    )

    fun weekStartMillisFor(timestampMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timestampMillis
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun buildWeeklyExerciseStats(history: List<WorkoutLog>): List<ExerciseWeeklyStats> {
        if (history.isEmpty()) return emptyList()

        val weekFormatter = SimpleDateFormat("dd/MM", Locale.US)

        // exerciseId -> (weekStartMillis -> list of (weight, reps, name, muscle))
        val buckets = linkedMapOf<String, MutableMap<Long, MutableList<SetBucketEntry>>>()
        val metaMap = mutableMapOf<String, Pair<String, MuscleGroup>>()

        history.sortedBy { it.completedAtMillis }.forEach { log ->
            val weekStart = weekStartMillisFor(log.completedAtMillis)
            log.sets.forEach { set ->
                metaMap[set.exerciseId] = set.exerciseName to set.primaryMuscle
                val exWeeks = buckets.getOrPut(set.exerciseId) { linkedMapOf() }
                exWeeks.getOrPut(weekStart) { mutableListOf() }.add(
                    SetBucketEntry(weightKg = set.weightKg, reps = set.reps)
                )
            }
        }

        return buckets.mapNotNull { (exerciseId, weekMap) ->
            val meta = metaMap[exerciseId] ?: return@mapNotNull null
            val sortedWeeks = weekMap.entries.sortedBy { it.key }
            if (sortedWeeks.isEmpty()) return@mapNotNull null

            val points = mutableListOf<WeeklyExercisePoint>()
            sortedWeeks.forEachIndexed { idx, (weekStart, sets) ->
                val maxW = sets.maxOfOrNull { it.weightKg } ?: 0f
                val avgW = if (sets.isEmpty()) 0f else sets.map { it.weightKg }.average().toFloat()
                val volume = sets.sumOf { (it.weightKg * it.reps).toDouble() }.toFloat()
                val totalReps = sets.sumOf { it.reps }
                val prevMax = points.getOrNull(idx - 1)?.maxWeightKg
                val delta = prevMax?.let { maxW - it }

                points.add(
                    WeeklyExercisePoint(
                        weekStartMillis = weekStart,
                        weekLabel = weekFormatter.format(Date(weekStart)),
                        maxWeightKg = maxW,
                        avgWeightKg = avgW,
                        totalVolumeKg = volume,
                        totalSets = sets.size,
                        totalReps = totalReps,
                        deltaFromPreviousWeekKg = delta
                    )
                )
            }

            val startWeight = points.first().maxWeightKg
            val latestWeight = points.last().maxWeightKg
            val allTimeMax = points.maxOf { it.maxWeightKg }
            val isMain = mainExerciseIds.contains(exerciseId)

            ExerciseWeeklyStats(
                exerciseId = exerciseId,
                exerciseName = meta.first,
                primaryMuscle = meta.second,
                isMainExercise = isMain,
                weeklyPoints = points,
                startWeightKg = startWeight,
                latestWeightKg = latestWeight,
                allTimeMaxWeightKg = allTimeMax,
                overallGainKg = latestWeight - startWeight
            )
        }.sortedWith(
            compareByDescending<ExerciseWeeklyStats> { it.isMainExercise }
                .thenByDescending { it.weeklyPoints.size }
                .thenByDescending { it.allTimeMaxWeightKg }
        )
    }

    private data class SetBucketEntry(
        val weightKg: Float,
        val reps: Int
    )
}
