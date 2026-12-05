package com.example.domain.util

import com.example.data.local.UserPreferenceEntity
import com.example.domain.model.BodyMeasurementEntry
import com.example.domain.model.BodyWeightEntry
import com.example.domain.model.DailyHabitStatus
import com.example.domain.model.LoggedSet
import com.example.domain.model.MuscleGroup
import com.example.domain.model.SetType
import com.example.domain.model.WorkoutLog
import org.json.JSONArray
import org.json.JSONObject

data class LocalBackupSnapshot(
    val schemaVersion: Int = 2,
    val exportedAtMillis: Long,
    val preferences: UserPreferenceEntity,
    val workouts: List<WorkoutLog>,
    val bodyWeights: List<BodyWeightEntry>,
    val bodyMeasurements: List<BodyMeasurementEntry>,
    val dailyHabits: List<DailyHabitStatus>,
    val customProgramsJson: List<String> = emptyList()
)

data class BackupRestoreSummary(
    val workoutsCount: Int,
    val weightsCount: Int,
    val measurementsCount: Int,
    val habitsCount: Int,
    val customProgramsCount: Int = 0
)

object LocalBackupManager {

    fun toJson(snapshot: LocalBackupSnapshot): String {
        val root = JSONObject().apply {
            put("schemaVersion", snapshot.schemaVersion)
            put("exportedAtMillis", snapshot.exportedAtMillis)
            put("preferences", JSONObject().apply {
                put("selectedProgramId", snapshot.preferences.selectedProgramId)
                put("selectedGoalName", snapshot.preferences.selectedGoalName)
                put("darkTheme", snapshot.preferences.darkTheme)
                put("vibrationEnabled", snapshot.preferences.vibrationEnabled)
                put("weeklyWeightReminderEnabled", snapshot.preferences.weeklyWeightReminderEnabled)
                put("mealNotificationsEnabled", snapshot.preferences.mealNotificationsEnabled)
                put("weightReminderDayOfWeek", snapshot.preferences.weightReminderDayOfWeek)
                put("weightReminderHour", snapshot.preferences.weightReminderHour)
                put("githubRepoSlug", snapshot.preferences.githubRepoSlug)
                put("weightUnitName", snapshot.preferences.weightUnitName)
                put("keepScreenOn", snapshot.preferences.keepScreenOn)
                put("calcWeightKg", snapshot.preferences.calcWeightKg.toDouble())
                put("calcHeightCm", snapshot.preferences.calcHeightCm.toDouble())
                put("calcAgeYears", snapshot.preferences.calcAgeYears)
                put("calcSexName", snapshot.preferences.calcSexName)
                put("calcActivityName", snapshot.preferences.calcActivityName)
                put("mealTimeOverridesJson", snapshot.preferences.mealTimeOverridesJson)
            })
            put("workouts", JSONArray().apply {
                snapshot.workouts.forEach { log ->
                    put(JSONObject().apply {
                        put("programName", log.programName)
                        put("dayTitle", log.dayTitle)
                        put("completedAtMillis", log.completedAtMillis)
                        put("durationMinutes", log.durationMinutes)
                        put("totalVolumeKg", log.totalVolumeKg.toDouble())
                        put("totalSets", log.totalSets)
                        put("sets", JSONArray().apply {
                            log.sets.forEach { s ->
                                put(JSONObject().apply {
                                    put("exerciseId", s.exerciseId)
                                    put("exerciseName", s.exerciseName)
                                    put("primaryMuscle", s.primaryMuscle.name)
                                    put("setNumber", s.setNumber)
                                    put("weightKg", s.weightKg.toDouble())
                                    put("reps", s.reps)
                                    put("setType", s.setType.name)
                                })
                            }
                        })
                    })
                }
            })
            put("bodyWeights", JSONArray().apply {
                snapshot.bodyWeights.forEach { w ->
                    put(JSONObject().apply {
                        put("weightKg", w.weightKg.toDouble())
                        put("recordedAtMillis", w.recordedAtMillis)
                        put("note", w.note)
                    })
                }
            })
            put("bodyMeasurements", JSONArray().apply {
                snapshot.bodyMeasurements.forEach { m ->
                    put(JSONObject().apply {
                        if (m.waistCm != null) put("waistCm", m.waistCm.toDouble()) else put("waistCm", JSONObject.NULL)
                        if (m.armCm != null) put("armCm", m.armCm.toDouble()) else put("armCm", JSONObject.NULL)
                        if (m.chestCm != null) put("chestCm", m.chestCm.toDouble()) else put("chestCm", JSONObject.NULL)
                        put("recordedAtMillis", m.recordedAtMillis)
                    })
                }
            })
            put("dailyHabits", JSONArray().apply {
                snapshot.dailyHabits.forEach { h ->
                    put(JSONObject().apply {
                        put("dateKey", h.dateKey)
                        put("waterGlasses", h.waterGlasses)
                        put("creatineTaken", h.creatineTaken)
                        put("proteinGoalMet", h.proteinGoalMet)
                    })
                }
            })
            put("customPrograms", JSONArray().apply {
                snapshot.customProgramsJson.forEach { rawProgramJson ->
                    runCatching { JSONObject(rawProgramJson) }.getOrNull()?.let { put(it) }
                }
            })
        }
        return root.toString(2)
    }

