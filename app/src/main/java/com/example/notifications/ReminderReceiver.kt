package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.AppDatabase
import com.example.domain.model.TrainingGoal
import com.example.domain.util.MealTimeOverridesCodec
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        when (action) {
            ReminderScheduler.ACTION_REST_COMPLETE -> {
                ReminderNotificationHelper.showRestFinishedNotification(context)
            }

            ReminderScheduler.ACTION_WEEKLY_WEIGHT -> {
                val goalName = intent.getStringExtra(ReminderScheduler.EXTRA_GOAL_NAME).orEmpty()
                val goal = runCatching { TrainingGoal.valueOf(goalName) }
                    .getOrDefault(TrainingGoal.MUSCLE_GAIN)
                ReminderNotificationHelper.showWeeklyWeightNotification(context, goal)
            }

            ReminderScheduler.ACTION_MEAL_REMINDER -> {
                val slotIndex = intent.getIntExtra(ReminderScheduler.EXTRA_SLOT_INDEX, 0)
                val mealName = intent.getStringExtra(ReminderScheduler.EXTRA_MEAL_NAME)
                    ?: "Comida programada"
                val timeWindow = intent.getStringExtra(ReminderScheduler.EXTRA_TIME_WINDOW)
                    ?: ""
                val suggestion = intent.getStringExtra(ReminderScheduler.EXTRA_FOOD_SUGGESTION)
                    ?: ""
                ReminderNotificationHelper.showMealTimingNotification(
                    context = context,
                    slotIndex = slotIndex,
                    mealName = mealName,
                    timeWindow = timeWindow,
                    foodSuggestion = suggestion
                )
            }

            Intent.ACTION_BOOT_COMPLETED -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val prefs = AppDatabase.getInstance(context)
                            .workoutDao()
                            .getPreferencesOnce()
                        if (prefs != null) {
                            val goal = runCatching { TrainingGoal.valueOf(prefs.selectedGoalName) }
                                .getOrDefault(TrainingGoal.MUSCLE_GAIN)
                            val overrides = MealTimeOverridesCodec.decode(prefs.mealTimeOverridesJson)
                            ReminderScheduler.syncWeeklyWeightReminder(
                                context = context,
                                enabled = prefs.weeklyWeightReminderEnabled,
                                dayOfWeek = prefs.weightReminderDayOfWeek,
                                hour24 = prefs.weightReminderHour,
                                goal = goal
                            )
                            ReminderScheduler.syncMealReminders(
                                context = context,
                                enabled = prefs.mealNotificationsEnabled,
                                goal = goal,
                                timeOverrides = overrides
                            )
                        }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
