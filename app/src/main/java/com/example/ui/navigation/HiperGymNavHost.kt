package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.data.catalog.HypertrophyCatalog
import com.example.ui.HiperGymViewModel
import com.example.ui.MainUiState
import com.example.ui.screens.ActiveWorkoutScreen
import com.example.ui.screens.CustomRoutineBuilderScreen
import com.example.ui.screens.ExerciseDetailTrackingScreen
import com.example.ui.screens.ExercisesScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.RoutinesScreen
import com.example.ui.screens.StatisticsScreen

object HiperGymRoutes {
    const val ROUTINES = "routines"
    const val EXERCISES = "exercises"
    const val NUTRITION = "nutrition"
    const val HISTORY = "history"
    const val PROGRESS = "progress"
    const val STATS = "stats"
    const val ACTIVE_WORKOUT = "active_workout"
    const val ARG_EXERCISE_ID = "exerciseId"
    const val EXERCISE_DETAIL = "exercise_detail/{$ARG_EXERCISE_ID}"
    const val ARG_PROGRAM_ID = "programId"
    const val ARG_DUPLICATE = "duplicate"
    const val CUSTOM_ROUTINE = "custom_routine?$ARG_PROGRAM_ID={$ARG_PROGRAM_ID}&$ARG_DUPLICATE={$ARG_DUPLICATE}"

    fun exerciseDetailRoute(exerciseId: String): String = "exercise_detail/$exerciseId"

    fun customRoutineRoute(programId: String? = null, duplicate: Boolean = false): String {
        val pid = programId.orEmpty()
        return "custom_routine?$ARG_PROGRAM_ID=$pid&$ARG_DUPLICATE=$duplicate"
    }
}

