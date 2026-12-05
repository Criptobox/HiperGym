package com.example.ui

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.domain.util.DecimalInputUtils
import com.example.domain.util.WeightUnitConverter
import com.example.notifications.ReminderScheduler
import com.example.ui.components.FloatingBottomNavBar
import com.example.ui.components.FloatingNavItem
import com.example.ui.navigation.HiperGymNavHost
import com.example.ui.navigation.HiperGymRoutes
import com.example.ui.theme.HiperGymTheme
import kotlinx.coroutines.flow.collectLatest

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = HiperGymRoutes.ROUTINES,
        labelRes = R.string.nav_routines,
        selectedIcon = Icons.Rounded.FitnessCenter,
        unselectedIcon = Icons.Outlined.FitnessCenter,
        testTag = "nav_tab_routines"
    ),
    TopLevelDestination(
        route = HiperGymRoutes.EXERCISES,
        labelRes = R.string.nav_exercises,
        selectedIcon = Icons.Rounded.PlayCircle,
        unselectedIcon = Icons.Outlined.PlayCircle,
        testTag = "nav_tab_exercises"
    ),
    TopLevelDestination(
        route = HiperGymRoutes.NUTRITION,
        labelRes = R.string.nav_nutrition,
        selectedIcon = Icons.Rounded.Restaurant,
        unselectedIcon = Icons.Outlined.Restaurant,
        testTag = "nav_tab_nutrition"
    ),
    TopLevelDestination(
        route = HiperGymRoutes.HISTORY,
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Rounded.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_tab_history"
    ),
    TopLevelDestination(
        route = HiperGymRoutes.PROGRESS,
        labelRes = R.string.nav_progress,
        selectedIcon = Icons.Rounded.BarChart,
        unselectedIcon = Icons.Outlined.BarChart,
        testTag = "nav_tab_progress"
    )
)

@Composable
fun HiperGymApp(
    viewModel: HiperGymViewModel,
    navController: NavHostController = rememberNavController(),
    pendingNavigationRoute: String? = null,
    onPendingRouteConsumed: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Resync date key (midnight rollover) and wall-clock timers whenever app resumes
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAppResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(viewModel, uiState.vibrationEnabled) {
        viewModel.restFinishedEvent.collectLatest {
            if (uiState.vibrationEnabled) {
                triggerRestCompleteVibration(context)
            }
        }
    }

    // Schedule / cancel background rest timer alarm so user is notified even if screen locks
    LaunchedEffect(uiState.restEndTimeMillis) {
        val endMs = uiState.restEndTimeMillis
        if (endMs != null && endMs > System.currentTimeMillis() + 1_000L) {
            ReminderScheduler.scheduleRestTimerAlarm(context, endMs)
        } else {
            ReminderScheduler.cancelRestTimerAlarm(context)
        }
    }

    LaunchedEffect(pendingNavigationRoute, uiState.activeWorkout) {
        val target = pendingNavigationRoute ?: return@LaunchedEffect
        when (target) {
            HiperGymRoutes.PROGRESS, HiperGymRoutes.NUTRITION -> {
                navController.navigate(target) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            HiperGymRoutes.ACTIVE_WORKOUT -> {
                if (uiState.activeWorkout != null) {
                    navController.navigate(HiperGymRoutes.ACTIVE_WORKOUT) {
                        launchSingleTop = true
                    }
                }
            }
        }
        onPendingRouteConsumed()
    }

    LaunchedEffect(
        uiState.prefsLoaded,
        uiState.weeklyWeightReminderEnabled,
        uiState.weightReminderDayOfWeek,
        uiState.weightReminderHour,
        uiState.selectedGoal
    ) {
        if (uiState.prefsLoaded) {
            ReminderScheduler.syncWeeklyWeightReminder(
                context = context,
                enabled = uiState.weeklyWeightReminderEnabled,
                dayOfWeek = uiState.weightReminderDayOfWeek,
                hour24 = uiState.weightReminderHour,
                goal = uiState.selectedGoal
            )
        }
    }

    LaunchedEffect(
        uiState.prefsLoaded,
        uiState.mealNotificationsEnabled,
        uiState.selectedGoal,
        uiState.mealTimeOverrides
    ) {
        if (uiState.prefsLoaded) {
            ReminderScheduler.syncMealReminders(
                context = context,
                enabled = uiState.mealNotificationsEnabled,
                goal = uiState.selectedGoal,
                timeOverrides = uiState.mealTimeOverrides
            )
        }
    }

    HiperGymTheme(darkTheme = uiState.darkTheme) {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val currentRoute = currentDestination?.route
        val isFullScreenDestination = currentRoute == HiperGymRoutes.ACTIVE_WORKOUT ||
            currentRoute == HiperGymRoutes.EXERCISE_DETAIL ||
            currentRoute == HiperGymRoutes.STATS ||
            currentRoute?.startsWith("custom_routine") == true

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp && !isFullScreenDestination

            val navItems = topLevelDestinations.map { dest ->
                FloatingNavItem(
                    route = dest.route,
                    label = stringResource(dest.labelRes),
                    selectedIcon = dest.selectedIcon,
                    unselectedIcon = dest.unselectedIcon,
                    testTag = dest.testTag
                )
            }

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (!useRail && !isFullScreenDestination) {
                        FloatingBottomNavBar(
                            items = navItems,
                            selectedRouteChecker = { route ->
                                currentDestination?.hierarchy?.any { it.route == route } == true
                            },
                            onSelect = { route ->
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.statusBars)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            Spacer(modifier = Modifier.height(16.dp))
                            topLevelDestinations.forEach { dest ->
                                val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(dest.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) {
                        HiperGymNavHost(
                            navController = navController,
                            uiState = uiState,
                            viewModel = viewModel
                        )
                    }
                }
            }

            uiState.lastCompletedSummary?.let { summary ->
                val unit = uiState.weightUnit
                val volDisplay = WeightUnitConverter.fromKg(summary.totalVolumeKg, unit).toInt()
                AlertDialog(
                    onDismissRequest = viewModel::dismissCompletedSummary,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    title = { Text("¡Entreno completado!") },
                    text = {
                        Column {
                            Text(
                                text = summary.dayTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Duración: ${summary.durationMinutes} min\nSeries efectivas: ${summary.totalSets}\nVolumen levantado: $volDisplay ${unit.symbol}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                val text = DecimalInputUtils.formatShareableWorkoutSummary(summary, unit)
                                runCatching {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Entreno HiperGym: ${summary.dayTitle}")
                                        putExtra(Intent.EXTRA_TEXT, text)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, "Compartir resumen")
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Compartir")
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.dismissCompletedSummary()
                                navController.navigate(HiperGymRoutes.PROGRESS) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        ) {
                            Text("Ver progreso")
                        }
                    }
                )
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun triggerRestCompleteVibration(context: Context) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator?.vibrate(
                VibrationEffect.createOneShot(250L, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(
                    VibrationEffect.createOneShot(250L, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                vibrator?.vibrate(250L)
            }
        }
    }
}
