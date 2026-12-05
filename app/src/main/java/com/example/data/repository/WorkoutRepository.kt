package com.example.data.repository

import com.example.data.catalog.HypertrophyCatalog
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.BodyWeightEntity
import com.example.data.local.DailyHabitEntity
import com.example.data.local.LoggedSetEntity
import com.example.data.local.UserPreferenceEntity
import com.example.data.local.WorkoutDao
import com.example.data.local.WorkoutLogEntity
import com.example.data.local.WorkoutWithSets
import com.example.domain.model.BodyMeasurementEntry
import com.example.domain.model.BodyWeightEntry
import com.example.domain.model.DailyHabitStatus
import com.example.domain.model.Exercise
import com.example.domain.model.HypertrophyProgram
import com.example.domain.model.LoggedSet
import com.example.domain.model.MuscleGroup
import com.example.domain.model.WorkoutLog
import com.example.domain.util.BackupRestoreSummary
import com.example.domain.util.LocalBackupSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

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
        val logEntity = WorkoutLogEntity(
            programName = log.programName,
            dayTitle = log.dayTitle,
            completedAtMillis = log.completedAtMillis,
            durationMinutes = log.durationMinutes,
            totalVolumeKg = log.totalVolumeKg,
            totalSets = log.totalSets
        )
        val setEntities = log.sets.map { s ->
            LoggedSetEntity(
                workoutId = 0L,
                exerciseId = s.exerciseId,
                exerciseName = s.exerciseName,
                primaryMuscleName = s.primaryMuscle.name,
                setNumber = s.setNumber,
                weightKg = s.weightKg,
                reps = s.reps
            )
        }
        return dao.insertWorkoutWithSets(logEntity, setEntities)
    }

    suspend fun deleteWorkout(workoutId: Long) {
        dao.deleteWorkoutById(workoutId)
    }

    suspend fun getLastWeightForExercise(exerciseId: String, fallback: Float): Float {
        val recent = dao.getRecentSetsForExercise(exerciseId)
        return recent.firstOrNull()?.weightKg ?: fallback
    }

    suspend fun getLastSetForExercise(exerciseId: String): Pair<Float, Int>? {
        val recent = dao.getRecentSetsForExercise(exerciseId)
        val latest = recent.firstOrNull() ?: return null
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
        return LocalBackupSnapshot(
            exportedAtMillis = System.currentTimeMillis(),
            preferences = prefs,
            workouts = workouts,
            bodyWeights = weights,
            bodyMeasurements = measurements,
            dailyHabits = habits
        )
    }

    suspend fun restoreLocalSnapshot(snapshot: LocalBackupSnapshot): BackupRestoreSummary {
        dao.clearAllWorkouts()
        dao.clearAllBodyWeights()
        dao.clearAllBodyMeasurements()
        dao.clearAllDailyHabits()

        dao.savePreferences(snapshot.preferences)

        snapshot.workouts.forEach { log ->
            saveWorkoutLog(log.copy(id = 0))
        }
        snapshot.bodyWeights.forEach { entry ->
            dao.insertBodyWeight(
                BodyWeightEntity(
                    weightKg = entry.weightKg,
                    recordedAtMillis = entry.recordedAtMillis,
                    note = entry.note
                )
            )
        }
        snapshot.bodyMeasurements.forEach { m ->
            dao.insertBodyMeasurement(
                BodyMeasurementEntity(
                    waistCm = m.waistCm,
                    armCm = m.armCm,
                    chestCm = m.chestCm,
                    recordedAtMillis = m.recordedAtMillis
                )
            )
        }
        snapshot.dailyHabits.forEach { h ->
            dao.saveDailyHabit(
                DailyHabitEntity(
                    dateKey = h.dateKey,
                    waterGlasses = h.waterGlasses,
                    creatineTaken = h.creatineTaken,
                    proteinGoalMet = h.proteinGoalMet
                )
            )
        }

        return BackupRestoreSummary(
            workoutsCount = snapshot.workouts.size,
            weightsCount = snapshot.bodyWeights.size,
            measurementsCount = snapshot.bodyMeasurements.size,
            habitsCount = snapshot.dailyHabits.size
        )
    }

    fun observeRecentSetsForExercise(exerciseId: String): Flow<List<LoggedSet>> =
        dao.observeRecentSetsForExercise(exerciseId).map { list ->
            list.map { entity ->
                val muscle = runCatching { MuscleGroup.valueOf(entity.primaryMuscleName) }
                    .getOrDefault(MuscleGroup.CHEST)
                LoggedSet(
                    exerciseId = entity.exerciseId,
                    exerciseName = entity.exerciseName,
                    primaryMuscle = muscle,
                    setNumber = entity.setNumber,
                    weightKg = entity.weightKg,
                    reps = entity.reps
                )
            }
        }

    suspend fun logStandaloneSet(exercise: Exercise, weightKg: Float, reps: Int) {
        val set = LoggedSet(
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            primaryMuscle = exercise.primaryMuscle,
            setNumber = 1,
            weightKg = weightKg,
            reps = reps
        )
        saveWorkoutLog(
            WorkoutLog(
                programName = "Seguimiento Individual",
                dayTitle = exercise.name,
                completedAtMillis = System.currentTimeMillis(),
                durationMinutes = 1,
                totalVolumeKg = weightKg * reps,
                totalSets = 1,
                sets = listOf(set)
            )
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
            sets = sets.map { entity ->
                val muscle = runCatching { MuscleGroup.valueOf(entity.primaryMuscleName) }
                    .getOrDefault(MuscleGroup.CHEST)
                LoggedSet(
                    exerciseId = entity.exerciseId,
                    exerciseName = entity.exerciseName,
                    primaryMuscle = muscle,
                    setNumber = entity.setNumber,
                    weightKg = entity.weightKg,
                    reps = entity.reps
                )
            }
        )
    }
}
