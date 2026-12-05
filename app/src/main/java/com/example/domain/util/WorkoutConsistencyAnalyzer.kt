package com.example.domain.util

import com.example.domain.model.WorkoutLog
import java.util.Calendar

data class ConsistencyDayCell(
    val dateKey: String,
    val setsCount: Int,
    val isToday: Boolean,
    val isFuture: Boolean
)

data class WorkoutConsistencySummary(
    val currentWeeklyStreak: Int,
    val bestWeeklyStreak: Int,
    val activeDaysLast30: Int,
    val sessionsLast30: Int,
    val weeks: List<List<ConsistencyDayCell>> // 12 columns (oldest -> newest), 7 rows (Mon -> Sun)
)

object WorkoutConsistencyAnalyzer {

    private const val DAY_MS = 24L * 60L * 60L * 1000L
    private const val WEEK_MS = 7L * DAY_MS

    fun buildSummary(
        history: List<WorkoutLog>,
        nowMillis: Long = System.currentTimeMillis(),
        weeksToShow: Int = 12
    ): WorkoutConsistencySummary {
        val setsByDateKey = hashMapOf<String, Int>()
        val weekStartsWithLogs = hashSetOf<Long>()
        val thirtyDaysAgo = nowMillis - 30L * DAY_MS
        var sessionsLast30 = 0
        val activeDateKeysLast30 = hashSetOf<String>()

        history.forEach { log ->
            val key = DecimalInputUtils.formatDateKey(log.completedAtMillis)
            val effectiveCount = log.sets.count { it.setType.countsAsEffective }
                .let { if (it > 0) it else log.totalSets.coerceAtLeast(1) }
            setsByDateKey[key] = (setsByDateKey[key] ?: 0) + effectiveCount
            weekStartsWithLogs.add(DecimalInputUtils.weekStartMondayMillis(log.completedAtMillis))
            if (log.completedAtMillis >= thirtyDaysAgo && log.completedAtMillis <= nowMillis + DAY_MS) {
                sessionsLast30++
                activeDateKeysLast30.add(key)
            }
        }

        val currentWeekStart = DecimalInputUtils.weekStartMondayMillis(nowMillis)
        val todayKey = DecimalInputUtils.formatDateKey(nowMillis)

        // Current consecutive weeks streak (counts current week if active, otherwise starts from last week)
        var currentStreak = 0
        var probeWeek = if (weekStartsWithLogs.contains(currentWeekStart)) {
            currentWeekStart
        } else {
            previousMondayMillis(currentWeekStart)
        }
        while (weekStartsWithLogs.contains(probeWeek)) {
            currentStreak++
            probeWeek = previousMondayMillis(probeWeek)
        }

        // Best consecutive weeks streak
        val sortedWeeks = weekStartsWithLogs.sorted()
        var bestStreak = 0
        var run = 0
        var prevWeek: Long? = null
        sortedWeeks.forEach { w ->
            if (prevWeek != null && kotlin.math.abs((w - prevWeek!!) - WEEK_MS) <= 3L * 3600_000L) {
                run++
            } else {
                run = 1
            }
            if (run > bestStreak) bestStreak = run
            prevWeek = w
        }

        // Build [weeksToShow] columns of 7 days (Mon..Sun)
        val startCal = Calendar.getInstance().apply {
            timeInMillis = currentWeekStart
            add(Calendar.WEEK_OF_YEAR, -(weeksToShow - 1))
        }
        val todayEndCal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        val todayEndMillis = todayEndCal.timeInMillis

        val weeks = (0 until weeksToShow).map {
            (0 until 7).map {
                val cellMillis = startCal.timeInMillis
                val key = DecimalInputUtils.formatDateKey(cellMillis)
                val cell = ConsistencyDayCell(
                    dateKey = key,
                    setsCount = setsByDateKey[key] ?: 0,
                    isToday = key == todayKey,
                    isFuture = cellMillis > todayEndMillis
                )
                startCal.add(Calendar.DAY_OF_YEAR, 1)
                cell
            }
        }

        return WorkoutConsistencySummary(
            currentWeeklyStreak = currentStreak,
            bestWeeklyStreak = bestStreak,
            activeDaysLast30 = activeDateKeysLast30.size,
            sessionsLast30 = sessionsLast30,
            weeks = weeks
        )
    }

    private fun previousMondayMillis(mondayMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = mondayMillis
            add(Calendar.DAY_OF_YEAR, -7)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