    fun fromJson(jsonText: String): LocalBackupSnapshot {
        val root = JSONObject(jsonText)
        val schemaVersion = root.optInt("schemaVersion", 1)
        val exportedAt = root.optLong("exportedAtMillis", System.currentTimeMillis())

        val prefObj = root.optJSONObject("preferences")
        val prefs = if (prefObj != null) {
            val rawSlug = prefObj.optString("githubRepoSlug", "")
                .ifBlank { UserPreferenceEntity.DEFAULT_GITHUB_REPO }
            UserPreferenceEntity(
                id = 1,
                selectedProgramId = prefObj.optString("selectedProgramId", "ppl_6"),
                selectedGoalName = prefObj.optString("selectedGoalName", "MUSCLE_GAIN"),
                darkTheme = prefObj.optBoolean("darkTheme", true),
                vibrationEnabled = prefObj.optBoolean("vibrationEnabled", true),
                weeklyWeightReminderEnabled = prefObj.optBoolean("weeklyWeightReminderEnabled", false),
                mealNotificationsEnabled = prefObj.optBoolean("mealNotificationsEnabled", false),
                weightReminderDayOfWeek = prefObj.optInt("weightReminderDayOfWeek", 2),
                weightReminderHour = prefObj.optInt("weightReminderHour", 8),
                githubRepoSlug = rawSlug,
                weightUnitName = prefObj.optString("weightUnitName", "KG").ifBlank { "KG" },
                keepScreenOn = prefObj.optBoolean("keepScreenOn", false),
                calcWeightKg = prefObj.optDouble("calcWeightKg", 70.0).toFloat().coerceIn(25f, 300f),
                calcHeightCm = prefObj.optDouble("calcHeightCm", 172.0).toFloat().coerceIn(100f, 240f),
                calcAgeYears = prefObj.optInt("calcAgeYears", 26).coerceIn(12, 99),
                calcSexName = prefObj.optString("calcSexName", "MALE").ifBlank { "MALE" },
                calcActivityName = prefObj.optString("calcActivityName", "MODERATE").ifBlank { "MODERATE" },
                mealTimeOverridesJson = prefObj.optString("mealTimeOverridesJson", "")
            )
        } else {
            UserPreferenceEntity()
        }

        val workoutsArr = root.optJSONArray("workouts") ?: JSONArray()
        val workouts = buildList {
            for (i in 0 until workoutsArr.length()) {
                val obj = workoutsArr.getJSONObject(i)
                val setsArr = obj.optJSONArray("sets") ?: JSONArray()
                val sets = buildList {
                    for (j in 0 until setsArr.length()) {
                        val s = setsArr.getJSONObject(j)
                        val muscle = runCatching {
                            MuscleGroup.valueOf(s.optString("primaryMuscle", MuscleGroup.CHEST.name))
                        }.getOrDefault(MuscleGroup.CHEST)
                        val setType = runCatching {
                            SetType.valueOf(s.optString("setType", SetType.NORMAL.name))
                        }.getOrDefault(SetType.NORMAL)
                        add(
                            LoggedSet(
                                exerciseId = s.getString("exerciseId"),
                                exerciseName = s.optString("exerciseName", ""),
                                primaryMuscle = muscle,
                                setNumber = s.optInt("setNumber", j + 1),
                                weightKg = s.optDouble("weightKg", 0.0).toFloat(),
                                reps = s.optInt("reps", 0),
                                setType = setType
                            )
                        )
                    }
                }
                add(
                    WorkoutLog(
                        programName = obj.optString("programName", "HiperGym"),
                        dayTitle = obj.optString("dayTitle", "Sesión"),
                        completedAtMillis = obj.optLong("completedAtMillis", exportedAt),
                        durationMinutes = obj.optInt("durationMinutes", 30),
                        totalVolumeKg = obj.optDouble("totalVolumeKg", 0.0).toFloat(),
                        totalSets = obj.optInt("totalSets", sets.size),
                        sets = sets
                    )
                )
            }
        }

        val weightsArr = root.optJSONArray("bodyWeights") ?: JSONArray()
        val weights = buildList {
            for (i in 0 until weightsArr.length()) {
                val obj = weightsArr.getJSONObject(i)
                add(
                    BodyWeightEntry(
                        weightKg = obj.getDouble("weightKg").toFloat(),
                        recordedAtMillis = obj.optLong("recordedAtMillis", exportedAt),
                        note = obj.optString("note", "")
                    )
                )
            }
        }

        val measArr = root.optJSONArray("bodyMeasurements") ?: JSONArray()
        val measurements = buildList {
            for (i in 0 until measArr.length()) {
                val obj = measArr.getJSONObject(i)
                add(
                    BodyMeasurementEntry(
                        waistCm = if (obj.isNull("waistCm")) null else obj.optDouble("waistCm").toFloat(),
                        armCm = if (obj.isNull("armCm")) null else obj.optDouble("armCm").toFloat(),
                        chestCm = if (obj.isNull("chestCm")) null else obj.optDouble("chestCm").toFloat(),
                        recordedAtMillis = obj.optLong("recordedAtMillis", exportedAt)
                    )
                )
            }
        }

        val habitsArr = root.optJSONArray("dailyHabits") ?: JSONArray()
        val habits = buildList {
            for (i in 0 until habitsArr.length()) {
                val obj = habitsArr.getJSONObject(i)
                val dateKey = obj.optString("dateKey", "")
                if (dateKey.isNotBlank()) {
                    add(
                        DailyHabitStatus(
                            dateKey = dateKey,
                            waterGlasses = obj.optInt("waterGlasses", 0),
                            creatineTaken = obj.optBoolean("creatineTaken", false),
                            proteinGoalMet = obj.optBoolean("proteinGoalMet", false)
                        )
                    )
                }
            }
        }

        val customArr = root.optJSONArray("customPrograms") ?: JSONArray()
        val customProgramsJson = buildList {
            for (i in 0 until customArr.length()) {
                val obj = customArr.optJSONObject(i)
                if (obj != null && obj.optString("id", "").isNotBlank()) {
                    add(obj.toString())
                }
            }
        }

        return LocalBackupSnapshot(
            schemaVersion = schemaVersion,
            exportedAtMillis = exportedAt,
            preferences = prefs,
            workouts = workouts,
            bodyWeights = weights,
            bodyMeasurements = measurements,
            dailyHabits = habits,
            customProgramsJson = customProgramsJson
        )
    }
}
