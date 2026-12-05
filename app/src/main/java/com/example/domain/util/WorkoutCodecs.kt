package com.example.domain.util

import com.example.domain.model.ActiveExerciseEntry
import com.example.domain.model.ActiveSetEntry
import com.example.domain.model.ActiveWorkoutState
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.Exercise
import com.example.domain.model.HypertrophyProgram
import com.example.domain.model.MuscleGroup
import com.example.domain.model.OverloadSuggestion
import com.example.domain.model.RoutineExercise
import com.example.domain.model.SetType
import com.example.domain.model.TrainingGoal
import com.example.domain.model.WeightUnit
import com.example.domain.model.WorkoutDay
import com.example.domain.model.WorkoutLog
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ActiveWorkoutDraftCodec {

    fun encode(state: ActiveWorkoutState): String {
        val root = JSONObject().apply {
            put("programId", state.programId)
            put("programName", state.programName)
            put("dayId", state.dayId)
            put("dayTitle", state.dayTitle)
            put("startedAtMillis", state.startedAtMillis)
            put("expandedExerciseId", state.expandedExerciseId ?: JSONObject.NULL)
            put("exercises", JSONArray().apply {
                state.exercises.forEach { entry ->
                    put(JSONObject().apply {
                        put("exerciseId", entry.exercise.id)
                        put("targetReps", entry.targetReps)
                        put("restSeconds", entry.restSeconds)
                        put("rirTarget", entry.rirTarget)
                        put("notes", entry.notes)
                        entry.overloadSuggestion?.let { sug ->
                            put("suggestion", JSONObject().apply {
                                put("previousWeightKg", sug.previousWeightKg.toDouble())
                                put("previousReps", sug.previousReps)
                                put("suggestedWeightKg", sug.suggestedWeightKg.toDouble())
                                put("suggestedReps", sug.suggestedReps)
                                put("reasonEs", sug.reasonEs)
                            })
                        }
                        put("sets", JSONArray().apply {
                            entry.sets.forEach { s ->
                                put(JSONObject().apply {
                                    put("setNumber", s.setNumber)
                                    put("weightKg", s.weightKg)
                                    put("reps", s.reps)
                                    put("isCompleted", s.isCompleted)
                                    put("setType", s.setType.name)
                                })
                            }
                        })
                    })
                }
            })
        }
        return root.toString()
    }

    fun decode(jsonText: String, exerciseLookup: (String) -> Exercise?): ActiveWorkoutState? {
        return runCatching {
            val root = JSONObject(jsonText)
            val exArr = root.optJSONArray("exercises") ?: return null
            val entries = buildList {
                for (i in 0 until exArr.length()) {
                    val obj = exArr.getJSONObject(i)
                    val exId = obj.optString("exerciseId", "")
                    val exercise = exerciseLookup(exId) ?: continue
                    val setsArr = obj.optJSONArray("sets") ?: JSONArray()
                    val sets = buildList {
                        for (j in 0 until setsArr.length()) {
                            val s = setsArr.getJSONObject(j)
                            val setType = runCatching {
                                SetType.valueOf(s.optString("setType", SetType.NORMAL.name))
                            }.getOrDefault(SetType.NORMAL)
                            add(
                                ActiveSetEntry(
                                    setNumber = s.optInt("setNumber", j + 1),
                                    weightKg = s.optString("weightKg", "0"),
                                    reps = s.optString("reps", "10"),
                                    isCompleted = s.optBoolean("isCompleted", false),
                                    setType = setType
                                )
                            )
                        }
                    }
                    if (sets.isEmpty()) continue
                    val sugObj = obj.optJSONObject("suggestion")
                    val suggestion = sugObj?.let {
                        OverloadSuggestion(
                            previousWeightKg = it.optDouble("previousWeightKg", 0.0).toFloat(),
                            previousReps = it.optInt("previousReps", 0),
                            suggestedWeightKg = it.optDouble("suggestedWeightKg", 0.0).toFloat(),
                            suggestedReps = it.optInt("suggestedReps", 0),
                            reasonEs = it.optString("reasonEs", "")
                        )
                    }
                    add(
                        ActiveExerciseEntry(
                            exercise = exercise,
                            targetReps = obj.optString("targetReps", "8-12"),
                            restSeconds = obj.optInt("restSeconds", 90),
                            rirTarget = obj.optString("rirTarget", "RIR 1-2"),
                            sets = sets,
                            overloadSuggestion = suggestion,
                            notes = obj.optString("notes", "")
                        )
                    )
                }
            }
            if (entries.isEmpty()) return null
            val expanded = if (root.isNull("expandedExerciseId")) null
            else root.optString("expandedExerciseId").takeIf { it.isNotBlank() }

            ActiveWorkoutState(
                programId = root.optString("programId", ""),
                programName = root.optString("programName", "Entreno"),
                dayId = root.optString("dayId", ""),
                dayTitle = root.optString("dayTitle", "Sesión"),
                startedAtMillis = root.optLong("startedAtMillis", System.currentTimeMillis()),
                exercises = entries,
                expandedExerciseId = expanded
            )
        }.getOrNull()
    }
}

