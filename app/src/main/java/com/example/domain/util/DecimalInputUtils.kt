package com.example.domain.util

import com.example.domain.model.SetType
import com.example.domain.model.WeightUnit
import com.example.domain.model.WorkoutLog
import java.util.Calendar
import java.util.Locale

object DecimalInputUtils {

    /**
     * Normalizes decimal numeric text for Spanish & English keyboards:
     * - Replaces commas ',' with dots '.'
     * - Allows only digits and at most one decimal dot
     * - Caps output length to [maxLength]
     */
    fun sanitizeDecimalInput(raw: String, maxLength: Int = 6): String {
        val sb = StringBuilder()
        var hasDot = false
        for (ch in raw) {
            if (sb.length >= maxLength) break
            when {
                ch.isDigit() -> sb.append(ch)
                (ch == '.' || ch == ',') && !hasDot -> {
                    sb.append('.')
                    hasDot = true
                }
            }
        }
        return sb.toString()
    }

    /**
     * Parses a user-entered decimal supporting both '.' and ',' separators.
     * Returns null if empty, malformed, NaN, or infinite.
     */
    fun parseDecimalOrNull(raw: String): Float? {
        val normalized = raw.trim().replace(',', '.')
        if (normalized.isEmpty() || normalized == ".") return null
        val value = normalized.toFloatOrNull() ?: return null
        return if (value.isFinite()) value else null
    }

    /**
     * Locale-safe start of ISO-style week (Monday 00:00:00.000) for [nowMillis].
     * Prevents Java Calendar jumping forward on Sundays under US locale.
     */
    fun weekStartMondayMillis(nowMillis: Long, calendarTemplate: Calendar = Calendar.getInstance()): Long {
        val cal = (calendarTemplate.clone() as Calendar).apply {
            timeInMillis = nowMillis
            val dayOfWeek = get(Calendar.DAY_OF_WEEK)
            val daysSinceMonday = (dayOfWeek - Calendar.MONDAY + 7) % 7
            add(Calendar.DAY_OF_YEAR, -daysSinceMonday)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun formatDateKey(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun formatShareableWorkoutSummary(
        log: WorkoutLog,
        unit: WeightUnit = WeightUnit.KG
    ): String {
        val volDisplay = WeightUnitConverter.fromKg(log.totalVolumeKg, unit).toInt()
        val effectiveSets = log.sets.count { it.setType.countsAsEffective }
        val grouped = log.sets.groupBy { it.exerciseName }
        return buildString {
            appendLine("💪 Entreno completado en HiperGym")
            appendLine("${log.programName} · ${log.dayTitle}")
            appendLine("⏱ ${log.durationMinutes} min | 🔥 $effectiveSets series efectivas | 🏋️ $volDisplay ${unit.symbol}")
            if (grouped.isNotEmpty()) {
                appendLine()
                grouped.forEach { (name, sets) ->
                    val working = sets.filter { it.setType != SetType.WARMUP }.ifEmpty { sets }
                    val best = working.maxByOrNull { it.weightKg }
                    val bestStr = best?.let {
                        "${WeightUnitConverter.formatFromKg(it.weightKg, unit)} ${unit.symbol} × ${it.reps}"
                    }.orEmpty()
                    appendLine("• $name (${working.size} series) — Mejor: $bestStr")
                }
            }
        }.trim()
    }
}
