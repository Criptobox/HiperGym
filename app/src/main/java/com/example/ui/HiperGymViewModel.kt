package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.local.UserPreferenceEntity
import com.example.data.repository.WorkoutRepository
import com.example.domain.model.ActiveExerciseEntry
import com.example.domain.model.ActiveSetEntry
import com.example.domain.model.ActiveWorkoutState
import com.example.domain.model.BodyMeasurementEntry
import com.example.domain.model.BodyWeightEntry
import com.example.domain.model.CalculatorProfile
import com.example.domain.model.DailyHabitStatus
import com.example.domain.model.Exercise
import com.example.domain.model.HypertrophyProgram
import com.example.domain.model.LoggedSet
import com.example.domain.model.MuscleGroup
import com.example.domain.model.SetType
import com.example.domain.model.TrainingGoal
import com.example.domain.model.WeightUnit
import com.example.domain.model.WorkoutDay
import com.example.domain.model.WorkoutLog
import com.example.domain.util.CsvExporter
import com.example.domain.util.DecimalInputUtils
import com.example.domain.util.DetailedSessionHistoryItem
import com.example.domain.util.ExerciseOverloadSummary
import com.example.domain.util.ExerciseWeeklyStats
import com.example.domain.util.LocalBackupManager
import com.example.domain.util.MealTimeOverridesCodec
import com.example.domain.util.PlateauAlert
import com.example.domain.util.ProgressiveOverloadAnalyzer
import com.example.domain.util.WeeklyWeightStatsAnalyzer
import com.example.domain.util.WeightUnitConverter
import com.example.domain.util.WorkoutConsistencyAnalyzer
import com.example.domain.util.WorkoutConsistencySummary
import com.example.update.AppUpdateUiState
import com.example.update.GitHubUpdateChecker
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.max

data class PersonalRecord(
    val exerciseName: String,
    val maxWeightKg: Float,
    val bestVolumeSetKg: Float,
    val muscle: MuscleGroup
)

fun computeWeeklyGoalPercent(completedSets: Int, targetSets: Int): Float {
    if (targetSets <= 0) return 0f
    return ((completedSets.toFloat() / targetSets.toFloat()) * 100f).coerceIn(0f, 100f)
}

data class ProgressStats(
    val totalWorkouts: Int = 0,
    val totalVolumeKg: Float = 0f,
    val totalSets: Int = 0,
    val muscleSetCounts: Map<MuscleGroup, Int> = emptyMap(),
    val personalRecords: List<PersonalRecord> = emptyList(),
    val weeklyCompletedSets: Int = 0,
    val weeklyTargetSets: Int = 80,
    val weeklyCompletedSessions: Int = 0,
    val weeklyTargetSessions: Int = 6,
    val weeklyGoalCompletionPercent: Float = 0f
)

