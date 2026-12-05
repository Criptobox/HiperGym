package com.example.domain.util

import com.example.domain.model.TrainingGoal
import kotlin.math.roundToInt

enum class BiologicalSex(val labelEs: String) {
    MALE("Hombre"),
    FEMALE("Mujer")
}

enum class ActivityLevel(val shortLabel: String, val multiplier: Float) {
    LIGHT("1–2 días/sem", 1.375f),
    MODERATE("3–4 días/sem", 1.55f),
    ACTIVE("5–6 días/sem", 1.725f)
}

data class CalorieMacroResult(
    val bmrKcal: Int,
    val maintenanceTdeeKcal: Int,
    val targetCaloriesKcal: Int,
    val calorieDeltaKcal: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val proteinPercent: Int,
    val carbsPercent: Int,
    val fatPercent: Int
)

object CalorieMacroCalculator {

    /**
     * Calculates BMR (Mifflin-St Jeor), TDEE, goal-adjusted daily calories, and macro targets.
     */
    fun calculate(
        weightKg: Float,
        heightCm: Float,
        ageYears: Int,
        sex: BiologicalSex,
        activity: ActivityLevel,
        goal: TrainingGoal
    ): CalorieMacroResult {
        val safeWeight = weightKg.coerceIn(35f, 220f)
        val safeHeight = heightCm.coerceIn(130f, 230f)
        val safeAge = ageYears.coerceIn(14, 85)

        val sexOffset = if (sex == BiologicalSex.MALE) 5f else -161f
        val bmr = (10f * safeWeight) + (6.25f * safeHeight) - (5f * safeAge) + sexOffset
        val tdee = (bmr * activity.multiplier).roundToInt()

        val rawDelta = when (goal) {
            TrainingGoal.MUSCLE_GAIN -> 300
            TrainingGoal.DEFINITION -> -350
            TrainingGoal.WEIGHT_LOSS -> -500
        }
        val minSafeCalories = if (sex == BiologicalSex.MALE) 1400 else 1200
        val targetCalories = (tdee + rawDelta).coerceAtLeast(minSafeCalories)
        val effectiveDelta = targetCalories - tdee

        val proteinFactor = when (goal) {
            TrainingGoal.MUSCLE_GAIN -> 1.8f
            TrainingGoal.DEFINITION -> 2.0f
            TrainingGoal.WEIGHT_LOSS -> 1.6f
        }
        val fatFactor = when (goal) {
            TrainingGoal.MUSCLE_GAIN -> 0.85f
            TrainingGoal.DEFINITION -> 0.75f
            TrainingGoal.WEIGHT_LOSS -> 0.75f
        }

        val proteinGrams = (safeWeight * proteinFactor).roundToInt().coerceAtLeast(50)
        val maxFatFromCalorieCap = ((targetCalories * 0.30f) / 9f).roundToInt()
        val fatGrams = (safeWeight * fatFactor).roundToInt()
            .coerceIn(35, maxFatFromCalorieCap.coerceAtLeast(35))

        val usedKcal = proteinGrams * 4 + fatGrams * 9
        val carbsGrams = ((targetCalories - usedKcal) / 4f).roundToInt().coerceAtLeast(50)
        val totalMacroKcal = (proteinGrams * 4 + carbsGrams * 4 + fatGrams * 9).coerceAtLeast(1)

        val proteinPct = ((proteinGrams * 4f / totalMacroKcal) * 100f).roundToInt()
        val fatPct = ((fatGrams * 9f / totalMacroKcal) * 100f).roundToInt()
        val carbsPct = (100 - proteinPct - fatPct).coerceAtLeast(0)

        return CalorieMacroResult(
            bmrKcal = bmr.roundToInt(),
            maintenanceTdeeKcal = tdee,
            targetCaloriesKcal = targetCalories,
            calorieDeltaKcal = effectiveDelta,
            proteinGrams = proteinGrams,
            carbsGrams = carbsGrams,
            fatGrams = fatGrams,
            proteinPercent = proteinPct,
            carbsPercent = carbsPct,
            fatPercent = fatPct
        )
    }
}