object CustomProgramCodec {

    fun encode(program: HypertrophyProgram): String {
        val root = JSONObject().apply {
            put("id", program.id)
            put("name", program.name)
            put("subtitle", program.subtitle)
            put("daysPerWeek", program.daysPerWeek)
            put("level", program.level.name)
            put("goal", program.goal.name)
            put("goalBadge", program.goalBadge)
            put("scientificRationale", program.scientificRationale)
            put("days", JSONArray().apply {
                program.days.forEach { day ->
                    put(JSONObject().apply {
                        put("id", day.id)
                        put("title", day.title)
                        put("focusSummary", day.focusSummary)
                        put("estimatedMinutes", day.estimatedMinutes)
                        put("exercises", JSONArray().apply {
                            day.exercises.forEach { re ->
                                put(JSONObject().apply {
                                    put("exerciseId", re.exerciseId)
                                    put("targetSets", re.targetSets)
                                    put("targetReps", re.targetReps)
                                    put("restSeconds", re.restSeconds)
                                    put("rirTarget", re.rirTarget)
                                    put("coachCue", re.coachCue)
                                })
                            }
                        })
                    })
                }
            })
        }
        return root.toString()
    }

    fun decode(jsonText: String, exerciseLookup: (String) -> Exercise?): HypertrophyProgram? {
        return runCatching {
            val root = JSONObject(jsonText)
            val id = root.optString("id", "").ifBlank { return null }
            val name = root.optString("name", "").ifBlank { return null }
            val level = runCatching {
                DifficultyLevel.valueOf(root.optString("level", DifficultyLevel.INTERMEDIATE.name))
            }.getOrDefault(DifficultyLevel.INTERMEDIATE)
            val goal = runCatching {
                TrainingGoal.valueOf(root.optString("goal", TrainingGoal.MUSCLE_GAIN.name))
            }.getOrDefault(TrainingGoal.MUSCLE_GAIN)

            val daysArr = root.optJSONArray("days") ?: JSONArray()
            val days = buildList {
                for (i in 0 until daysArr.length()) {
                    val d = daysArr.getJSONObject(i)
                    val exArr = d.optJSONArray("exercises") ?: JSONArray()
                    val routineExercises = buildList {
                        for (j in 0 until exArr.length()) {
                            val r = exArr.getJSONObject(j)
                            val exId = r.optString("exerciseId", "")
                            if (exId.isBlank() || exerciseLookup(exId) == null) continue
                            add(
                                RoutineExercise(
                                    exerciseId = exId,
                                    targetSets = r.optInt("targetSets", 3).coerceIn(1, 12),
                                    targetReps = r.optString("targetReps", "8-12").ifBlank { "8-12" },
                                    restSeconds = r.optInt("restSeconds", 90).coerceIn(15, 360),
                                    rirTarget = r.optString("rirTarget", "RIR 1-2").ifBlank { "RIR 1-2" },
                                    coachCue = r.optString("coachCue", "")
                                )
                            )
                        }
                    }
                    if (routineExercises.isNotEmpty()) {
                        add(
                            WorkoutDay(
                                id = d.optString("id", "${id}_day_${i + 1}"),
                                title = d.optString("title", "Día ${i + 1}"),
                                focusSummary = d.optString("focusSummary", "Rutina personalizada"),
                                estimatedMinutes = d.optInt(
                                    "estimatedMinutes",
                                    (routineExercises.sumOf { it.targetSets } * 3).coerceIn(20, 120)
                                ),
                                exercises = routineExercises
                            )
                        )
                    }
                }
            }
            if (days.isEmpty()) return null

            val muscleSets = computeWeeklyMuscleSets(days, exerciseLookup)
            HypertrophyProgram(
                id = id,
                name = name,
                subtitle = root.optString("subtitle", "Rutina personalizada"),
                daysPerWeek = root.optInt("daysPerWeek", days.size).coerceIn(1, 7),
                level = level,
                goal = goal,
                goalBadge = root.optString("goalBadge", "PERSONALIZADA · ${days.size} DÍAS"),
                scientificRationale = root.optString(
                    "scientificRationale",
                    "Plan creado por ti en HiperGym. Ajusta series, repeticiones y descanso según tu recuperación."
                ),
                weeklyMuscleSets = muscleSets,
                days = days,
                isCustom = true
            )
        }.getOrNull()
    }

