package com.example

import com.example.data.catalog.HypertrophyCatalog
import com.example.domain.model.LoggedSet
import com.example.domain.model.MuscleGroup
import com.example.domain.model.SetType
import com.example.domain.model.TrainingGoal
import com.example.domain.model.WeightUnit
import com.example.domain.model.WorkoutLog
import com.example.domain.util.CsvExporter
import com.example.domain.util.CubanNutritionGuide
import com.example.domain.util.DecimalInputUtils
import com.example.domain.util.MealTimeOverridesCodec
import com.example.domain.util.ProgressiveOverloadAnalyzer
import com.example.domain.util.WeightUnitConverter
import com.example.domain.util.WorkoutConsistencyAnalyzer
import com.example.ui.navigation.HiperGymRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class HiperGymImprovementsTest {

    @Test
    fun decimalInput_handlesCommasMultipleDotsAndTruncation() {
        assertEquals("82.5", DecimalInputUtils.sanitizeDecimalInput("82,5"))
        assertEquals("80.5", DecimalInputUtils.sanitizeDecimalInput("80..5"))
        assertEquals("12.34", DecimalInputUtils.sanitizeDecimalInput("12,3.4"))
        assertEquals("75.2", DecimalInputUtils.sanitizeDecimalInput("75a,b2kg"))
        assertEquals("123.45", DecimalInputUtils.sanitizeDecimalInput("123.4567", maxLength = 6))

        assertEquals(82.5f, DecimalInputUtils.parseDecimalOrNull(" 82,5 ") ?: -1f, 0.001f)
        assertEquals(100f, DecimalInputUtils.parseDecimalOrNull("100") ?: -1f, 0.001f)
        assertNull(DecimalInputUtils.parseDecimalOrNull(""))
        assertNull(DecimalInputUtils.parseDecimalOrNull("."))
        assertNull(DecimalInputUtils.parseDecimalOrNull("abc"))
    }

    @Test
    fun weekStartMondayMillis_returnsSameWeeksMondayEvenOnSundayUnderUsLocale() {
        // Sunday Jan 12, 2025 -> should map back to Monday Jan 6, 2025 (NOT Jan 13!)
        val usCal = Calendar.getInstance(Locale.US).apply {
            set(2025, Calendar.JANUARY, 12, 18, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val mondayMillis = DecimalInputUtils.weekStartMondayMillis(usCal.timeInMillis, Calendar.getInstance(Locale.US))
        val result = Calendar.getInstance(Locale.US).apply { timeInMillis = mondayMillis }
        assertEquals(2025, result.get(Calendar.YEAR))
        assertEquals(Calendar.JANUARY, result.get(Calendar.MONTH))
        assertEquals(6, result.get(Calendar.DAY_OF_MONTH))
        assertEquals(Calendar.MONDAY, result.get(Calendar.DAY_OF_WEEK))
        assertEquals(0, result.get(Calendar.HOUR_OF_DAY))

        // Wednesday Jan 8, 2025 -> Monday Jan 6, 2025
        val wedCal = Calendar.getInstance(Locale.US).apply {
            set(2025, Calendar.JANUARY, 8, 9, 15, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val wedMonday = DecimalInputUtils.weekStartMondayMillis(wedCal.timeInMillis, Calendar.getInstance(Locale.US))
        assertEquals(mondayMillis, wedMonday)
    }

    @Test
    fun weightUnitConverter_convertsRoundTripAndFormatsCleanly() {
        val lbs = WeightUnitConverter.fromKg(100f, WeightUnit.LB)
        assertEquals(220.46f, lbs, 0.1f)
        val backKg = WeightUnitConverter.toKg(lbs, WeightUnit.LB)
        assertEquals(100f, backKg, 0.01f)
        assertEquals("80 kg", WeightUnitConverter.formatWithUnitFromKg(80f, WeightUnit.KG))
        assertEquals("220.5 lb", WeightUnitConverter.formatWithUnitFromKg(100f, WeightUnit.LB))
    }

    @Test
    fun barbellPlateCalculator_computesExactPlatesAndWarmupRamp() {
        // 100 kg total with 20 kg bar -> 40 kg per side -> 25 + 15 kg
        val planKg = WeightUnitConverter.calculateBarbellPlates(
            targetTotal = 100f,
            barWeight = 20f,
            unit = WeightUnit.KG
        )
        assertEquals(100f, planKg.achievedTotal, 0.01f)
        assertEquals(0f, planKg.remainderPerSide, 0.01f)
        assertEquals(2, planKg.platesPerSide.size)
        assertEquals(25f, planKg.platesPerSide[0].plateWeight, 0.01f)
        assertEquals(15f, planKg.platesPerSide[1].plateWeight, 0.01f)

        // 225 lb with 45 lb bar -> 90 lb per side -> 2 x 45 lb
        val planLb = WeightUnitConverter.calculateBarbellPlates(
            targetTotal = 225f,
            barWeight = 45f,
            unit = WeightUnit.LB
        )
        assertEquals(225f, planLb.achievedTotal, 0.01f)
        assertEquals(1, planLb.platesPerSide.size)
        assertEquals(45f, planLb.platesPerSide[0].plateWeight, 0.01f)
        assertEquals(2, planLb.platesPerSide[0].countPerSide)

        // Bar-only weight
        val emptyPlan = WeightUnitConverter.calculateBarbellPlates(20f, 20f, WeightUnit.KG)
        assertTrue(emptyPlan.platesPerSide.isEmpty())

        // Warm-up ramp for 100 kg with 20 kg bar produces ascending weights < 100 kg
        val ramp = WeightUnitConverter.calculateWarmupRamp(100f, 20f, WeightUnit.KG)
        assertTrue(ramp.size >= 3)
        assertTrue(ramp.all { it.weight < 100f })
        assertEquals(ramp.map { it.weight }.sorted(), ramp.map { it.weight })
    }

    @Test
    fun plateauDetector_flagsThreeStalledSessionsAndIgnoresImproving() {
        fun makeLog(id: Long, ts: Long, exId: String, weight: Float, reps: Int) = WorkoutLog(
            id = id,
            programName = "PPL",
            dayTitle = "Empuje",
            completedAtMillis = ts,
            durationMinutes = 45,
            totalVolumeKg = weight * reps,
            totalSets = 1,
            sets = listOf(
                LoggedSet(
                    exerciseId = exId,
                    exerciseName = exId,
                    primaryMuscle = MuscleGroup.CHEST,
                    setNumber = 1,
                    weightKg = weight,
                    reps = reps
                )
            )
        )

        val history = listOf(
            // Stalled for 3 consecutive sessions
            makeLog(1L, 1_000_000L, "bench_press", 80f, 8),
            makeLog(2L, 2_000_000L, "bench_press", 80f, 8),
            makeLog(3L, 3_000_000L, "bench_press", 80f, 8),
            // Improving on the 3rd session
            makeLog(4L, 1_000_000L, "incline_db_press", 25f, 10),
            makeLog(5L, 2_000_000L, "incline_db_press", 25f, 10),
            makeLog(6L, 3_000_000L, "incline_db_press", 27.5f, 10)
        )

        val summaries = ProgressiveOverloadAnalyzer.buildExerciseOverloadSummaries(history)
        val alerts = ProgressiveOverloadAnalyzer.detectPlateauExercises(summaries, minSessions = 3)
        assertEquals(1, alerts.size)
        assertEquals("bench_press", alerts.first().exerciseId)
        assertEquals(3, alerts.first().stalledSessionsCount)
    }

    @Test
    fun overloadAnalyzer_ignoresWarmupSetsWhenWorkingSetsPresent() {
        val log = WorkoutLog(
            id = 1L,
            programName = "PPL",
            dayTitle = "Empuje",
            completedAtMillis = 1_000_000L,
            durationMinutes = 40,
            totalVolumeKg = 800f,
            totalSets = 1,
            sets = listOf(
                LoggedSet("bench_press", "Press Banca", MuscleGroup.CHEST, 1, 40f, 12, SetType.WARMUP),
                LoggedSet("bench_press", "Press Banca", MuscleGroup.CHEST, 2, 80f, 10, SetType.NORMAL)
            )
        )
        val summary = ProgressiveOverloadAnalyzer.buildExerciseOverloadSummaries(listOf(log)).first()
        assertEquals(10, summary.sessions.first().totalReps)
        assertEquals(800f, summary.sessions.first().totalVolumeKg, 0.01f)
    }

    @Test
    fun consistencyAnalyzer_computesStreaksAndGridShape() {
        val dayMs = 24L * 60L * 60L * 1000L
        val nowCal = Calendar.getInstance().apply {
            set(2025, Calendar.MARCH, 12, 12, 0, 0) // Wednesday
            set(Calendar.MILLISECOND, 0)
        }
        val now = nowCal.timeInMillis
        val logs = listOf(
            WorkoutLog(1, "PPL", "D1", now, 45, 1000f, 12, emptyList()),
            WorkoutLog(2, "PPL", "D2", now - 7L * dayMs, 45, 1000f, 10, emptyList()),
            WorkoutLog(3, "PPL", "D3", now - 14L * dayMs, 45, 1000f, 8, emptyList())
        )
        val summary = WorkoutConsistencyAnalyzer.buildSummary(logs, nowMillis = now, weeksToShow = 12)
        assertEquals(3, summary.currentWeeklyStreak)
        assertEquals(3, summary.bestWeeklyStreak)
        assertEquals(3, summary.activeDaysLast30)
        assertEquals(12, summary.weeks.size)
        assertTrue(summary.weeks.all { it.size == 7 })
        assertEquals(1, summary.weeks.flatten().count { it.isToday })
    }

    @Test
    fun cubanNutrition_proteinEquivalentsAndTimeOverridesWork() {
        assertTrue(CubanNutritionGuide.proteinEquivalents.size >= 8)
        val eggs = CubanNutritionGuide.proteinEquivalents.first { it.foodName.contains("Huevos") }
        assertTrue(eggs.portionForGrams(25).startsWith("4"))
        assertTrue(eggs.portionForGrams(50).startsWith("8"))

        val plan = CubanNutritionGuide.getPlanForGoal(TrainingGoal.MUSCLE_GAIN)
        val key = MealTimeOverridesCodec.keyFor(TrainingGoal.MUSCLE_GAIN, 0)
        val updated = CubanNutritionGuide.applyTimeOverrides(
            TrainingGoal.MUSCLE_GAIN,
            plan.mealSlots,
            mapOf(key to (6 to 15))
        )
        assertEquals(6, updated[0].hour24)
        assertEquals(15, updated[0].minute)
        assertEquals("6:15 AM", updated[0].timeWindow)
        assertEquals("12:00 AM", MealTimeOverridesCodec.formatClock12h(0, 0))
        assertEquals("12:30 PM", MealTimeOverridesCodec.formatClock12h(12, 30))
        assertEquals("7:45 PM", MealTimeOverridesCodec.formatClock12h(19, 45))
    }

    @Test
    fun csvExporter_escapesCommasAndQuotesCorrectly() {
        val log = WorkoutLog(
            id = 1L,
            programName = "Mi \"Plan\", Pro",
            dayTitle = "Día 1, Empuje",
            completedAtMillis = 1_733_126_400_000L,
            durationMinutes = 50,
            totalVolumeKg = 800f,
            totalSets = 1,
            sets = listOf(
                LoggedSet("bench_press", "Press de Banca Plano", MuscleGroup.CHEST, 1, 80f, 10, SetType.FAILURE)
            )
        )
        val csv = CsvExporter.exportWorkoutsToCsv(listOf(log), WeightUnit.KG)
        val lines = csv.trim().lines()
        assertEquals(2, lines.size)
        assertTrue(lines[0].contains("Peso(kg)"))
        assertTrue(lines[1].contains("\"Mi \"\"Plan\"\", Pro\""))
        assertTrue(lines[1].contains("\"Día 1, Empuje\""))
        assertTrue(lines[1].contains("Al fallo"))
    }

    @Test
    fun setType_cyclesAndWarmupDoesNotCountAsEffective() {
        assertEquals(SetType.WARMUP, SetType.NORMAL.next())
        assertEquals(SetType.DROP_SET, SetType.WARMUP.next())
        assertEquals(SetType.FAILURE, SetType.DROP_SET.next())
        assertEquals(SetType.NORMAL, SetType.FAILURE.next())
        assertFalse(SetType.WARMUP.countsAsEffective)
        assertTrue(SetType.NORMAL.countsAsEffective)
        assertTrue(SetType.DROP_SET.countsAsEffective)
        assertTrue(SetType.FAILURE.countsAsEffective)
    }

    @Test
    fun shareableSummaryAndCustomRoute_formatProperly() {
        val bench = HypertrophyCatalog.getExerciseById("bench_press")!!
        val log = WorkoutLog(
            id = 5L,
            programName = "Push Pull Legs",
            dayTitle = "Día 1 · Empuje",
            completedAtMillis = 1_000_000L,
            durationMinutes = 48,
            totalVolumeKg = 800f,
            totalSets = 1,
            sets = listOf(
                LoggedSet(bench.id, bench.name, bench.primaryMuscle, 1, 40f, 10, SetType.WARMUP),
                LoggedSet(bench.id, bench.name, bench.primaryMuscle, 2, 80f, 10, SetType.NORMAL)
            )
        )
        val share = DecimalInputUtils.formatShareableWorkoutSummary(log, WeightUnit.KG)
        assertTrue(share.contains("HiperGym"))
        assertTrue(share.contains("1 series efectivas"))
        assertTrue(share.contains("80 kg × 10"))

        assertEquals(
            "custom_routine?programId=ppl_6&duplicate=true",
            HiperGymRoutes.customRoutineRoute("ppl_6", duplicate = true)
        )
    }
}