data class MainUiState(
    val programs: List<HypertrophyProgram> = emptyList(),
    val allPrograms: List<HypertrophyProgram> = emptyList(),
    val selectedProgram: HypertrophyProgram? = null,
    val selectedGoal: TrainingGoal = TrainingGoal.MUSCLE_GAIN,
    val showAllGoalPrograms: Boolean = false,
    val exercises: List<Exercise> = emptyList(),
    val routineSearchQuery: String = "",
    val searchQuery: String = "",
    val selectedMuscleFilter: MuscleGroup? = null,
    val darkTheme: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val keepScreenOn: Boolean = false,
    val calculatorProfile: CalculatorProfile = CalculatorProfile(),
    val mealTimeOverrides: Map<String, Pair<Int, Int>> = emptyMap(),
    val activeWorkout: ActiveWorkoutState? = null,
    val elapsedWorkoutSeconds: Long = 0L,
    val restSecondsRemaining: Int = 0,
    val restTotalSeconds: Int = 90,
    val isRestRunning: Boolean = false,
    val restEndTimeMillis: Long? = null,
    val stopwatchSeconds: Long = 0L,
    val isStopwatchRunning: Boolean = false,
    val workoutHistory: List<WorkoutLog> = emptyList(),
    val historySearchQuery: String = "",
    val exerciseOverloadSummaries: List<ExerciseOverloadSummary> = emptyList(),
    val plateauAlerts: List<PlateauAlert> = emptyList(),
    val detailedSessionHistory: List<DetailedSessionHistoryItem> = emptyList(),
    val weeklyExerciseStats: List<ExerciseWeeklyStats> = emptyList(),
    val consistencySummary: WorkoutConsistencySummary = WorkoutConsistencyAnalyzer.buildSummary(emptyList()),
    val bodyWeights: List<BodyWeightEntry> = emptyList(),
    val bodyMeasurements: List<BodyMeasurementEntry> = emptyList(),
    val todayHabit: DailyHabitStatus = DailyHabitStatus(dateKey = ""),
    val backupStatusMessage: String? = null,
    val weeklyWeightReminderEnabled: Boolean = false,
    val mealNotificationsEnabled: Boolean = false,
    val weightReminderDayOfWeek: Int = java.util.Calendar.MONDAY,
    val weightReminderHour: Int = 8,
    val githubRepoSlug: String = UserPreferenceEntity.DEFAULT_GITHUB_REPO,
    val updateCheckState: AppUpdateUiState = AppUpdateUiState.Idle,
    val prefsLoaded: Boolean = false,
    val progressStats: ProgressStats = ProgressStats(),
    val lastCompletedSummary: WorkoutLog? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class HiperGymViewModel(
    private val repository: WorkoutRepository
) : ViewModel() {

    private val _routineSearchQuery = MutableStateFlow("")
    private val _searchQuery = MutableStateFlow("")
    private val _historySearchQuery = MutableStateFlow("")
    private val _selectedMuscleFilter = MutableStateFlow<MuscleGroup?>(null)
    private val _showAllGoalPrograms = MutableStateFlow(false)
    private val _activeWorkout = MutableStateFlow<ActiveWorkoutState?>(null)
    private val _elapsedSeconds = MutableStateFlow(0L)
    private val _restRemaining = MutableStateFlow(0)
    private val _restTotal = MutableStateFlow(90)
    private val _isRestRunning = MutableStateFlow(false)
    private val _restEndTimeMillis = MutableStateFlow<Long?>(null)
    private val _stopwatchSeconds = MutableStateFlow(0L)
    private val _isStopwatchRunning = MutableStateFlow(false)
    private val _lastCompletedSummary = MutableStateFlow<WorkoutLog?>(null)
    private val _backupStatusMessage = MutableStateFlow<String?>(null)
    private val _updateCheckState = MutableStateFlow<AppUpdateUiState>(AppUpdateUiState.Idle)
    private val _currentDateKey = MutableStateFlow(todayDateKey())

    private var stopwatchAccumulatedSeconds: Long = 0L
    private var stopwatchStartedAtMillis: Long? = null

    private val _restFinishedEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val restFinishedEvent: SharedFlow<Unit> = _restFinishedEvent.asSharedFlow()

    private var elapsedTimerJob: Job? = null
    private var restTimerJob: Job? = null
    private var stopwatchJob: Job? = null
    private var draftSaveJob: Job? = null

    private val preferencesFlow = repository.observePreferences()
    private val historyFlow = repository.observeWorkoutHistory()
    private val customProgramsFlow = repository.observeCustomPrograms()
    private val bodyWeightsFlow = repository.observeBodyWeights()
    private val bodyMeasurementsFlow = repository.observeBodyMeasurements()
    private val todayHabitFlow = _currentDateKey.flatMapLatest { dateKey ->
        repository.observeDailyHabit(dateKey)
    }

    init {
        viewModelScope.launch {
            val savedDraft = runCatching { repository.loadActiveWorkoutDraft() }.getOrNull()
            if (savedDraft != null && _activeWorkout.value == null) {
                _activeWorkout.value = savedDraft
                startElapsedTicker(savedDraft.startedAtMillis)
            }
        }
    }

    private val trackingDataFlow = combine(
        bodyWeightsFlow,
        bodyMeasurementsFlow,
        todayHabitFlow,
        _backupStatusMessage,
        _updateCheckState
    ) { weights, measurements, habit, backupMsg, updateState ->
        TrackingSnapshot(weights, measurements, habit, backupMsg, updateState)
    }

    private val dataFlow = combine(
        preferencesFlow,
        historyFlow,
        customProgramsFlow,
        trackingDataFlow
    ) { prefs, history, customPrograms, tracking ->
        DataSnapshot(prefs, history, customPrograms, tracking)
    }

    private val filtersFlow = combine(
        _routineSearchQuery,
        _searchQuery,
        _historySearchQuery,
        _selectedMuscleFilter,
        _showAllGoalPrograms
    ) { routineQuery, exerciseQuery, historyQuery, muscle, showAllGoals ->
        FilterSnapshot(routineQuery, exerciseQuery, historyQuery, muscle, showAllGoals)
    }

    private val restFlow = combine(
        _restRemaining,
        _restTotal,
        _isRestRunning,
        _restEndTimeMillis
    ) { restRem, restTot, restRun, endMillis ->
        RestSnapshot(restRem, restTot, restRun, endMillis)
    }

    private val stopwatchFlow = combine(
        _stopwatchSeconds,
        _isStopwatchRunning
    ) { swSecs, swRun ->
        swSecs to swRun
    }

    private val timerFlow = combine(
        _elapsedSeconds,
        restFlow,
        stopwatchFlow
    ) { elapsed, rest, sw ->
        TimerSnapshot(
            elapsed = elapsed,
            restRemaining = rest.remaining,
            restTotal = rest.total,
            isRestRunning = rest.isRunning,
            restEndTimeMillis = rest.endTimeMillis,
            stopwatchSeconds = sw.first,
            isStopwatchRunning = sw.second
        )
    }

    val uiState: StateFlow<MainUiState> = combine(
        dataFlow,
        filtersFlow,
        _activeWorkout,
        timerFlow,
        _lastCompletedSummary
    ) { data, filters, activeWorkout, timer, summary ->
        val prefs = data.prefs
        val history = data.history
        val tracking = data.tracking
        val bodyWeights = tracking.bodyWeights
        val combinedPrograms = data.customPrograms + repository.programs

        val selectedGoal = runCatching { TrainingGoal.valueOf(prefs.selectedGoalName) }
            .getOrDefault(TrainingGoal.MUSCLE_GAIN)
        val weightUnit = runCatching { WeightUnit.valueOf(prefs.weightUnitName) }
            .getOrDefault(WeightUnit.KG)
        val mealOverrides = MealTimeOverridesCodec.decode(prefs.mealTimeOverridesJson)
        val calcProfile = CalculatorProfile(
            weightKg = prefs.calcWeightKg,
            heightCm = prefs.calcHeightCm,
            ageYears = prefs.calcAgeYears,
            sexName = prefs.calcSexName,
            activityName = prefs.calcActivityName
        )

        val basePrograms = if (filters.showAllGoals) {
            combinedPrograms
        } else {
            combinedPrograms.filter { it.goal == selectedGoal }
        }

        val selectedProgram = basePrograms.find { it.id == prefs.selectedProgramId }
            ?: basePrograms.firstOrNull()
            ?: combinedPrograms.firstOrNull()

        val routineQuery = filters.routineQuery.trim()
        val filteredPrograms = filterProgramsByQuery(basePrograms, routineQuery)

        val query = filters.exerciseQuery.trim()
        val muscleFilter = filters.muscleFilter
        val filteredExercises = repository.exercises.filter { ex ->
            val matchesMuscle = muscleFilter == null ||
                ex.primaryMuscle == muscleFilter ||
                ex.secondaryMuscles.contains(muscleFilter)
            val matchesQuery = query.isEmpty() ||
                ex.name.contains(query, ignoreCase = true) ||
                ex.primaryMuscle.labelEs.contains(query, ignoreCase = true) ||
                ex.equipment.labelEs.contains(query, ignoreCase = true)
            matchesMuscle && matchesQuery
        }

        val historyQuery = filters.historyQuery.trim()
        val allOverloadSummaries = ProgressiveOverloadAnalyzer.buildExerciseOverloadSummaries(history)
        val plateauAlerts = ProgressiveOverloadAnalyzer.detectPlateauExercises(allOverloadSummaries)
        val filteredOverloadSummaries = if (historyQuery.isEmpty()) {
            allOverloadSummaries
        } else {
            allOverloadSummaries.filter { s ->
                s.exerciseName.contains(historyQuery, ignoreCase = true) ||
                    s.primaryMuscle.labelEs.contains(historyQuery, ignoreCase = true)
            }
        }
        val allDetailedSessions = ProgressiveOverloadAnalyzer.buildDetailedSessionHistory(history)
        val filteredDetailedSessions = if (historyQuery.isEmpty()) {
            allDetailedSessions
        } else {
            allDetailedSessions.filter { item ->
                item.log.dayTitle.contains(historyQuery, ignoreCase = true) ||
                    item.log.programName.contains(historyQuery, ignoreCase = true) ||
                    item.exerciseGroups.any { group ->
                        group.exerciseName.contains(historyQuery, ignoreCase = true) ||
                            group.primaryMuscle.labelEs.contains(historyQuery, ignoreCase = true)
                    }
            }
        }

        val weeklyExerciseStats = WeeklyWeightStatsAnalyzer.buildWeeklyExerciseStats(history)
        val consistencySummary = WorkoutConsistencyAnalyzer.buildSummary(history)

        MainUiState(
            programs = filteredPrograms,
            allPrograms = combinedPrograms,
            selectedProgram = selectedProgram,
            selectedGoal = selectedGoal,
            showAllGoalPrograms = filters.showAllGoals,
            exercises = filteredExercises,
            routineSearchQuery = filters.routineQuery,
            searchQuery = filters.exerciseQuery,
            selectedMuscleFilter = muscleFilter,
            darkTheme = prefs.darkTheme,
            vibrationEnabled = prefs.vibrationEnabled,
            weightUnit = weightUnit,
            keepScreenOn = prefs.keepScreenOn,
            calculatorProfile = calcProfile,
            mealTimeOverrides = mealOverrides,
            activeWorkout = activeWorkout,
            elapsedWorkoutSeconds = timer.elapsed,
            restSecondsRemaining = timer.restRemaining,
            restTotalSeconds = timer.restTotal,
            isRestRunning = timer.isRestRunning,
            restEndTimeMillis = timer.restEndTimeMillis,
            stopwatchSeconds = timer.stopwatchSeconds,
            isStopwatchRunning = timer.isStopwatchRunning,
            workoutHistory = history,
            historySearchQuery = filters.historyQuery,
            exerciseOverloadSummaries = filteredOverloadSummaries,
            plateauAlerts = plateauAlerts,
            detailedSessionHistory = filteredDetailedSessions,
            weeklyExerciseStats = weeklyExerciseStats,
            consistencySummary = consistencySummary,
            bodyWeights = bodyWeights,
            bodyMeasurements = tracking.bodyMeasurements,
            todayHabit = tracking.todayHabit,
            backupStatusMessage = tracking.backupStatusMessage,
            weeklyWeightReminderEnabled = prefs.weeklyWeightReminderEnabled,
            mealNotificationsEnabled = prefs.mealNotificationsEnabled,
            weightReminderDayOfWeek = prefs.weightReminderDayOfWeek,
            weightReminderHour = prefs.weightReminderHour,
            githubRepoSlug = prefs.githubRepoSlug.ifBlank { UserPreferenceEntity.DEFAULT_GITHUB_REPO },
            updateCheckState = tracking.updateCheckState,
            prefsLoaded = true,
            progressStats = computeStats(history, selectedProgram),
            lastCompletedSummary = summary
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(
            programs = repository.programs.filter { it.goal == TrainingGoal.MUSCLE_GAIN },
            allPrograms = repository.programs,
            selectedProgram = repository.programs.firstOrNull(),
            selectedGoal = TrainingGoal.MUSCLE_GAIN,
            exercises = repository.exercises
        )
    )

    fun onAppResumed() {
        refreshTodayDate()
        syncTimersFromWallClock()
    }

    fun refreshTodayDate() {
        val latest = todayDateKey()
        if (_currentDateKey.value != latest) {
            _currentDateKey.value = latest
        }
    }

    private fun syncTimersFromWallClock() {
        val now = System.currentTimeMillis()
        _activeWorkout.value?.let { active ->
            _elapsedSeconds.value = ((now - active.startedAtMillis) / 1000L).coerceAtLeast(0L)
        }
        val endMs = _restEndTimeMillis.value
        if (_isRestRunning.value && endMs != null) {
            val remaining = ceil((endMs - now) / 1000.0).toInt().coerceAtLeast(0)
            _restRemaining.value = remaining
            if (remaining == 0) {
                restTimerJob?.cancel()
                _isRestRunning.value = false
                _restEndTimeMillis.value = null
            }
        }
        val swStart = stopwatchStartedAtMillis
        if (_isStopwatchRunning.value && swStart != null) {
            _stopwatchSeconds.value = stopwatchAccumulatedSeconds + ((now - swStart) / 1000L).coerceAtLeast(0L)
        }
    }

    private fun currentPrefsSnapshot(current: MainUiState): UserPreferenceEntity {
        return UserPreferenceEntity(
            selectedProgramId = current.selectedProgram?.id ?: "ppl_6",
            selectedGoalName = current.selectedGoal.name,
            darkTheme = current.darkTheme,
            vibrationEnabled = current.vibrationEnabled,
            weeklyWeightReminderEnabled = current.weeklyWeightReminderEnabled,
            mealNotificationsEnabled = current.mealNotificationsEnabled,
            weightReminderDayOfWeek = current.weightReminderDayOfWeek,
            weightReminderHour = current.weightReminderHour,
            githubRepoSlug = current.githubRepoSlug.ifBlank { UserPreferenceEntity.DEFAULT_GITHUB_REPO },
            weightUnitName = current.weightUnit.name,
            keepScreenOn = current.keepScreenOn,
            calcWeightKg = current.calculatorProfile.weightKg,
            calcHeightCm = current.calculatorProfile.heightCm,
            calcAgeYears = current.calculatorProfile.ageYears,
            calcSexName = current.calculatorProfile.sexName,
            calcActivityName = current.calculatorProfile.activityName,
            mealTimeOverridesJson = MealTimeOverridesCodec.encode(current.mealTimeOverrides)
        )
    }

    fun selectGoal(goal: TrainingGoal) {
        _showAllGoalPrograms.value = false
        viewModelScope.launch {
            val current = uiState.value
            val matchingProgramId = current.allPrograms.firstOrNull { it.goal == goal }?.id
                ?: current.selectedProgram?.id
                ?: "ppl_6"
            repository.savePreferences(
                currentPrefsSnapshot(current).copy(
                    selectedProgramId = matchingProgramId,
                    selectedGoalName = goal.name
                )
            )
        }
    }

    fun selectShowAllGoals() {
        _showAllGoalPrograms.value = true
    }

    fun selectProgram(programId: String) {
        viewModelScope.launch {
            val current = uiState.value
            val programGoal = current.allPrograms.find { it.id == programId }?.goal ?: current.selectedGoal
            repository.savePreferences(
                currentPrefsSnapshot(current).copy(
                    selectedProgramId = programId,
                    selectedGoalName = programGoal.name
                )
            )
        }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            val current = uiState.value
            repository.savePreferences(
                currentPrefsSnapshot(current).copy(darkTheme = !current.darkTheme)
            )
        }
    }

    fun toggleVibration() {
        viewModelScope.launch {
            val current = uiState.value
            repository.savePreferences(
                currentPrefsSnapshot(current).copy(vibrationEnabled = !current.vibrationEnabled)
            )
        }
    }

    fun toggleKeepScreenOn() {
        viewModelScope.launch {
            val current = uiState.value
            repository.savePreferences(
                currentPrefsSnapshot(current).copy(keepScreenOn = !current.keepScreenOn)
            )
        }
    }

    fun setWeightUnit(newUnit: WeightUnit) {
        val current = uiState.value
        val oldUnit = current.weightUnit
        if (oldUnit == newUnit) return

        // Convert any in-progress active workout input strings so values stay equivalent
        _activeWorkout.update { state ->
            state?.copy(
                exercises = state.exercises.map { entry ->
                    entry.copy(
                        sets = entry.sets.map { s ->
                            val parsed = DecimalInputUtils.parseDecimalOrNull(s.weightKg)
                            if (parsed == null) s
                            else {
                                val kg = WeightUnitConverter.toKg(parsed, oldUnit)
                                s.copy(weightKg = WeightUnitConverter.formatFromKg(kg, newUnit))
                            }
                        }
                    )
                }
            )
        }
        scheduleDraftSave()

        viewModelScope.launch {
            repository.savePreferences(
                currentPrefsSnapshot(current).copy(weightUnitName = newUnit.name)
            )
        }
    }

    fun saveCalculatorProfile(profile: CalculatorProfile) {
        viewModelScope.launch {
            val current = uiState.value
            val sanitized = profile.copy(
                weightKg = profile.weightKg.coerceIn(25f, 300f),
                heightCm = profile.heightCm.coerceIn(100f, 240f),
                ageYears = profile.ageYears.coerceIn(12, 99)
            )
            if (sanitized == current.calculatorProfile) return@launch
            repository.savePreferences(
                currentPrefsSnapshot(current).copy(
                    calcWeightKg = sanitized.weightKg,
                    calcHeightCm = sanitized.heightCm,
                    calcAgeYears = sanitized.ageYears,
                    calcSexName = sanitized.sexName,
                    calcActivityName = sanitized.activityName
                )
            )
        }
    }

    fun updateMealTimeOverride(goal: TrainingGoal, slotIndex: Int, hour24: Int, minute: Int) {
        viewModelScope.launch {
            val current = uiState.value
            val updated = current.mealTimeOverrides.toMutableMap()
            updated[MealTimeOverridesCodec.keyFor(goal, slotIndex)] =
                hour24.coerceIn(0, 23) to minute.coerceIn(0, 59)
            repository.savePreferences(
                currentPrefsSnapshot(current).copy(
                    mealTimeOverridesJson = MealTimeOverridesCodec.encode(updated)
                )
            )
        }
    }

    fun resetMealTimeOverrides(goal: TrainingGoal) {
        viewModelScope.launch {
            val current = uiState.value
            val prefix = "${goal.name}_"
            val updated = current.mealTimeOverrides.filterKeys { !it.startsWith(prefix) }
            repository.savePreferences(
                currentPrefsSnapshot(current).copy(
                    mealTimeOverridesJson = MealTimeOverridesCodec.encode(updated)
                )
            )
        }
    }

    fun saveCustomProgram(program: HypertrophyProgram) {
        viewModelScope.launch {
            repository.saveCustomProgram(program)
            val current = uiState.value
            repository.savePreferences(
                currentPrefsSnapshot(current).copy(
                    selectedProgramId = program.id,
                    selectedGoalName = program.goal.name
                )
            )
        }
    }

    fun deleteCustomProgram(programId: String) {
        viewModelScope.launch {
            repository.deleteCustomProgram(programId)
        }
    }

    fun getProgramById(programId: String): HypertrophyProgram? =
        uiState.value.allPrograms.find { it.id == programId }

    fun addBodyWeight(weightKg: Float, note: String = "") {
        if (weightKg !in 25f..300f) return
        viewModelScope.launch {
            repository.addBodyWeight(weightKg, note)
        }
    }

    fun deleteBodyWeight(id: Long) {
        viewModelScope.launch {
            repository.deleteBodyWeight(id)
        }
    }

    fun updateWeeklyWeightReminder(enabled: Boolean, dayOfWeek: Int, hour24: Int) {
        viewModelScope.launch {
            val current = uiState.value
            repository.savePreferences(
                currentPrefsSnapshot(current).copy(
                    weeklyWeightReminderEnabled = enabled,
                    weightReminderDayOfWeek = dayOfWeek,
                    weightReminderHour = hour24.coerceIn(0, 23)
                )
            )
        }
    }

    fun setMealNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val current = uiState.value
            repository.savePreferences(
                currentPrefsSnapshot(current).copy(mealNotificationsEnabled = enabled)
            )
        }
    }

    fun addBodyMeasurement(waistCm: Float?, armCm: Float?, chestCm: Float?) {
        viewModelScope.launch {
            repository.addBodyMeasurement(waistCm, armCm, chestCm)
        }
    }

    fun deleteBodyMeasurement(id: Long) {
        viewModelScope.launch {
            repository.deleteBodyMeasurement(id)
        }
    }

    fun adjustWaterGlasses(delta: Int) {
        refreshTodayDate()
        viewModelScope.launch {
            val key = _currentDateKey.value
            val current = uiState.value.todayHabit.takeIf { it.dateKey == key }
                ?: DailyHabitStatus(dateKey = key)
            repository.saveDailyHabit(
                current.copy(
                    dateKey = key,
                    waterGlasses = (current.waterGlasses + delta).coerceIn(0, 20)
                )
            )
        }
    }

    fun toggleCreatineTaken() {
        refreshTodayDate()
        viewModelScope.launch {
            val key = _currentDateKey.value
            val current = uiState.value.todayHabit.takeIf { it.dateKey == key }
                ?: DailyHabitStatus(dateKey = key)
            repository.saveDailyHabit(
                current.copy(
                    dateKey = key,
                    creatineTaken = !current.creatineTaken
                )
            )
        }
    }

    fun toggleProteinGoalMet() {
        refreshTodayDate()
        viewModelScope.launch {
            val key = _currentDateKey.value
            val current = uiState.value.todayHabit.takeIf { it.dateKey == key }
                ?: DailyHabitStatus(dateKey = key)
            repository.saveDailyHabit(
                current.copy(
                    dateKey = key,
                    proteinGoalMet = !current.proteinGoalMet
                )
            )
        }
    }

    suspend fun buildBackupJson(): String {
        val snapshot = repository.exportLocalSnapshot()
        return LocalBackupManager.toJson(snapshot)
    }

    fun buildHistoryCsv(): String {
        val state = uiState.value
        return CsvExporter.exportWorkoutsToCsv(state.workoutHistory, state.weightUnit)
    }

    fun reportBackupExportSuccess() {
        _backupStatusMessage.value = "Copia de seguridad guardada correctamente."
    }

    fun reportCsvExportSuccess() {
        _backupStatusMessage.value = "Historial exportado en formato CSV correctamente."
    }

    fun restoreFromBackupJson(jsonText: String) {
        viewModelScope.launch {
            runCatching {
                val snapshot = LocalBackupManager.fromJson(jsonText)
                repository.restoreLocalSnapshot(snapshot)
            }.onSuccess { summary ->
                val customPart = if (summary.customProgramsCount > 0) {
                    ", ${summary.customProgramsCount} rutinas propias"
                } else ""
                _backupStatusMessage.value =
                    "Respaldo restaurado: ${summary.workoutsCount} sesiones, ${summary.weightsCount} pesajes, ${summary.measurementsCount} medidas$customPart."
            }.onFailure {
                _backupStatusMessage.value = "No se pudo leer el archivo de respaldo seleccionado. Tus datos actuales se mantuvieron intactos."
            }
        }
    }

    fun clearBackupStatusMessage() {
        _backupStatusMessage.value = null
    }

    fun checkForAppUpdate(rawRepoInput: String) {
        val normalized = GitHubUpdateChecker.normalizeRepoSlug(rawRepoInput)
        if (normalized == null) {
            _updateCheckState.value = AppUpdateUiState.Error(
                "Ingresa un repositorio válido con formato usuario/repositorio."
            )
            return
        }
        viewModelScope.launch {
            val current = uiState.value
            if (current.githubRepoSlug != normalized) {
                repository.savePreferences(
                    currentPrefsSnapshot(current).copy(githubRepoSlug = normalized)
                )
            }
            _updateCheckState.value = AppUpdateUiState.Checking
            _updateCheckState.value = GitHubUpdateChecker.checkLatestRelease(
                rawRepoInput = normalized,
                currentVersion = BuildConfig.VERSION_NAME
            )
        }
    }

    fun updateRoutineSearchQuery(query: String) {
        _routineSearchQuery.value = query
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateHistorySearchQuery(query: String) {
        _historySearchQuery.value = query
    }

    fun selectMuscleFilter(muscle: MuscleGroup?) {
        _selectedMuscleFilter.value = if (_selectedMuscleFilter.value == muscle) null else muscle
    }

    fun getExerciseById(exerciseId: String): Exercise? = repository.getExerciseById(exerciseId)

    fun observeRecentSetsForExercise(exerciseId: String): Flow<List<LoggedSet>> =
        repository.observeRecentSetsForExercise(exerciseId)

    fun logStandaloneExerciseSet(
        exercise: Exercise,
        weightKg: Float,
        reps: Int,
        startRestSeconds: Int = 90,
        setType: SetType = SetType.NORMAL
    ) {
        if (reps <= 0 || weightKg < 0f) return
        viewModelScope.launch {
            repository.logStandaloneSet(exercise, weightKg, reps, setType)
            startRestTimer(startRestSeconds)
        }
    }

    fun startWorkout(program: HypertrophyProgram, day: WorkoutDay) {
        viewModelScope.launch {
            val unit = uiState.value.weightUnit
            val entries = day.exercises.mapNotNull { routineEx ->
                val ex = repository.getExerciseById(routineEx.exerciseId) ?: return@mapNotNull null
                val lastSet = repository.getLastSetForExercise(ex.id)
                val lastWeightKg = lastSet?.first ?: ex.defaultWeightKg
                val defaultWeightText = WeightUnitConverter.formatFromKg(lastWeightKg, unit)
                val defaultReps = routineEx.targetReps.substringBefore("-").trim().ifEmpty { "10" }
                val suggestion = lastSet?.let { (prevW, prevR) ->
                    ProgressiveOverloadAnalyzer.computeOverloadSuggestion(
                        exercise = ex,
                        targetRepsRange = routineEx.targetReps,
                        previousWeightKg = prevW,
                        previousReps = prevR
                    )
                }
                val sets = (1..routineEx.targetSets).map { idx ->
                    ActiveSetEntry(
                        setNumber = idx,
                        weightKg = defaultWeightText,
                        reps = defaultReps,
                        isCompleted = false,
                        setType = SetType.NORMAL
                    )
                }
                ActiveExerciseEntry(
                    exercise = ex,
                    targetReps = routineEx.targetReps,
                    restSeconds = routineEx.restSeconds,
                    rirTarget = routineEx.rirTarget,
                    sets = sets,
                    overloadSuggestion = suggestion
                )
            }

            val startedAt = System.currentTimeMillis()
            val newState = ActiveWorkoutState(
                programId = program.id,
                programName = program.name,
                dayId = day.id,
                dayTitle = day.title,
                startedAtMillis = startedAt,
                exercises = entries,
                expandedExerciseId = entries.firstOrNull()?.exercise?.id
            )
            _activeWorkout.value = newState
            repository.saveActiveWorkoutDraft(newState)
            startElapsedTicker(startedAt)
        }
    }

    fun applyOverloadSuggestion(exerciseId: String) {
        val unit = uiState.value.weightUnit
        _activeWorkout.update { state ->
            state?.copy(
                exercises = state.exercises.map { entry ->
                    val suggestion = entry.overloadSuggestion
                    if (entry.exercise.id != exerciseId || suggestion == null) {
                        entry
                    } else {
                        val wText = WeightUnitConverter.formatFromKg(suggestion.suggestedWeightKg, unit)
                        val rText = suggestion.suggestedReps.toString()
                        entry.copy(
                            sets = entry.sets.map { s ->
                                if (s.isCompleted || s.setType == SetType.WARMUP) s
                                else s.copy(weightKg = wText, reps = rText)
                            }
                        )
                    }
                }
            )
        }
        scheduleDraftSave()
    }

    fun getExerciseAlternatives(exercise: Exercise): List<Exercise> {
        val activeIds = _activeWorkout.value?.exercises?.map { it.exercise.id }?.toSet().orEmpty()
        val sameMuscle = repository.exercises.filter {
            it.id != exercise.id && it.primaryMuscle == exercise.primaryMuscle
        }
        return sameMuscle.sortedBy { if (activeIds.contains(it.id)) 1 else 0 }
    }

    fun swapActiveExercise(oldExerciseId: String, newExercise: Exercise) {
        viewModelScope.launch {
            val current = _activeWorkout.value ?: return@launch
            val oldEntry = current.exercises.find { it.exercise.id == oldExerciseId } ?: return@launch
            val unit = uiState.value.weightUnit
            val lastSet = repository.getLastSetForExercise(newExercise.id)
            val lastWeightKg = lastSet?.first ?: newExercise.defaultWeightKg
            val weightText = WeightUnitConverter.formatFromKg(lastWeightKg, unit)
            val defaultReps = oldEntry.targetReps.substringBefore("-").trim().ifEmpty { "10" }
            val suggestion = lastSet?.let { (prevW, prevR) ->
                ProgressiveOverloadAnalyzer.computeOverloadSuggestion(
                    exercise = newExercise,
                    targetRepsRange = oldEntry.targetReps,
                    previousWeightKg = prevW,
                    previousReps = prevR
                )
            }
            val updatedEntry = oldEntry.copy(
                exercise = newExercise,
                sets = oldEntry.sets.map { set ->
                    if (set.isCompleted) set else set.copy(weightKg = weightText, reps = defaultReps)
                },
                overloadSuggestion = suggestion
            )
            _activeWorkout.update { state ->
                state?.copy(
                    exercises = state.exercises.map { entry ->
                        if (entry.exercise.id == oldExerciseId) updatedEntry else entry
                    },
                    expandedExerciseId = if (state.expandedExerciseId == oldExerciseId) {
                        newExercise.id
                    } else {
                        state.expandedExerciseId
                    }
                )
            }
            scheduleDraftSave()
        }
    }

    fun toggleExerciseAnimationPreview(exerciseId: String) {
        _activeWorkout.update { state ->
            state?.copy(
                expandedExerciseId = if (state.expandedExerciseId == exerciseId) null else exerciseId
            )
        }
    }

    fun updateSetValues(exerciseId: String, setNumber: Int, weightText: String, reps: String) {
        _activeWorkout.update { state ->
            state?.copy(
                exercises = state.exercises.map { ex ->
                    if (ex.exercise.id != exerciseId) ex
                    else ex.copy(
                        sets = ex.sets.map { s ->
                            if (s.setNumber == setNumber) s.copy(weightKg = weightText, reps = reps)
                            else s
                        }
                    )
                }
            )
        }
        scheduleDraftSave()
    }

    fun cycleSetType(exerciseId: String, setNumber: Int) {
        _activeWorkout.update { state ->
            state?.copy(
                exercises = state.exercises.map { ex ->
                    if (ex.exercise.id != exerciseId) ex
                    else ex.copy(
                        sets = ex.sets.map { s ->
                            if (s.setNumber == setNumber) s.copy(setType = s.setType.next())
                            else s
                        }
                    )
                }
            )
        }
        scheduleDraftSave()
    }

    fun copyFirstCompletedOrPreviousSet(exerciseId: String) {
        _activeWorkout.update { state ->
            state?.copy(
                exercises = state.exercises.map { ex ->
                    if (ex.exercise.id != exerciseId) ex
                    else {
                        val template = ex.sets.lastOrNull { it.isCompleted } ?: ex.sets.firstOrNull()
                        if (template == null) ex
                        else ex.copy(
                            sets = ex.sets.map { s ->
                                if (s.isCompleted || s.setType == SetType.WARMUP) s
                                else s.copy(weightKg = template.weightKg, reps = template.reps)
                            }
                        )
                    }
                }
            )
        }
        scheduleDraftSave()
    }

    fun updateExerciseNotes(exerciseId: String, notes: String) {
        _activeWorkout.update { state ->
            state?.copy(
                exercises = state.exercises.map { ex ->
                    if (ex.exercise.id != exerciseId) ex
                    else ex.copy(notes = notes.take(240))
                }
            )
        }
        scheduleDraftSave()
    }

    fun toggleSetCompleted(exerciseId: String, setNumber: Int) {
        var startedRestSeconds: Int? = null
        _activeWorkout.update { state ->
            state?.copy(
                exercises = state.exercises.map { ex ->
                    if (ex.exercise.id != exerciseId) ex
                    else ex.copy(
                        sets = ex.sets.map { s ->
                            if (s.setNumber == setNumber) {
                                val nextCompleted = !s.isCompleted
                                if (nextCompleted) {
                                    startedRestSeconds = if (s.setType == SetType.WARMUP) {
                                        minOf(60, ex.restSeconds)
                                    } else {
                                        ex.restSeconds
                                    }
                                }
                                s.copy(isCompleted = nextCompleted)
                            } else s
                        }
                    )
                }
            )
        }
        scheduleDraftSave()
        startedRestSeconds?.let { startRestTimer(it) }
    }

    fun addSetToExercise(exerciseId: String, setType: SetType = SetType.NORMAL) {
        _activeWorkout.update { state ->
            state?.copy(
                exercises = state.exercises.map { ex ->
                    if (ex.exercise.id != exerciseId) ex
                    else {
                        val last = ex.sets.lastOrNull()
                        val nextNum = (last?.setNumber ?: 0) + 1
                        ex.copy(
                            sets = ex.sets + ActiveSetEntry(
                                setNumber = nextNum,
                                weightKg = last?.weightKg ?: "20",
                                reps = last?.reps ?: "10",
                                isCompleted = false,
                                setType = setType
                            )
                        )
                    }
                }
            )
        }
        scheduleDraftSave()
    }

    fun removeLastSetFromExercise(exerciseId: String) {
        _activeWorkout.update { state ->
            state?.copy(
                exercises = state.exercises.map { ex ->
                    if (ex.exercise.id != exerciseId || ex.sets.size <= 1) ex
                    else ex.copy(sets = ex.sets.dropLast(1))
                }
            )
        }
        scheduleDraftSave()
    }

    fun startRestTimer(seconds: Int) {
        restTimerJob?.cancel()
        val target = max(15, seconds)
        _restTotal.value = target
        _restRemaining.value = target
        val endMs = System.currentTimeMillis() + target * 1000L
        _restEndTimeMillis.value = endMs
        launchRestLoop(endMs)
    }

    fun pauseRestTimer() {
        restTimerJob?.cancel()
        val endMs = _restEndTimeMillis.value
        if (endMs != null) {
            _restRemaining.value = ceil((endMs - System.currentTimeMillis()) / 1000.0)
                .toInt()
                .coerceAtLeast(0)
        }
        _restEndTimeMillis.value = null
        _isRestRunning.value = false
    }

    fun resumeRestTimer() {
        val secs = if (_restRemaining.value <= 0) _restTotal.value else _restRemaining.value
        _restRemaining.value = secs
        val endMs = System.currentTimeMillis() + secs * 1000L
        _restEndTimeMillis.value = endMs
        launchRestLoop(endMs)
    }

    private fun launchRestLoop(endTimeMillis: Long) {
        restTimerJob?.cancel()
        _isRestRunning.value = true
        restTimerJob = viewModelScope.launch {
            while (true) {
                val remaining = ceil((endTimeMillis - System.currentTimeMillis()) / 1000.0)
                    .toInt()
                    .coerceAtLeast(0)
                _restRemaining.value = remaining
                if (remaining <= 0) break
                delay(250L)
            }
            _isRestRunning.value = false
            _restEndTimeMillis.value = null
            _restFinishedEvent.tryEmit(Unit)
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        val currentRem = _restEndTimeMillis.value?.let { endMs ->
            ceil((endMs - System.currentTimeMillis()) / 1000.0).toInt().coerceAtLeast(0)
        } ?: _restRemaining.value

        val updated = (currentRem + deltaSeconds).coerceAtLeast(0)
        _restRemaining.value = updated
        if (updated > _restTotal.value) _restTotal.value = updated

        if (updated == 0) {
            restTimerJob?.cancel()
            _isRestRunning.value = false
            _restEndTimeMillis.value = null
        } else if (_isRestRunning.value) {
            val newEnd = System.currentTimeMillis() + updated * 1000L
            _restEndTimeMillis.value = newEnd
            launchRestLoop(newEnd)
        }
    }

    fun skipRestTimer() {
        restTimerJob?.cancel()
        _restRemaining.value = 0
        _isRestRunning.value = false
        _restEndTimeMillis.value = null
    }

    fun toggleStopwatch() {
        if (_isStopwatchRunning.value) {
            stopwatchJob?.cancel()
            val started = stopwatchStartedAtMillis
            if (started != null) {
                stopwatchAccumulatedSeconds += ((System.currentTimeMillis() - started) / 1000L).coerceAtLeast(0L)
                _stopwatchSeconds.value = stopwatchAccumulatedSeconds
            }
            stopwatchStartedAtMillis = null
            _isStopwatchRunning.value = false
        } else {
            stopwatchJob?.cancel()
            val started = System.currentTimeMillis()
            stopwatchStartedAtMillis = started
            _isStopwatchRunning.value = true
            stopwatchJob = viewModelScope.launch {
                while (true) {
                    val elapsed = ((System.currentTimeMillis() - started) / 1000L).coerceAtLeast(0L)
                    _stopwatchSeconds.value = stopwatchAccumulatedSeconds + elapsed
                    delay(250L)
                }
            }
        }
    }

    fun resetStopwatch() {
        stopwatchJob?.cancel()
        stopwatchAccumulatedSeconds = 0L
        stopwatchStartedAtMillis = null
        _isStopwatchRunning.value = false
        _stopwatchSeconds.value = 0L
    }

    fun finishActiveWorkout() {
        val current = _activeWorkout.value ?: return
        val unit = uiState.value.weightUnit
        val completedSets = current.exercises.flatMap { entry ->
            entry.sets.filter { it.isCompleted }.map { set ->
                val rawWeight = DecimalInputUtils.parseDecimalOrNull(set.weightKg) ?: 0f
                val weightKg = WeightUnitConverter.toKg(rawWeight, unit)
                val reps = set.reps.trim().toIntOrNull() ?: 0
                LoggedSet(
                    exerciseId = entry.exercise.id,
                    exerciseName = entry.exercise.name,
                    primaryMuscle = entry.exercise.primaryMuscle,
                    setNumber = set.setNumber,
                    weightKg = weightKg,
                    reps = reps,
                    setType = set.setType
                )
            }
        }

        val effectiveSets = completedSets.filter { it.setType.countsAsEffective }
        val elapsedSec = ((System.currentTimeMillis() - current.startedAtMillis) / 1000L)
            .coerceAtLeast(_elapsedSeconds.value)
        val durationMinutes = max(1, (elapsedSec / 60L).toInt())
        val totalVolume = effectiveSets.sumOf { (it.weightKg * it.reps).toDouble() }.toFloat()
        val log = WorkoutLog(
            programName = current.programName,
            dayTitle = current.dayTitle,
            completedAtMillis = System.currentTimeMillis(),
            durationMinutes = durationMinutes,
            totalVolumeKg = totalVolume,
            totalSets = effectiveSets.size,
            sets = completedSets
        )

        viewModelScope.launch {
            if (completedSets.isNotEmpty()) {
                repository.saveWorkoutLog(log)
                _lastCompletedSummary.value = log
            }
            clearActiveWorkout()
        }
    }

    fun cancelActiveWorkout() {
        clearActiveWorkout()
    }

    fun dismissCompletedSummary() {
        _lastCompletedSummary.value = null
    }

    fun deleteWorkoutLog(workoutId: Long) {
        viewModelScope.launch {
            repository.deleteWorkout(workoutId)
        }
    }

    private fun scheduleDraftSave() {
        draftSaveJob?.cancel()
        val snapshot = _activeWorkout.value ?: return
        draftSaveJob = viewModelScope.launch {
            delay(250L)
            runCatching { repository.saveActiveWorkoutDraft(snapshot) }
        }
    }

    private fun clearActiveWorkout() {
        draftSaveJob?.cancel()
        elapsedTimerJob?.cancel()
        restTimerJob?.cancel()
        _activeWorkout.value = null
        _elapsedSeconds.value = 0L
        _restRemaining.value = 0
        _isRestRunning.value = false
        _restEndTimeMillis.value = null
        viewModelScope.launch {
            runCatching { repository.clearActiveWorkoutDraft() }
        }
    }

    private fun startElapsedTicker(startedAtMillis: Long) {
        elapsedTimerJob?.cancel()
        _elapsedSeconds.value = ((System.currentTimeMillis() - startedAtMillis) / 1000L).coerceAtLeast(0L)
        elapsedTimerJob = viewModelScope.launch {
            while (true) {
                _elapsedSeconds.value = ((System.currentTimeMillis() - startedAtMillis) / 1000L).coerceAtLeast(0L)
                delay(1000L)
            }
        }
    }

    private fun computeStats(
        history: List<WorkoutLog>,
        selectedProgram: HypertrophyProgram?
    ): ProgressStats {
        val targetSets = (selectedProgram?.weeklyMuscleSets?.values?.sum() ?: 80).coerceAtLeast(1)
        val targetSessions = (selectedProgram?.daysPerWeek ?: 6).coerceAtLeast(1)
        val weekStartMillis = DecimalInputUtils.weekStartMondayMillis(System.currentTimeMillis())

        val thisWeekLogs = history.filter { it.completedAtMillis >= weekStartMillis }
        val weeklySets = thisWeekLogs.sumOf { log ->
            if (log.sets.isNotEmpty()) log.sets.count { it.setType.countsAsEffective }
            else log.totalSets
        }
        val weeklySessions = thisWeekLogs.count { it.programName != "Seguimiento Individual" }
            .let { fullSessions ->
                if (fullSessions > 0) fullSessions else if (thisWeekLogs.isNotEmpty()) 1 else 0
            }
        val weeklyPercent = computeWeeklyGoalPercent(weeklySets, targetSets)

        if (history.isEmpty()) {
            return ProgressStats(
                weeklyCompletedSets = 0,
                weeklyTargetSets = targetSets,
                weeklyCompletedSessions = 0,
                weeklyTargetSessions = targetSessions,
                weeklyGoalCompletionPercent = 0f
            )
        }

        val totalVolume = history.sumOf { log ->
            if (log.sets.isNotEmpty()) {
                log.sets.filter { it.setType.countsAsEffective }
                    .sumOf { (it.weightKg * it.reps).toDouble() }
            } else {
                log.totalVolumeKg.toDouble()
            }
        }.toFloat()
        val totalSets = history.sumOf { log ->
            if (log.sets.isNotEmpty()) log.sets.count { it.setType.countsAsEffective }
            else log.totalSets
        }
        val muscleCounts = mutableMapOf<MuscleGroup, Int>()
        val prByExercise = mutableMapOf<String, PersonalRecord>()

        history.forEach { log ->
            log.sets.filter { it.setType.countsAsEffective }.forEach { set ->
                muscleCounts[set.primaryMuscle] = (muscleCounts[set.primaryMuscle] ?: 0) + 1
                val setVol = set.weightKg * set.reps
                val existing = prByExercise[set.exerciseId]
                if (existing == null || set.weightKg > existing.maxWeightKg ||
                    (set.weightKg == existing.maxWeightKg && setVol > existing.bestVolumeSetKg)
                ) {
                    prByExercise[set.exerciseId] = PersonalRecord(
                        exerciseName = set.exerciseName,
                        maxWeightKg = max(existing?.maxWeightKg ?: 0f, set.weightKg),
                        bestVolumeSetKg = max(existing?.bestVolumeSetKg ?: 0f, setVol),
                        muscle = set.primaryMuscle
                    )
                }
            }
        }

        return ProgressStats(
            totalWorkouts = history.size,
            totalVolumeKg = totalVolume,
            totalSets = totalSets,
            muscleSetCounts = muscleCounts,
            personalRecords = prByExercise.values
                .sortedByDescending { it.maxWeightKg }
                .take(8),
            weeklyCompletedSets = weeklySets,
            weeklyTargetSets = targetSets,
            weeklyCompletedSessions = weeklySessions,
            weeklyTargetSessions = targetSessions,
            weeklyGoalCompletionPercent = weeklyPercent
        )
    }

    private fun filterProgramsByQuery(
        programs: List<HypertrophyProgram>,
        rawQuery: String
    ): List<HypertrophyProgram> {
        val query = rawQuery.trim()
        if (query.isEmpty()) return programs
        return programs.filter { program ->
            val matchesMeta = program.name.contains(query, ignoreCase = true) ||
                program.subtitle.contains(query, ignoreCase = true) ||
                program.weeklyMuscleSets.keys.any { it.labelEs.contains(query, ignoreCase = true) }

            val matchesDayOrExercise = program.days.any { day ->
                day.title.contains(query, ignoreCase = true) ||
                    day.focusSummary.contains(query, ignoreCase = true) ||
                    day.exercises.any { routineEx ->
                        val ex = repository.getExerciseById(routineEx.exerciseId)
                        ex != null && (
                            ex.name.contains(query, ignoreCase = true) ||
                                ex.primaryMuscle.labelEs.contains(query, ignoreCase = true) ||
                                ex.secondaryMuscles.any { it.labelEs.contains(query, ignoreCase = true) } ||
                                ex.equipment.labelEs.contains(query, ignoreCase = true)
                            )
                    }
            }
            matchesMeta || matchesDayOrExercise
        }
    }

    private fun todayDateKey(): String = DecimalInputUtils.formatDateKey(System.currentTimeMillis())

    private data class TrackingSnapshot(
        val bodyWeights: List<BodyWeightEntry>,
        val bodyMeasurements: List<BodyMeasurementEntry>,
        val todayHabit: DailyHabitStatus,
        val backupStatusMessage: String?,
        val updateCheckState: AppUpdateUiState
    )

    private data class DataSnapshot(
        val prefs: UserPreferenceEntity,
        val history: List<WorkoutLog>,
        val customPrograms: List<HypertrophyProgram>,
        val tracking: TrackingSnapshot
    )

    private data class FilterSnapshot(
        val routineQuery: String,
        val exerciseQuery: String,
        val historyQuery: String,
        val muscleFilter: MuscleGroup?,
        val showAllGoals: Boolean
    )

    private data class RestSnapshot(
        val remaining: Int,
        val total: Int,
        val isRunning: Boolean,
        val endTimeMillis: Long?
    )

    private data class TimerSnapshot(
        val elapsed: Long,
        val restRemaining: Int,
        val restTotal: Int,
        val isRestRunning: Boolean,
        val restEndTimeMillis: Long?,
        val stopwatchSeconds: Long,
        val isStopwatchRunning: Boolean
    )

    companion object {
        fun factory(repository: WorkoutRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HiperGymViewModel(repository) as T
                }
            }
    }
}
