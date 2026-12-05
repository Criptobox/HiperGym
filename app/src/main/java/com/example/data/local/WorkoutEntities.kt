package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val programName: String,
    val dayTitle: String,
    val completedAtMillis: Long,
    val durationMinutes: Int,
    val totalVolumeKg: Float,
    val totalSets: Int
)

@Entity(
    tableName = "logged_sets",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutLogEntity::class,
            parentColumns = ["id"],
            childColumns = ["workoutId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("workoutId"), Index("exerciseId")]
)
data class LoggedSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutId: Long,
    val exerciseId: String,
    val exerciseName: String,
    val primaryMuscleName: String,
    val setNumber: Int,
    val weightKg: Float,
    val reps: Int,
    val setTypeName: String = "NORMAL"
)

data class WorkoutWithSets(
    @Embedded val workout: WorkoutLogEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "workoutId"
    )
    val sets: List<LoggedSetEntity>
)

@Entity(tableName = "user_preferences")
data class UserPreferenceEntity(
    @PrimaryKey val id: Int = 1,
    val selectedProgramId: String = "ppl_6",
    val selectedGoalName: String = "MUSCLE_GAIN",
    val darkTheme: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val weeklyWeightReminderEnabled: Boolean = false,
    val mealNotificationsEnabled: Boolean = false,
    val weightReminderDayOfWeek: Int = 2, // Calendar.MONDAY
    val weightReminderHour: Int = 8,
    val githubRepoSlug: String = DEFAULT_GITHUB_REPO,
    val weightUnitName: String = "KG",
    val keepScreenOn: Boolean = false,
    val calcWeightKg: Float = 70f,
    val calcHeightCm: Float = 172f,
    val calcAgeYears: Int = 26,
    val calcSexName: String = "MALE",
    val calcActivityName: String = "MODERATE",
    val mealTimeOverridesJson: String = ""
) {
    companion object {
        const val DEFAULT_GITHUB_REPO = "Criptobox/HiperGym"
    }
}

@Entity(tableName = "body_weights")
data class BodyWeightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weightKg: Float,
    val recordedAtMillis: Long,
    val note: String = ""
)

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val waistCm: Float? = null,
    val armCm: Float? = null,
    val chestCm: Float? = null,
    val recordedAtMillis: Long
)

@Entity(tableName = "daily_habits")
data class DailyHabitEntity(
    @PrimaryKey val dateKey: String,
    val waterGlasses: Int = 0,
    val creatineTaken: Boolean = false,
    val proteinGoalMet: Boolean = false
)

@Entity(tableName = "active_workout_draft")
data class ActiveWorkoutDraftEntity(
    @PrimaryKey val id: Int = 1,
    val draftJson: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "custom_programs")
data class CustomProgramEntity(
    @PrimaryKey val id: String,
    val name: String,
    val programJson: String,
    val updatedAtMillis: Long
)