    fun computeWeeklyMuscleSets(
        days: List<WorkoutDay>,
        exerciseLookup: (String) -> Exercise?
    ): Map<MuscleGroup, Int> {
        val map = linkedMapOf<MuscleGroup, Int>()
        days.forEach { day ->
            day.exercises.forEach { re ->
                val ex = exerciseLookup(re.exerciseId) ?: return@forEach
                map[ex.primaryMuscle] = (map[ex.primaryMuscle] ?: 0) + re.targetSets
            }
        }
        return map
    }
}

object MealTimeOverridesCodec {

    fun keyFor(goal: TrainingGoal, slotIndex: Int): String = "${goal.name}_$slotIndex"

    fun decode(jsonText: String): Map<String, Pair<Int, Int>> {
        if (jsonText.isBlank()) return emptyMap()
        return runCatching {
            val root = JSONObject(jsonText)
            val result = linkedMapOf<String, Pair<Int, Int>>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val raw = root.optString(key, "")
                val parts = raw.split(":")
                if (parts.size == 2) {
                    val h = parts[0].toIntOrNull()
                    val m = parts[1].toIntOrNull()
                    if (h != null && m != null && h in 0..23 && m in 0..59) {
                        result[key] = h to m
                    }
                }
            }
            result
        }.getOrDefault(emptyMap())
    }

    fun encode(overrides: Map<String, Pair<Int, Int>>): String {
        if (overrides.isEmpty()) return ""
        val root = JSONObject()
        overrides.forEach { (key, time) ->
            val h = time.first.coerceIn(0, 23)
            val m = time.second.coerceIn(0, 59)
            root.put(key, String.format(Locale.US, "%02d:%02d", h, m))
        }
        return root.toString()
    }

    fun formatClock12h(hour24: Int, minute: Int): String {
        val h = hour24.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        val suffix = if (h < 12) "AM" else "PM"
        val h12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return String.format(Locale.US, "%d:%02d %s", h12, m, suffix)
    }
}

object CsvExporter {

    fun exportWorkoutsToCsv(
        history: List<WorkoutLog>,
        unit: WeightUnit = WeightUnit.KG
    ): String {
        val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val sb = StringBuilder()
        sb.appendLine("Fecha,Programa,Dia,DuracionMin,Ejercicio,Musculo,Serie,TipoSerie,Peso(${unit.symbol}),Repeticiones,Volumen(${unit.symbol})")
        history.sortedByDescending { it.completedAtMillis }.forEach { log ->
            val dateStr = dateFmt.format(Date(log.completedAtMillis))
            log.sets.forEach { set ->
                val displayWeight = WeightUnitConverter.formatFromKg(set.weightKg, unit)
                val displayVol = WeightUnitConverter.formatFromKg(set.weightKg * set.reps, unit)
                sb.appendLine(
                    listOf(
                        escape(dateStr),
                        escape(log.programName),
                        escape(log.dayTitle),
                        log.durationMinutes.toString(),
                        escape(set.exerciseName),
                        escape(set.primaryMuscle.labelEs),
                        set.setNumber.toString(),
                        escape(set.setType.labelEs),
                        displayWeight,
                        set.reps.toString(),
                        displayVol
                    ).joinToString(",")
                )
            }
        }
        return sb.toString()
    }

    private fun escape(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
