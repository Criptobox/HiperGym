package com.example.domain.model

enum class MuscleGroup(val labelEs: String, val shortLabel: String) {
    CHEST("Pecho", "Pecho"),
    BACK("Espalda", "Espalda"),
    LEGS("Piernas", "Piernas"),
    SHOULDERS("Hombros", "Hombros"),
    ARMS("Brazos", "Brazos"),
    GLUTES("Glúteos", "Glúteos"),
    CORE("Core", "Core")
}

enum class EquipmentType(val labelEs: String) {
    BARBELL("Barra"),
    DUMBBELL("Mancuernas"),
    CABLE("Polea"),
    MACHINE("Máquina"),
    BODYWEIGHT("Peso corporal")
}

enum class DifficultyLevel(val labelEs: String) {
    BEGINNER("Principiante"),
    INTERMEDIATE("Intermedio"),
    ADVANCED("Avanzado")
}

enum class TrainingGoal(
    val shortLabel: String,
    val titleEs: String,
    val subtitleEs: String
) {
    MUSCLE_GAIN(
        shortLabel = "Masa Muscular",
        titleEs = "Ganar Masa Muscular",
        subtitleEs = "Hipertrofia progresiva y superávit ligero"
    ),
    DEFINITION(
        shortLabel = "Definir",
        titleEs = "Definición Muscular",
        subtitleEs = "Retener músculo y bajar grasa corporal"
    ),
    WEIGHT_LOSS(
        shortLabel = "Adelgazar",
        titleEs = "Adelgazar y Tonificar",
        subtitleEs = "Gasto calórico alto y fuerza base"
    )
}

enum class ExerciseAnimationType {
    BENCH_PRESS,
    INCLINE_DUMBBELL_PRESS,
    CABLE_FLY,
    DIPS,
    PULL_UP,
    BARBELL_ROW,
    LAT_PULLDOWN,
    SEATED_CABLE_ROW,
    BARBELL_SQUAT,
    ROMANIAN_DEADLIFT,
    LEG_PRESS,
    LEG_CURL,
    CALF_RAISE,
    OVERHEAD_PRESS,
    LATERAL_RAISE,
    FACE_PULL,
    BARBELL_CURL,
    HAMMER_CURL,
    TRICEPS_PUSHDOWN,
    SKULL_CRUSHER,
    HIP_THRUST,
    AB_WHEEL_CRUNCH
}

data class Exercise(
    val id: String,
    val name: String,
    val primaryMuscle: MuscleGroup,
    val secondaryMuscles: List<MuscleGroup>,
    val equipment: EquipmentType,
    val animationType: ExerciseAnimationType,
    val hypertrophyTip: String,
    val executionSteps: List<String>,
    val commonMistakes: List<String>,
    val defaultWeightKg: Float,
    val eccentricNote: String = "Baja en 2-3 s controlado",
    val concentricNote: String = "Sube explosivo con control"
)

data class RoutineExercise(
    val exerciseId: String,
    val targetSets: Int,
    val targetReps: String,
    val restSeconds: Int,
    val rirTarget: String,
    val coachCue: String
)

data class WorkoutDay(
    val id: String,
    val title: String,
    val focusSummary: String,
    val estimatedMinutes: Int,
    val exercises: List<RoutineExercise>
)

enum class WeightUnit(val symbol: String, val labelEs: String) {
    KG("kg", "Kilogramos (kg)"),
    LB("lb", "Libras (lb)")
}

enum class SetType(
    val shortCode: String,
    val labelEs: String,
    val countsAsEffective: Boolean
) {
    NORMAL("N", "Normal", true),
    WARMUP("C", "Calentamiento", false),
    DROP_SET("D", "Drop-set", true),
    FAILURE("F", "Al fallo", true);

    fun next(): SetType {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }
}

data class CalculatorProfile(
    val weightKg: Float = 70f,
    val heightCm: Float = 172f,
    val ageYears: Int = 26,
    val sexName: String = "MALE",
    val activityName: String = "MODERATE"
)

data class HypertrophyProgram(
    val id: String,
    val name: String,
    val subtitle: String,
    val daysPerWeek: Int,
    val level: DifficultyLevel,
    val goal: TrainingGoal = TrainingGoal.MUSCLE_GAIN,
    val goalBadge: String,
    val scientificRationale: String,
    val weeklyMuscleSets: Map<MuscleGroup, Int>,
    val days: List<WorkoutDay>,
    val isCustom: Boolean = false
)

data class ActiveSetEntry(
    val setNumber: Int,
    val weightKg: String,
    val reps: String,
    val isCompleted: Boolean = false,
    val setType: SetType = SetType.NORMAL
)

data class OverloadSuggestion(
    val previousWeightKg: Float,
    val previousReps: Int,
    val suggestedWeightKg: Float,
    val suggestedReps: Int,
    val reasonEs: String
)

data class ActiveExerciseEntry(
    val exercise: Exercise,
    val targetReps: String,
    val restSeconds: Int,
    val rirTarget: String,
    val sets: List<ActiveSetEntry>,
    val overloadSuggestion: OverloadSuggestion? = null,
    val notes: String = ""
)

data class ActiveWorkoutState(
    val programId: String,
    val programName: String,
    val dayId: String,
    val dayTitle: String,
    val startedAtMillis: Long,
    val exercises: List<ActiveExerciseEntry>,
    val expandedExerciseId: String? = null
)

data class LoggedSet(
    val exerciseId: String,
    val exerciseName: String,
    val primaryMuscle: MuscleGroup,
    val setNumber: Int,
    val weightKg: Float,
    val reps: Int,
    val setType: SetType = SetType.NORMAL
)

data class WorkoutLog(
    val id: Long = 0,
    val programName: String,
    val dayTitle: String,
    val completedAtMillis: Long,
    val durationMinutes: Int,
    val totalVolumeKg: Float,
    val totalSets: Int,
    val sets: List<LoggedSet>
)

data class BodyWeightEntry(
    val id: Long = 0,
    val weightKg: Float,
    val recordedAtMillis: Long,
    val note: String = ""
)

data class BodyMeasurementEntry(
    val id: Long = 0,
    val waistCm: Float?,
    val armCm: Float?,
    val chestCm: Float?,
    val recordedAtMillis: Long
)

data class DailyHabitStatus(
    val dateKey: String,
    val waterGlasses: Int = 0,
    val creatineTaken: Boolean = false,
    val proteinGoalMet: Boolean = false
)
