package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    @Transaction
    @Query("SELECT * FROM workout_logs ORDER BY completedAtMillis DESC")
    fun getAllWorkoutsWithSets(): Flow<List<WorkoutWithSets>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: WorkoutLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoggedSets(sets: List<LoggedSetEntity>)

    @Transaction
    suspend fun insertWorkoutWithSets(log: WorkoutLogEntity, sets: List<LoggedSetEntity>): Long {
        val workoutId = insertWorkoutLog(log)
        if (sets.isNotEmpty()) {
            insertLoggedSets(sets.map { it.copy(workoutId = workoutId) })
        }
        return workoutId
    }

    @Query("DELETE FROM workout_logs WHERE id = :workoutId")
    suspend fun deleteWorkoutById(workoutId: Long)

    @Query("SELECT * FROM logged_sets WHERE exerciseId = :exerciseId ORDER BY id DESC LIMIT 20")
    suspend fun getRecentSetsForExercise(exerciseId: String): List<LoggedSetEntity>

    @Query("SELECT * FROM logged_sets WHERE exerciseId = :exerciseId ORDER BY id DESC LIMIT 20")
    fun observeRecentSetsForExercise(exerciseId: String): Flow<List<LoggedSetEntity>>

    @Query("SELECT * FROM user_preferences WHERE id = 1")
    fun observePreferences(): Flow<UserPreferenceEntity?>

    @Query("SELECT * FROM user_preferences WHERE id = 1")
    suspend fun getPreferencesOnce(): UserPreferenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePreferences(prefs: UserPreferenceEntity)

    @Query("SELECT * FROM body_weights ORDER BY recordedAtMillis DESC")
    fun observeBodyWeights(): Flow<List<BodyWeightEntity>>

    @Query("SELECT * FROM body_weights ORDER BY recordedAtMillis DESC")
    suspend fun getAllBodyWeightsOnce(): List<BodyWeightEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBodyWeight(entry: BodyWeightEntity): Long

    @Query("DELETE FROM body_weights WHERE id = :id")
    suspend fun deleteBodyWeightById(id: Long)

    @Query("SELECT * FROM body_measurements ORDER BY recordedAtMillis DESC")
    fun observeBodyMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Query("SELECT * FROM body_measurements ORDER BY recordedAtMillis DESC")
    suspend fun getAllBodyMeasurementsOnce(): List<BodyMeasurementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBodyMeasurement(entry: BodyMeasurementEntity): Long

    @Query("DELETE FROM body_measurements WHERE id = :id")
    suspend fun deleteBodyMeasurementById(id: Long)

    @Query("SELECT * FROM daily_habits WHERE dateKey = :dateKey")
    fun observeDailyHabit(dateKey: String): Flow<DailyHabitEntity?>

    @Query("SELECT * FROM daily_habits ORDER BY dateKey DESC")
    suspend fun getAllDailyHabitsOnce(): List<DailyHabitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDailyHabit(habit: DailyHabitEntity)

    @Query("SELECT * FROM active_workout_draft WHERE id = 1")
    suspend fun getActiveWorkoutDraft(): ActiveWorkoutDraftEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveActiveWorkoutDraft(draft: ActiveWorkoutDraftEntity)

    @Query("DELETE FROM active_workout_draft")
    suspend fun clearActiveWorkoutDraft()

    @Query("SELECT * FROM custom_programs ORDER BY updatedAtMillis DESC")
    fun observeCustomPrograms(): Flow<List<CustomProgramEntity>>

    @Query("SELECT * FROM custom_programs ORDER BY updatedAtMillis DESC")
    suspend fun getAllCustomProgramsOnce(): List<CustomProgramEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomProgram(entity: CustomProgramEntity)

    @Query("DELETE FROM custom_programs WHERE id = :programId")
    suspend fun deleteCustomProgramById(programId: String)

    @Query("DELETE FROM custom_programs")
    suspend fun clearAllCustomPrograms()

    @Transaction
    @Query("SELECT * FROM workout_logs ORDER BY completedAtMillis DESC")
    suspend fun getAllWorkoutsWithSetsOnce(): List<WorkoutWithSets>

    @Query("DELETE FROM workout_logs")
    suspend fun clearAllWorkouts()

    @Query("DELETE FROM body_weights")
    suspend fun clearAllBodyWeights()

    @Query("DELETE FROM body_measurements")
    suspend fun clearAllBodyMeasurements()

    @Query("DELETE FROM daily_habits")
    suspend fun clearAllDailyHabits()

    /**
     * Atomically replaces all local data inside a single SQLite transaction so a partial failure
     * during backup restore rolls back cleanly and never leaves the database empty.
     */
    @Transaction
    suspend fun replaceAllLocalData(
        preferences: UserPreferenceEntity,
        workouts: List<Pair<WorkoutLogEntity, List<LoggedSetEntity>>>,
        bodyWeights: List<BodyWeightEntity>,
        bodyMeasurements: List<BodyMeasurementEntity>,
        dailyHabits: List<DailyHabitEntity>,
        customPrograms: List<CustomProgramEntity>
    ) {
        clearAllWorkouts()
        clearAllBodyWeights()
        clearAllBodyMeasurements()
        clearAllDailyHabits()
        clearAllCustomPrograms()

        savePreferences(preferences)

        workouts.forEach { (logEntity, setEntities) ->
            insertWorkoutWithSets(logEntity, setEntities)
        }
        bodyWeights.forEach { insertBodyWeight(it) }
        bodyMeasurements.forEach { insertBodyMeasurement(it) }
        dailyHabits.forEach { saveDailyHabit(it) }
        customPrograms.forEach { upsertCustomProgram(it) }
    }
}
