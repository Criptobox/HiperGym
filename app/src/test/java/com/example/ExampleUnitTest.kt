package com.example

import com.example.data.catalog.HypertrophyCatalog
import com.example.domain.model.ExerciseAnimationType
import com.example.ui.components.computeHypertrophyTempo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun catalog_allProgramExercisesExist() {
        assertTrue(HypertrophyCatalog.programs.isNotEmpty())
        HypertrophyCatalog.programs.forEach { program ->
            assertTrue(program.days.isNotEmpty())
            program.days.forEach { day ->
                assertTrue(day.exercises.isNotEmpty())
                day.exercises.forEach { routineEx ->
                    val found = HypertrophyCatalog.getExerciseById(routineEx.exerciseId)
                    assertNotNull("Missing exercise: ${routineEx.exerciseId}", found)
                }
            }
        }
    }

    @Test
    fun catalog_coversAllAnimationTypes() {
        val covered = HypertrophyCatalog.exercises.map { it.animationType }.toSet()
        assertEquals(ExerciseAnimationType.entries.toSet(), covered)
    }

    @Test
    fun hypertrophyTempo_staysWithinBounds() {
        for (i in 0..100) {
            val state = computeHypertrophyTempo(i / 100f)
            assertTrue(state.progress in 0f..1f)
        }
    }

    @Test
    fun routes_buildExerciseDetailRouteCorrectly() {
        assertEquals(
            "exercise_detail/bench_press",
            com.example.ui.navigation.HiperGymRoutes.exerciseDetailRoute("bench_press")
        )
    }

    @Test
    fun weeklyGoalPercent_handlesZeroPartialFullAndZeroTarget() {
        assertEquals(0f, com.example.ui.computeWeeklyGoalPercent(0, 80), 0.01f)
        assertEquals(50f, com.example.ui.computeWeeklyGoalPercent(40, 80), 0.01f)
        assertEquals(100f, com.example.ui.computeWeeklyGoalPercent(100, 80), 0.01f)
        assertEquals(0f, com.example.ui.computeWeeklyGoalPercent(10, 0), 0.01f)
    }

    @Test
    fun progressiveOverload_computesWeightAndRepDeltasAcrossSessions() {
        val olderSession = com.example.domain.model.WorkoutLog(
            id = 1L,
            programName = "Push Pull Legs",
            dayTitle = "Día 1 · Empuje",
            completedAtMillis = 1_000_000L,
            durationMinutes = 45,
            totalVolumeKg = 1440f,
            totalSets = 2,
            sets = listOf(
                com.example.domain.model.LoggedSet(
                    exerciseId = "bench_press",
                    exerciseName = "Press de Banca Plano",
                    primaryMuscle = com.example.domain.model.MuscleGroup.CHEST,
                    setNumber = 1,
                    weightKg = 80f,
                    reps = 9
                ),
                com.example.domain.model.LoggedSet(
                    exerciseId = "bench_press",
                    exerciseName = "Press de Banca Plano",
                    primaryMuscle = com.example.domain.model.MuscleGroup.CHEST,
                    setNumber = 2,
                    weightKg = 80f,
                    reps = 9
                )
            )
        )
        val newerSession = com.example.domain.model.WorkoutLog(
            id = 2L,
            programName = "Push Pull Legs",
            dayTitle = "Día 4 · Empuje B",
            completedAtMillis = 2_000_000L,
            durationMinutes = 48,
            totalVolumeKg = 1650f,
            totalSets = 2,
            sets = listOf(
                com.example.domain.model.LoggedSet(
                    exerciseId = "bench_press",
                    exerciseName = "Press de Banca Plano",
                    primaryMuscle = com.example.domain.model.MuscleGroup.CHEST,
                    setNumber = 1,
                    weightKg = 82.5f,
                    reps = 10
                ),
                com.example.domain.model.LoggedSet(
                    exerciseId = "bench_press",
                    exerciseName = "Press de Banca Plano",
                    primaryMuscle = com.example.domain.model.MuscleGroup.CHEST,
                    setNumber = 2,
                    weightKg = 82.5f,
                    reps = 10
                )
            )
        )

        val summaries = com.example.domain.util.ProgressiveOverloadAnalyzer
            .buildExerciseOverloadSummaries(listOf(newerSession, olderSession))

        assertEquals(1, summaries.size)
        val bench = summaries.first()
        assertEquals(2, bench.sessions.size)
        assertEquals(82.5f, bench.allTimeMaxWeightKg, 0.01f)
        assertEquals(2.5f, bench.latestWeightDeltaKg ?: 0f, 0.01f)
        assertEquals(com.example.domain.util.OverloadTrend.IMPROVED, bench.latestTrend)
        assertEquals(com.example.domain.util.OverloadTrend.BASELINE, bench.sessions.last().trend)

        val detailed = com.example.domain.util.ProgressiveOverloadAnalyzer
            .buildDetailedSessionHistory(listOf(newerSession, olderSession))
        assertEquals(2, detailed.size)
        assertEquals(2L, detailed.first().log.id)
        assertEquals(2, detailed.first().exerciseGroups.first().sets.size)
        assertEquals(2, detailed.first().exerciseGroups.first().previousRepsDelta)
    }

    @Test
    fun estimateOneRepMax_usesEpleyFormula() {
        val est = com.example.domain.util.ProgressiveOverloadAnalyzer.estimateOneRepMax(100f, 10)
        assertEquals(133.33f, est, 0.1f)
        assertEquals(100f, com.example.domain.util.ProgressiveOverloadAnalyzer.estimateOneRepMax(100f, 1), 0.01f)
        assertEquals(0f, com.example.domain.util.ProgressiveOverloadAnalyzer.estimateOneRepMax(100f, 0), 0.01f)
    }

    @Test
    fun nutritionTips_generatesValidGuideForEveryExercise() {
        HypertrophyCatalog.exercises.forEach { exercise ->
            com.example.domain.model.TrainingGoal.entries.forEach { goal ->
                val guide = com.example.domain.util.NutritionTipsProvider.getGuideForExercise(exercise, goal)
                assertTrue(guide.focusTag.isNotBlank())
                assertTrue(guide.dailyProteinTarget.isNotBlank())
                assertEquals(3, guide.tips.size)
                guide.tips.forEach { tip ->
                    assertTrue(tip.timingLabel.isNotBlank())
                    assertTrue(tip.title.isNotBlank())
                    assertTrue(tip.detail.isNotBlank())
                }
            }
        }
    }

    @Test
    fun catalog_hasProgramsForEveryTrainingGoal() {
        com.example.domain.model.TrainingGoal.entries.forEach { goal ->
            val matching = HypertrophyCatalog.programs.filter { it.goal == goal }
            assertTrue("Expected at least 2 programs for $goal", matching.size >= 2)
        }
    }

    @Test
    fun cubanNutritionGuide_providesMealSchedulesForEveryGoal() {
        com.example.domain.model.TrainingGoal.entries.forEach { goal ->
            val plan = com.example.domain.util.CubanNutritionGuide.getPlanForGoal(goal)
            assertTrue(plan.mealSlots.size >= 4)
            assertTrue(plan.goldenTips.isNotEmpty())
            plan.mealSlots.forEach { slot ->
                assertTrue(slot.timeWindow.isNotBlank())
                assertTrue(slot.foods.isNotEmpty())
            }
        }
    }

    @Test
    fun calorieMacroCalculator_adjustsCaloriesAndMacrosPerGoal() {
        val bulk = com.example.domain.util.CalorieMacroCalculator.calculate(
            weightKg = 75f,
            heightCm = 175f,
            ageYears = 25,
            sex = com.example.domain.util.BiologicalSex.MALE,
            activity = com.example.domain.util.ActivityLevel.MODERATE,
            goal = com.example.domain.model.TrainingGoal.MUSCLE_GAIN
        )
        val cut = com.example.domain.util.CalorieMacroCalculator.calculate(
            weightKg = 75f,
            heightCm = 175f,
            ageYears = 25,
            sex = com.example.domain.util.BiologicalSex.MALE,
            activity = com.example.domain.util.ActivityLevel.MODERATE,
            goal = com.example.domain.model.TrainingGoal.DEFINITION
        )
        val loss = com.example.domain.util.CalorieMacroCalculator.calculate(
            weightKg = 75f,
            heightCm = 175f,
            ageYears = 25,
            sex = com.example.domain.util.BiologicalSex.MALE,
            activity = com.example.domain.util.ActivityLevel.MODERATE,
            goal = com.example.domain.model.TrainingGoal.WEIGHT_LOSS
        )

        assertTrue(bulk.targetCaloriesKcal > bulk.maintenanceTdeeKcal)
        assertTrue(cut.targetCaloriesKcal < cut.maintenanceTdeeKcal)
        assertTrue(loss.targetCaloriesKcal < cut.targetCaloriesKcal)
        // Definition has highest protein per kg (2.0 vs 1.8 vs 1.6)
        assertTrue(cut.proteinGrams > bulk.proteinGrams)
        assertTrue(bulk.proteinGrams > loss.proteinGrams)
        assertEquals(100, bulk.proteinPercent + bulk.carbsPercent + bulk.fatPercent)
    }

    @Test
    fun weeklyWeightStats_groupsLogsByWeekAndComputesGain() {
        val weekOneMillis = 1_733_126_400_000L // Dec 2, 2024 (Monday)
        val weekTwoMillis = weekOneMillis + 7L * 24L * 60L * 60L * 1000L // +1 week

        val log1 = com.example.domain.model.WorkoutLog(
            id = 10L,
            programName = "PPL",
            dayTitle = "Empuje A",
            completedAtMillis = weekOneMillis,
            durationMinutes = 50,
            totalVolumeKg = 1200f,
            totalSets = 2,
            sets = listOf(
                com.example.domain.model.LoggedSet(
                    exerciseId = "bench_press",
                    exerciseName = "Press de Banca Plano",
                    primaryMuscle = com.example.domain.model.MuscleGroup.CHEST,
                    setNumber = 1,
                    weightKg = 70f,
                    reps = 8
                ),
                com.example.domain.model.LoggedSet(
                    exerciseId = "bench_press",
                    exerciseName = "Press de Banca Plano",
                    primaryMuscle = com.example.domain.model.MuscleGroup.CHEST,
                    setNumber = 2,
                    weightKg = 75f,
                    reps = 6
                )
            )
        )
        val log2 = com.example.domain.model.WorkoutLog(
            id = 11L,
            programName = "PPL",
            dayTitle = "Empuje B",
            completedAtMillis = weekTwoMillis,
            durationMinutes = 52,
            totalVolumeKg = 1360f,
            totalSets = 2,
            sets = listOf(
                com.example.domain.model.LoggedSet(
                    exerciseId = "bench_press",
                    exerciseName = "Press de Banca Plano",
                    primaryMuscle = com.example.domain.model.MuscleGroup.CHEST,
                    setNumber = 1,
                    weightKg = 80f,
                    reps = 8
                )
            )
        )

        val stats = com.example.domain.util.WeeklyWeightStatsAnalyzer
            .buildWeeklyExerciseStats(listOf(log2, log1))

        assertEquals(1, stats.size)
        val bench = stats.first()
        assertTrue(bench.isMainExercise)
        assertEquals(2, bench.weeklyPoints.size)
        assertEquals(75f, bench.startWeightKg, 0.01f)
        assertEquals(80f, bench.latestWeightKg, 0.01f)
        assertEquals(5f, bench.overallGainKg, 0.01f)
        assertEquals(5f, bench.weeklyPoints[1].deltaFromPreviousWeekKg ?: 0f, 0.01f)
    }

    @Test
    fun cubanNutritionGuide_mealSlotsHaveValidClockTimes() {
        com.example.domain.model.TrainingGoal.entries.forEach { goal ->
            val plan = com.example.domain.util.CubanNutritionGuide.getPlanForGoal(goal)
            plan.mealSlots.forEach { slot ->
                assertTrue("Invalid hour24 for ${slot.mealName}", slot.hour24 in 0..23)
                assertTrue("Invalid minute for ${slot.mealName}", slot.minute in 0..59)
            }
        }
    }

    @Test
    fun reminderScheduler_computesFutureDailyAndWeeklyTriggers() {
        val baseCal = java.util.Calendar.getInstance().apply {
            set(2025, java.util.Calendar.JANUARY, 5, 10, 0, 0) // Sunday 10:00
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val nowMillis = baseCal.timeInMillis

        // Daily trigger earlier than 10:00 should roll to tomorrow 07:30
        val nextMorning = com.example.notifications.ReminderScheduler.computeNextDailyTriggerMillis(
            nowMillis = nowMillis,
            hour24 = 7,
            minute = 30
        )
        assertTrue(nextMorning > nowMillis)
        val morningCal = java.util.Calendar.getInstance().apply { timeInMillis = nextMorning }
        assertEquals(6, morningCal.get(java.util.Calendar.DAY_OF_MONTH))
        assertEquals(7, morningCal.get(java.util.Calendar.HOUR_OF_DAY))
        assertEquals(30, morningCal.get(java.util.Calendar.MINUTE))

        // Daily trigger later than 10:00 should stay today at 19:45
        val tonight = com.example.notifications.ReminderScheduler.computeNextDailyTriggerMillis(
            nowMillis = nowMillis,
            hour24 = 19,
            minute = 45
        )
        val tonightCal = java.util.Calendar.getInstance().apply { timeInMillis = tonight }
        assertEquals(5, tonightCal.get(java.util.Calendar.DAY_OF_MONTH))
        assertEquals(19, tonightCal.get(java.util.Calendar.HOUR_OF_DAY))

        // Weekly trigger for Sunday 08:00 when now is Sunday 10:00 should roll +7 days
        val nextSunday = com.example.notifications.ReminderScheduler.computeNextWeeklyTriggerMillis(
            nowMillis = nowMillis,
            dayOfWeek = java.util.Calendar.SUNDAY,
            hour24 = 8,
            minute = 0
        )
        assertTrue(nextSunday > nowMillis)
        val sundayCal = java.util.Calendar.getInstance().apply { timeInMillis = nextSunday }
        assertEquals(12, sundayCal.get(java.util.Calendar.DAY_OF_MONTH))
        assertEquals(java.util.Calendar.SUNDAY, sundayCal.get(java.util.Calendar.DAY_OF_WEEK))
    }

    @Test
    fun overloadSuggestion_progressesWeightAtTopOfRangeAndRepsBelow() {
        val barbellEx = HypertrophyCatalog.getExerciseById("bench_press")!!
        val dumbbellEx = HypertrophyCatalog.getExerciseById("incline_db_press")!!

        // At top of range (12 of 8-12) -> +2.5 kg for barbell and reset to 8 reps
        val topSuggestion = com.example.domain.util.ProgressiveOverloadAnalyzer
            .computeOverloadSuggestion(
                exercise = barbellEx,
                targetRepsRange = "8-12",
                previousWeightKg = 80f,
                previousReps = 12
            )!!
        assertEquals(82.5f, topSuggestion.suggestedWeightKg, 0.01f)
        assertEquals(8, topSuggestion.suggestedReps)

        // At top of range (12 of 8-12) -> +1.25 kg for dumbbell
        val dbTopSuggestion = com.example.domain.util.ProgressiveOverloadAnalyzer
            .computeOverloadSuggestion(
                exercise = dumbbellEx,
                targetRepsRange = "8-12",
                previousWeightKg = 25f,
                previousReps = 12
            )!!
        assertEquals(26.25f, dbTopSuggestion.suggestedWeightKg, 0.01f)
        assertEquals(8, dbTopSuggestion.suggestedReps)

        // Below top of range (9 of 8-12) -> keep weight and +1 rep
        val repSuggestion = com.example.domain.util.ProgressiveOverloadAnalyzer
            .computeOverloadSuggestion(
                exercise = barbellEx,
                targetRepsRange = "8-12",
                previousWeightKg = 80f,
                previousReps = 9
            )!!
        assertEquals(80f, repSuggestion.suggestedWeightKg, 0.01f)
        assertEquals(10, repSuggestion.suggestedReps)
    }

    @Test
    fun githubUpdateChecker_normalizesRepoSlugAndComparesVersions() {
        assertEquals(
            "usuario/hipergym",
            com.example.update.GitHubUpdateChecker.normalizeRepoSlug("https://github.com/usuario/hipergym.git")
        )
        assertEquals(
            "usuario/hipergym",
            com.example.update.GitHubUpdateChecker.normalizeRepoSlug("  usuario/hipergym/  ")
        )
        assertEquals(
            null,
            com.example.update.GitHubUpdateChecker.normalizeRepoSlug("invalido")
        )

        assertTrue(com.example.update.GitHubUpdateChecker.isRemoteVersionNewer("v1.0.2", "1.0"))
        assertTrue(com.example.update.GitHubUpdateChecker.isRemoteVersionNewer("v1.1.0", "1.0.9"))
        assertTrue(!com.example.update.GitHubUpdateChecker.isRemoteVersionNewer("v1.0.0", "1.0"))
        assertTrue(!com.example.update.GitHubUpdateChecker.isRemoteVersionNewer("v1.0.1", "1.0.2"))
    }
}
