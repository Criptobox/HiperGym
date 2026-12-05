package com.example.domain.util

import com.example.domain.model.WeightUnit
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.round

data class PlateCount(
    val plateWeight: Float,
    val countPerSide: Int
)

data class BarbellPlatePlan(
    val targetTotal: Float,
    val achievedTotal: Float,
    val barWeight: Float,
    val unit: WeightUnit,
    val platesPerSide: List<PlateCount>,
    val remainderPerSide: Float
)

data class WarmupRampSet(
    val label: String,
    val percent: Int,
    val weight: Float,
    val reps: String,
    val restSeconds: Int
)

object WeightUnitConverter {

    const val KG_TO_LB = 2.2046226f

    private val KG_PLATES = listOf(25f, 20f, 15f, 10f, 5f, 2.5f, 1.25f)
    private val LB_PLATES = listOf(45f, 35f, 25f, 10f, 5f, 2.5f)

    fun fromKg(weightKg: Float, unit: WeightUnit): Float = when (unit) {
        WeightUnit.KG -> weightKg
        WeightUnit.LB -> weightKg * KG_TO_LB
    }

    fun toKg(displayWeight: Float, unit: WeightUnit): Float = when (unit) {
        WeightUnit.KG -> displayWeight
        WeightUnit.LB -> displayWeight / KG_TO_LB
    }

    fun formatValue(value: Float): String {
        val rounded = round(value * 100f) / 100f
        return when {
            abs(rounded % 1f) < 0.01f -> rounded.toInt().toString()
            abs((rounded * 10f) % 1f) < 0.05f -> String.format(Locale.US, "%.1f", rounded)
            else -> String.format(Locale.US, "%.2f", rounded)
        }
    }

    fun formatFromKg(weightKg: Float, unit: WeightUnit): String {
        val converted = fromKg(weightKg, unit)
        val snapped = when (unit) {
            WeightUnit.KG -> converted
            WeightUnit.LB -> round(converted * 2f) / 2f // clean 0.5 lb increments
        }
        return formatValue(snapped)
    }

    fun formatWithUnitFromKg(weightKg: Float, unit: WeightUnit): String =
        "${formatFromKg(weightKg, unit)} ${unit.symbol}"

    fun formatSignedDeltaFromKg(deltaKg: Float, unit: WeightUnit): String {
        val sign = if (deltaKg > 0f) "+" else ""
        return "$sign${formatFromKg(deltaKg, unit)} ${unit.symbol}"
    }

    fun defaultBarWeights(unit: WeightUnit): List<Float> = when (unit) {
        WeightUnit.KG -> listOf(20f, 15f, 10f)
        WeightUnit.LB -> listOf(45f, 35f, 25f)
    }

    fun availablePlates(unit: WeightUnit): List<Float> = when (unit) {
        WeightUnit.KG -> KG_PLATES
        WeightUnit.LB -> LB_PLATES
    }

    /**
     * Greedy breakdown of barbell plates needed per side to reach [targetTotal]
     * in the selected [unit].
     */
    fun calculateBarbellPlates(
        targetTotal: Float,
        barWeight: Float,
        unit: WeightUnit,
        plates: List<Float> = availablePlates(unit)
    ): BarbellPlatePlan {
        val safeBar = barWeight.coerceAtLeast(0f)
        val safeTarget = targetTotal.coerceAtLeast(0f)
        if (safeTarget <= safeBar) {
            return BarbellPlatePlan(
                targetTotal = safeTarget,
                achievedTotal = safeBar,
                barWeight = safeBar,
                unit = unit,
                platesPerSide = emptyList(),
                remainderPerSide = 0f
            )
        }

        var remainingPerSide = (safeTarget - safeBar) / 2f
        val counts = mutableListOf<PlateCount>()
        plates.sortedDescending().forEach { plate ->
            if (plate > 0f && remainingPerSide + 0.001f >= plate) {
                val qty = floor((remainingPerSide + 0.001f) / plate).toInt()
                if (qty > 0) {
                    counts.add(PlateCount(plateWeight = plate, countPerSide = qty))
                    remainingPerSide = (remainingPerSide - qty * plate).coerceAtLeast(0f)
                }
            }
        }
        val sideLoaded = counts.sumOf { (it.plateWeight * it.countPerSide).toDouble() }.toFloat()
        val achieved = safeBar + sideLoaded * 2f
        return BarbellPlatePlan(
            targetTotal = safeTarget,
            achievedTotal = achieved,
            barWeight = safeBar,
            unit = unit,
            platesPerSide = counts,
            remainderPerSide = round(remainingPerSide * 100f) / 100f
        )
    }

    /**
     * Generates a practical 3–4 step hypertrophy warm-up ramp for a target working load.
     */
    fun calculateWarmupRamp(
        workingWeight: Float,
        barWeight: Float,
        unit: WeightUnit
    ): List<WarmupRampSet> {
        if (workingWeight <= 0f) return emptyList()
        val increment = if (unit == WeightUnit.KG) 2.5f else 5f
        fun snap(w: Float): Float {
            val floored = w.coerceAtLeast(barWeight.coerceAtMost(workingWeight))
            return (round(floored / increment) * increment).coerceAtLeast(0f)
        }

        val sets = mutableListOf<WarmupRampSet>()
        if (workingWeight > barWeight * 1.15f && barWeight > 0f) {
            sets.add(
                WarmupRampSet(
                    label = "Aprox. 1",
                    percent = ((barWeight / workingWeight) * 100f).toInt().coerceIn(10, 90),
                    weight = barWeight,
                    reps = "10-12",
                    restSeconds = 45
                )
            )
        }
        val p50 = snap(workingWeight * 0.50f)
        val p70 = snap(workingWeight * 0.70f)
        val p85 = snap(workingWeight * 0.85f)

        if (sets.none { abs(it.weight - p50) < 0.1f } && p50 < workingWeight) {
            sets.add(WarmupRampSet("Aprox. ${sets.size + 1}", 50, p50, "6-8", 60))
        }
        if (sets.none { abs(it.weight - p70) < 0.1f } && p70 < workingWeight) {
            sets.add(WarmupRampSet("Aprox. ${sets.size + 1}", 70, p70, "4", 75))
        }
        if (sets.none { abs(it.weight - p85) < 0.1f } && p85 < workingWeight) {
            sets.add(WarmupRampSet("Aprox. ${sets.size + 1}", 85, p85, "1-2", 90))
        }
        return sets
    }
}
