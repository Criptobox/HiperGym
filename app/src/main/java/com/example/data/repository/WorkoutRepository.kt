package com.example.data.repository

import com.example.data.catalog.HypertrophyCatalog
import com.example.data.local.ActiveWorkoutDraftEntity
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.BodyWeightEntity
import com.example.data.local.CustomProgramEntity
import com.example.data.local.DailyHabitEntity
import com.example.data.local.LoggedSetEntity
import com.example.data.local.UserPreferenceEntity
import com.example.data.local.WorkoutDao
import com.example.data.local.WorkoutLogEntity
import com.example.data.local.WorkoutWithSets
import com.example.domain.model.ActiveWorkoutState
import com.example.domain.model.BodyMeasurementEntry
import com.example.domain.model.BodyWeightEntry
import com.example.domain.model.DailyHabitStatus
import com.example.domain.model.Exercise
import com.example.domain.model.HypertrophyProgram
import com.example.domain.model.LoggedSet
import com.example.domain.model.MuscleGroup
import com.example.domain.model.SetType
import com.example.domain.model.WorkoutLog
import com.example.domain.util.ActiveWorkoutDraftCodec
import com.example.domain.util.BackupRestoreSummary
import com.example.domain.util.CustomProgramCodec
import com.example.domain.util.LocalBackupSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

class WorkoutRepository(private val dao: WorkoutDao) {

    val programs: List<HypertrophyProgram> = HypertrophyCatalog.programs
    val exercises: List<Exercise> = HypertrophyCatalog.exercises

    fun getExerciseById(id: String): Exercise? = HypertrophyCatalog.getExerciseById(id)

    fun observePreferences(): Flow<UserPreferenceEntity> =
        dao.observePreferences().map { it ?: UserPreferenceEntity() }

    suspend fun getPreferencesOnce(): UserPreferenceEntity =
        dao.getPreferencesOnce() ?: UserPreferenceEntity()

    suspend fun savePreferences(prefs: UserPreferenceEntity) {
        dao.savePreferences(prefs)
    }

    fun observeCustomPrograms(): Flow<List<HypertrophyProgram>> =
        dao.observeCustomPrograms().map { entities ->
            entities.mapNotNull { entity ->
                CustomProgramCodec.decode(entity.programJson, ::getExerciseById)
            }
        }