@Composable
fun HiperGymNavHost(
    navController: NavHostController,
    uiState: MainUiState,
    viewModel: HiperGymViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = HiperGymRoutes.ROUTINES,
        modifier = modifier
    ) {
        composable(HiperGymRoutes.ROUTINES) {
            RoutinesScreen(
                uiState = uiState,
                onSearchQueryChange = viewModel::updateRoutineSearchQuery,
                onSelectGoal = viewModel::selectGoal,
                onShowAllGoals = viewModel::selectShowAllGoals,
                onOpenNutrition = {
                    navController.navigate(HiperGymRoutes.NUTRITION) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onSelectProgram = viewModel::selectProgram,
                onStartWorkout = { program, day ->
                    viewModel.startWorkout(program, day)
                    navController.navigate(HiperGymRoutes.ACTIVE_WORKOUT)
                },
                onResumeWorkout = {
                    navController.navigate(HiperGymRoutes.ACTIVE_WORKOUT)
                },
                onOpenExerciseDetail = { exercise ->
                    navController.navigate(HiperGymRoutes.exerciseDetailRoute(exercise.id))
                },
                onToggleTheme = viewModel::toggleTheme,
                onCreateCustomRoutine = {
                    navController.navigate(HiperGymRoutes.customRoutineRoute())
                },
                onEditCustomRoutine = { programId ->
                    navController.navigate(HiperGymRoutes.customRoutineRoute(programId, duplicate = false))
                },
                onDuplicateRoutine = { programId ->
                    navController.navigate(HiperGymRoutes.customRoutineRoute(programId, duplicate = true))
                },
                onDeleteCustomRoutine = viewModel::deleteCustomProgram,
                modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
            )
        }

        composable(HiperGymRoutes.EXERCISES) {
            ExercisesScreen(
                uiState = uiState,
                onSearchChange = viewModel::updateSearchQuery,
                onSelectMuscleFilter = viewModel::selectMuscleFilter,
                onOpenExerciseDetail = { exercise ->
                    navController.navigate(HiperGymRoutes.exerciseDetailRoute(exercise.id))
                },
                modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
            )
        }

        composable(HiperGymRoutes.NUTRITION) {
            NutritionScreen(
                uiState = uiState,
                onSelectGoal = viewModel::selectGoal,
                onToggleMealNotifications = viewModel::setMealNotificationsEnabled,
                onAdjustWater = viewModel::adjustWaterGlasses,
                onToggleCreatine = viewModel::toggleCreatineTaken,
                onToggleProtein = viewModel::toggleProteinGoalMet,
                onGoToRoutines = {
                    navController.navigate(HiperGymRoutes.ROUTINES) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onSaveCalculatorProfile = viewModel::saveCalculatorProfile,
                onUpdateMealTime = viewModel::updateMealTimeOverride,
                onResetMealTimes = viewModel::resetMealTimeOverrides,
                modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
            )
        }

        composable(HiperGymRoutes.HISTORY) {
            HistoryScreen(
                uiState = uiState,
                onSearchChange = viewModel::updateHistorySearchQuery,
                onDeleteLog = viewModel::deleteWorkoutLog,
                onOpenExerciseById = { exerciseId ->
                    navController.navigate(HiperGymRoutes.exerciseDetailRoute(exerciseId))
                },
                onGoToRoutines = {
                    navController.navigate(HiperGymRoutes.ROUTINES) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
            )
        }

        composable(HiperGymRoutes.PROGRESS) {
            ProgressScreen(
                uiState = uiState,
                onDeleteLog = viewModel::deleteWorkoutLog,
                onToggleVibration = viewModel::toggleVibration,
                onAddBodyWeight = viewModel::addBodyWeight,
                onDeleteBodyWeight = viewModel::deleteBodyWeight,
                onUpdateWeeklyWeightReminder = viewModel::updateWeeklyWeightReminder,
                onAddBodyMeasurement = viewModel::addBodyMeasurement,
                onDeleteBodyMeasurement = viewModel::deleteBodyMeasurement,
                onBuildBackupJson = viewModel::buildBackupJson,
                onBackupExportSuccess = viewModel::reportBackupExportSuccess,
                onImportBackupJson = viewModel::restoreFromBackupJson,
                onDismissBackupStatus = viewModel::clearBackupStatusMessage,
                onCheckForUpdate = viewModel::checkForAppUpdate,
                onGoToRoutines = {
                    navController.navigate(HiperGymRoutes.ROUTINES) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onOpenHistory = {
                    navController.navigate(HiperGymRoutes.HISTORY) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onOpenStats = {
                    navController.navigate(HiperGymRoutes.STATS)
                },
                onSetWeightUnit = viewModel::setWeightUnit,
                onToggleKeepScreenOn = viewModel::toggleKeepScreenOn,
                onBuildHistoryCsv = viewModel::buildHistoryCsv,
                onCsvExportSuccess = viewModel::reportCsvExportSuccess,
                modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
            )
        }

        composable(HiperGymRoutes.STATS) {
            StatisticsScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onOpenExerciseById = { exerciseId ->
                    navController.navigate(HiperGymRoutes.exerciseDetailRoute(exerciseId))
                },
                onGoToRoutines = {
                    navController.navigate(HiperGymRoutes.ROUTINES) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        composable(
            route = HiperGymRoutes.CUSTOM_ROUTINE,
            arguments = listOf(
                navArgument(HiperGymRoutes.ARG_PROGRAM_ID) {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument(HiperGymRoutes.ARG_DUPLICATE) {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { backStackEntry ->
            val programId = backStackEntry.arguments
                ?.getString(HiperGymRoutes.ARG_PROGRAM_ID)
                .orEmpty()
            val duplicate = backStackEntry.arguments
                ?.getBoolean(HiperGymRoutes.ARG_DUPLICATE)
                ?: false
            val initialProgram = if (programId.isNotBlank()) {
                viewModel.getProgramById(programId)
            } else null

            CustomRoutineBuilderScreen(
                allExercises = HypertrophyCatalog.exercises,
                initialProgram = initialProgram,
                defaultGoal = uiState.selectedGoal,
                isDuplicateMode = duplicate,
                onBack = { navController.popBackStack() },
                onSave = { built ->
                    viewModel.saveCustomProgram(built)
                    navController.popBackStack()
                }
            )
        }

        composable(HiperGymRoutes.ACTIVE_WORKOUT) {
            ActiveWorkoutScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onToggleAnimationPreview = viewModel::toggleExerciseAnimationPreview,
                onUpdateSet = viewModel::updateSetValues,
                onToggleSetComplete = viewModel::toggleSetCompleted,
                onCycleSetType = viewModel::cycleSetType,
                onCopyPreviousSet = viewModel::copyFirstCompletedOrPreviousSet,
                onUpdateExerciseNotes = viewModel::updateExerciseNotes,
                onToggleKeepScreenOn = viewModel::toggleKeepScreenOn,
                onAddSet = { exerciseId -> viewModel.addSetToExercise(exerciseId) },
                onRemoveSet = viewModel::removeLastSetFromExercise,
                onApplyOverloadSuggestion = viewModel::applyOverloadSuggestion,
                onGetAlternatives = viewModel::getExerciseAlternatives,
                onSwapExercise = viewModel::swapActiveExercise,
                onStartRest = viewModel::startRestTimer,
                onAdjustRest = viewModel::adjustRestTimer,
                onSkipRest = viewModel::skipRestTimer,
                onFinishWorkout = {
                    viewModel.finishActiveWorkout()
                    navController.popBackStack()
                },
                onCancelWorkout = {
                    viewModel.cancelActiveWorkout()
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = HiperGymRoutes.EXERCISE_DETAIL,
            arguments = listOf(
                navArgument(HiperGymRoutes.ARG_EXERCISE_ID) {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val exerciseId = backStackEntry.arguments?.getString(HiperGymRoutes.ARG_EXERCISE_ID).orEmpty()
            val exercise = viewModel.getExerciseById(exerciseId)
            if (exercise != null) {
                val recentSets by viewModel.observeRecentSetsForExercise(exercise.id)
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                ExerciseDetailTrackingScreen(
                    exercise = exercise,
                    recentSets = recentSets,
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onLogSet = { weightKg, reps ->
                        viewModel.logStandaloneExerciseSet(exercise, weightKg, reps)
                    },
                    onStartRest = viewModel::startRestTimer,
                    onPauseRest = viewModel::pauseRestTimer,
                    onResumeRest = viewModel::resumeRestTimer,
                    onAdjustRest = viewModel::adjustRestTimer,
                    onResetRest = viewModel::skipRestTimer,
                    onToggleStopwatch = viewModel::toggleStopwatch,
                    onResetStopwatch = viewModel::resetStopwatch
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Ejercicio no encontrado")
                }
            }
        }
    }
}
