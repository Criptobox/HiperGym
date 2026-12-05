package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        WorkoutLogEntity::class,
        LoggedSetEntity::class,
        UserPreferenceEntity::class,
        BodyWeightEntity::class,
        BodyMeasurementEntity::class,
        DailyHabitEntity::class,
        ActiveWorkoutDraftEntity::class,
        CustomProgramEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN selectedGoalName TEXT NOT NULL DEFAULT 'MUSCLE_GAIN'"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `body_weights` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `weightKg` REAL NOT NULL,
                        `recordedAtMillis` INTEGER NOT NULL,
                        `note` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN weeklyWeightReminderEnabled INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN mealNotificationsEnabled INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN weightReminderDayOfWeek INTEGER NOT NULL DEFAULT 2"
                )
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN weightReminderHour INTEGER NOT NULL DEFAULT 8"
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `body_measurements` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `waistCm` REAL,
                        `armCm` REAL,
                        `chestCm` REAL,
                        `recordedAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `daily_habits` (
                        `dateKey` TEXT NOT NULL PRIMARY KEY,
                        `waterGlasses` INTEGER NOT NULL DEFAULT 0,
                        `creatineTaken` INTEGER NOT NULL DEFAULT 0,
                        `proteinGoalMet` INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN githubRepoSlug TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE logged_sets ADD COLUMN setTypeName TEXT NOT NULL DEFAULT 'NORMAL'"
                )
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN weightUnitName TEXT NOT NULL DEFAULT 'KG'"
                )
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN keepScreenOn INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN calcWeightKg REAL NOT NULL DEFAULT 70.0"
                )
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN calcHeightCm REAL NOT NULL DEFAULT 172.0"
                )
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN calcAgeYears INTEGER NOT NULL DEFAULT 26"
                )
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN calcSexName TEXT NOT NULL DEFAULT 'MALE'"
                )
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN calcActivityName TEXT NOT NULL DEFAULT 'MODERATE'"
                )
                db.execSQL(
                    "ALTER TABLE user_preferences ADD COLUMN mealTimeOverridesJson TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "UPDATE user_preferences SET githubRepoSlug = '${UserPreferenceEntity.DEFAULT_GITHUB_REPO}' WHERE githubRepoSlug = ''"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `active_workout_draft` (
                        `id` INTEGER NOT NULL PRIMARY KEY,
                        `draftJson` TEXT NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_programs` (
                        `id` TEXT NOT NULL PRIMARY KEY,
                        `name` TEXT NOT NULL,
                        `programJson` TEXT NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hipergym_local.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6
                    )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