    suspend fun saveCustomProgram(program: HypertrophyProgram) {
        val custom = program.copy(
            isCustom = true,
            weeklyMuscleSets = CustomProgramCodec.computeWeeklyMuscleSets(program.days, ::getExerciseById)
        )
        dao.upsertCustomProgram(
            CustomProgramEntity(
                id = custom.id,
                name = custom.name,
                programJson = CustomProgramCodec.encode(custom),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteCustomProgram(programId: String) {
        dao.deleteCustomProgramById(programId)
    }

    suspend fun loadActiveWorkoutDraft(): ActiveWorkoutState? {
        val entity = dao.getActiveWorkoutDraft() ?: return null
        return ActiveWorkoutDraftCodec.decode(entity.draftJson, ::getExerciseById)
    }

    suspend fun saveActiveWorkoutDraft(state: ActiveWorkoutState) {
        dao.saveActiveWorkoutDraft(
            ActiveWorkoutDraftEntity(
                id = 1,
                draftJson = ActiveWorkoutDraftCodec.encode(state),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearActiveWorkoutDraft() {
        dao.clearActiveWorkoutDraft()
    }

    fun observeBodyWeights(): Flow<List<BodyWeightEntry>> =
        dao.observeBodyWeights().map { list ->
            list.map { entity ->
                BodyWeightEntry(
                    id = entity.id,
                    weightKg = entity.weightKg,
                    recordedAtMillis = entity.recordedAtMillis,
                    note = entity.note
                )
            }
        }

    suspend fun addBodyWeight(weightKg: Float, note: String = "") {
        dao.insertBodyWeight(
            BodyWeightEntity(
                weightKg = weightKg,
                recordedAtMillis = System.currentTimeMillis(),
                note = note.trim()
            )
        )
    }

    suspend fun deleteBodyWeight(id: Long) {
        dao.deleteBodyWeightById(id)
    }

    fun observeBodyMeasurements(): Flow<List<BodyMeasurementEntry>> =
        dao.observeBodyMeasurements().map { list ->
            list.map { entity ->
                BodyMeasurementEntry(
                    id = entity.id,
                    waistCm = entity.waistCm,
                    armCm = entity.armCm,
                    chestCm = entity.chestCm,
                    recordedAtMillis = entity.recordedAtMillis
                )
            }
        }

    suspend fun addBodyMeasurement(waistCm: Float?, armCm: Float?, chestCm: Float?) {
        if (waistCm == null && armCm == null && chestCm == null) return
        dao.insertBodyMeasurement(
            BodyMeasurementEntity(
                waistCm = waistCm,
                armCm = armCm,
                chestCm = chestCm,
                recordedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteBodyMeasurement(id: Long) {
        dao.deleteBodyMeasurementById(id)
    }

    fun observeDailyHabit(dateKey: String): Flow<DailyHabitStatus> =
        dao.observeDailyHabit(dateKey).map { entity ->
            if (entity == null) {
                DailyHabitStatus(dateKey = dateKey)
            } else {
                DailyHabitStatus(
                    dateKey = entity.dateKey,
                    waterGlasses = entity.waterGlasses,
                    creatineTaken = entity.creatineTaken,
                    proteinGoalMet = entity.proteinGoalMet
                )
            }
        }

    suspend fun saveDailyHabit(status: DailyHabitStatus) {
        dao.saveDailyHabit(
            DailyHabitEntity(
                dateKey = status.dateKey,
                waterGlasses = status.waterGlasses.coerceIn(0, 20),
                creatineTaken = status.creatineTaken,
                proteinGoalMet = status.proteinGoalMet
            )
        )
    }

    fun observeWorkoutHistory(): Flow<List<WorkoutLog>> =
        dao.getAllWorkoutsWithSets().map { list -> list.map { it.toDomain() } }

    suspend fun saveWorkoutLog(log: WorkoutLog): Long {
        val (logEntity, setEntities) = log.toEntities()
        return dao.insertWorkoutWithSets(logEntity, setEntities)
    }

    suspend fun deleteWorkout(workoutId: Long) {
        dao.deleteWorkoutById(workoutId)
    }

    suspend fun getLastWeightForExercise(exerciseId: String, fallback: Float): Float {
        val recent = dao.getRecentSetsForExercise(exerciseId)
        val working = recent.firstOrNull { it.setTypeName != SetType.WARMUP.name }
        return (working ?: recent.firstOrNull())?.weightKg ?: fallback
    }

    suspend fun getLastSetForExercise(exerciseId: String): Pair<Float, Int>? {
        val recent = dao.getRecentSetsForExercise(exerciseId)
        val latest = recent.firstOrNull { it.setTypeName != SetType.WARMUP.name }
            ?: recent.firstOrNull()
            ?: return null
        return latest.weightKg to latest.reps
    }

    suspend fun exportLocalSnapshot(): LocalBackupSnapshot {
        val prefs = getPreferencesOnce()
        val workouts = dao.getAllWorkoutsWithSetsOnce().map { it.toDomain() }
        val weights = dao.getAllBodyWeightsOnce().map {
            BodyWeightEntry(
                id = it.id,
                weightKg = it.weightKg,
                recordedAtMillis = it.recordedAtMillis,
                note = it.note
            )
        }
        val measurements = dao.getAllBodyMeasurementsOnce().map {
            BodyMeasurementEntry(
                id = it.id,
                waistCm = it.waistCm,
                armCm = it.armCm,
                chestCm = it.chestCm,
                recordedAtMillis = it.recordedAtMillis
            )
        }
        val habits = dao.getAllDailyHabitsOnce().map {
            DailyHabitStatus(
                dateKey = it.dateKey,
                waterGlasses = it.waterGlasses,
                creatineTaken = it.creatineTaken,
                proteinGoalMet = it.proteinGoalMet
            )
        }
        val customPrograms = dao.getAllCustomProgramsOnce().map { it.programJson }
        return LocalBackupSnapshot(
            exportedAtMillis = System.currentTimeMillis(),
            preferences = prefs,
            workouts = workouts,
            bodyWeights = weights,
            bodyMeasurements = measurements,
            dailyHabits = habits,
            customProgramsJson = customPrograms
        )
    }

    suspend fun restoreLocalSnapshot(snapshot: LocalBackupSnapshot): BackupRestoreSummary {
        val now = System.currentTimeMillis()
        val workoutPairs = snapshot.workouts.map { it.copy(id = 0).toEntities() }
        val weightEntities = snapshot.bodyWeights.map { entry ->
            BodyWeightEntity(
                weightKg = entry.weightKg,
                recordedAtMillis = entry.recordedAtMillis,
                note = entry.note
            )
        }
        val measEntities = snapshot.bodyMeasurements.map { m ->
            BodyMeasurementEntity(
                waistCm = m.waistCm,
                armCm = m.armCm,
                chestCm = m.chestCm,
                recordedAtMillis = m.recordedAtMillis
            )
        }
        val habitEntities = snapshot.dailyHabits.map { h ->
            DailyHabitEntity(
                dateKey = h.dateKey,
                waterGlasses = h.waterGlasses.coerceIn(0, 20),
                creatineTaken = h.creatineTaken,
                proteinGoalMet = h.proteinGoalMet
            )
        }
        val customEntities = snapshot.customProgramsJson.mapNotNull { raw ->
            runCatching {
                val obj = JSONObject(raw)
                val id = obj.optString("id", "").ifBlank { return@mapNotNull null }
                val name = obj.optString("name", "Rutina personalizada")
                CustomProgramEntity(
                    id = id,
                    name = name,
                    programJson = raw,
                    updatedAtMillis = now
                )
            }.getOrNull()
        }

        dao.replaceAllLocalData(
            preferences = snapshot.preferences,
            workouts = workoutPairs,
            bodyWeights = weightEntities,
            bodyMeasurements = measEntities,
            dailyHabits = habitEntities,
            customPrograms = customEntities
        )

        return BackupRestoreSummary(
            workoutsCount = snapshot.workouts.size,
            weightsCount = snapshot.bodyWeights.size,
            measurementsCount = snapshot.bodyMeasurements.size,
            habitsCount = snapshot.dailyHabits.size,
            customProgramsCount = customEntities.size
        )
    }

    fun observeRecentSetsForExercise(exerciseId: String): Flow<List<LoggedSet>> =
        dao.observeRecentSetsForExercise(exerciseId).map { list ->
            list.map { it.toDomain() }
        }

    suspend fun logStandaloneSet(
        exercise: Exercise,
        weightKg: Float,
        reps: Int,
        setType: SetType = SetType.NORMAL
    ) {
        val set = LoggedSet(
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            primaryMuscle = exercise.primaryMuscle,
            setNumber = 1,
            weightKg = weightKg,
            reps = reps,
            setType = setType
        )
        saveWorkoutLog(
            WorkoutLog(
                programName = "Seguimiento Individual",
                dayTitle = exercise.name,
                completedAtMillis = System.currentTimeMillis(),
                durationMinutes = 1,
                totalVolumeKg = if (setType.countsAsEffective) weightKg * reps else 0f,
                totalSets = if (setType.countsAsEffective) 1 else 0,
                sets = listOf(set)
            )
        )
    }

    private fun WorkoutLog.toEntities(): Pair<WorkoutLogEntity, List<LoggedSetEntity>> {
        val logEntity = WorkoutLogEntity(
            programName = programName,
            dayTitle = dayTitle,
            completedAtMillis = completedAtMillis,
            durationMinutes = durationMinutes,
            totalVolumeKg = totalVolumeKg,
            totalSets = totalSets
        )
        val setEntities = sets.map { s ->
            LoggedSetEntity(
                workoutId = 0L,
                exerciseId = s.exerciseId,
                exerciseName = s.exerciseName,
                primaryMuscleName = s.primaryMuscle.name,
                setNumber = s.setNumber,
                weightKg = s.weightKg,
                reps = s.reps,
                setTypeName = s.setType.name
            )
        }
        return logEntity to setEntities
    }

    private fun LoggedSetEntity.toDomain(): LoggedSet {
        val muscle = runCatching { MuscleGroup.valueOf(primaryMuscleName) }
            .getOrDefault(MuscleGroup.CHEST)
        val setType = runCatching { SetType.valueOf(setTypeName) }
            .getOrDefault(SetType.NORMAL)
        return LoggedSet(
            exerciseId = exerciseId,
            exerciseName = exerciseName,
            primaryMuscle = muscle,
            setNumber = setNumber,
            weightKg = weightKg,
            reps = reps,
            setType = setType
        )
    }

    private fun WorkoutWithSets.toDomain(): WorkoutLog {
        return WorkoutLog(
            id = workout.id,
            programName = workout.programName,
            dayTitle = workout.dayTitle,
            completedAtMillis = workout.completedAtMillis,
            durationMinutes = workout.durationMinutes,
            totalVolumeKg = workout.totalVolumeKg,
            totalSets = workout.totalSets,
            sets = sets.map { it.toDomain() }
        )
    }
}
