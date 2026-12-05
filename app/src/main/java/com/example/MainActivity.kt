package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppDatabase
import com.example.data.repository.WorkoutRepository
import com.example.notifications.ReminderNotificationHelper
import com.example.ui.HiperGymApp
import com.example.ui.HiperGymViewModel

class MainActivity : ComponentActivity() {

    private var pendingNavigationRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingNavigationRoute = intent?.getStringExtra(ReminderNotificationHelper.EXTRA_TARGET_ROUTE)

        val database = AppDatabase.getInstance(applicationContext)
        val repository = WorkoutRepository(database.workoutDao())

        setContent {
            val viewModel: HiperGymViewModel = viewModel(
                factory = HiperGymViewModel.factory(repository)
            )
            HiperGymApp(
                viewModel = viewModel,
                pendingNavigationRoute = pendingNavigationRoute,
                onPendingRouteConsumed = { pendingNavigationRoute = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val route = intent.getStringExtra(ReminderNotificationHelper.EXTRA_TARGET_ROUTE)
        if (!route.isNullOrBlank()) {
            pendingNavigationRoute = route
        }
    }
}
