package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.domain.model.TrainingGoal
import com.example.domain.util.CubanNutritionGuide
import java.util.Calendar

object ReminderScheduler {

    const val ACTION_WEEKLY_WEIGHT = "com.example.hipergym.ACTION_WEEKLY_WEIGHT"
    const val ACTION_MEAL_REMINDER = "com.example.hipergym.ACTION_MEAL_REMINDER"
    const val ACTION_REST_COMPLETE = "com.example.hipergym.ACTION_REST_COMPLETE"

    const val EXTRA_GOAL_NAME = "extra_goal_name"
    const val EXTRA_SLOT_INDEX = "extra_slot_index"
    const val EXTRA_MEAL_NAME = "extra_meal_name"
    const val EXTRA_TIME_WINDOW = "extra_time_window"
    const val EXTRA_FOOD_SUGGESTION = "extra_food_suggestion"

    private const val REQ_CODE_WEEKLY_WEIGHT = 9001
    private const val REQ_CODE_REST_COMPLETE = 9002
    private const val REQ_CODE_MEAL_BASE = 9100
    private const val MAX_MEAL_SLOTS = 6

    fun scheduleRestTimerAlarm(context: Context, triggerAtMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_REST_COMPLETE
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_CODE_REST_COMPLETE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        ReminderNotificationHelper.ensureChannels(context)
        ReminderNotificationHelper.cancelRestFinishedNotification(context)
        runCatching {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }

    fun cancelRestTimerAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_REST_COMPLETE
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQ_CODE_REST_COMPLETE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
        ReminderNotificationHelper.cancelRestFinishedNotification(context)
    }

    fun syncWeeklyWeightReminder(
        context: Context,
        enabled: Boolean,
        dayOfWeek: Int,
        hour24: Int,
        goal: TrainingGoal
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_WEEKLY_WEIGHT
            putExtra(EXTRA_GOAL_NAME, goal.name)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQ_CODE_WEEKLY_WEIGHT,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!enabled) {
            alarmManager.cancel(pendingIntent)
            return
        }

        ReminderNotificationHelper.ensureChannels(context)
        val triggerAt = computeNextWeeklyTriggerMillis(
            nowMillis = System.currentTimeMillis(),
            dayOfWeek = dayOfWeek,
            hour24 = hour24,
            minute = 0
        )
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            AlarmManager.INTERVAL_DAY * 7L,
            pendingIntent
        )
    }

    fun syncMealReminders(
        context: Context,
        enabled: Boolean,
        goal: TrainingGoal,
        timeOverrides: Map<String, Pair<Int, Int>> = emptyMap()
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        // Always cancel existing meal slots first so switching goals replaces schedules cleanly
        for (idx in 0 until MAX_MEAL_SLOTS) {
            val cancelIntent = Intent(context, ReminderReceiver::class.java).apply {
                action = ACTION_MEAL_REMINDER
            }
            val pi = PendingIntent.getBroadcast(
                context,
                REQ_CODE_MEAL_BASE + idx,
                cancelIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pi)
        }

        if (!enabled) return

        ReminderNotificationHelper.ensureChannels(context)
        val plan = CubanNutritionGuide.getPlanForGoal(goal)
        val effectiveSlots = CubanNutritionGuide.applyTimeOverrides(goal, plan.mealSlots, timeOverrides)
        val now = System.currentTimeMillis()

        effectiveSlots.forEachIndexed { idx, slot ->
            val suggestion = slot.foods.take(2).joinToString(" · ")
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                action = ACTION_MEAL_REMINDER
                putExtra(EXTRA_SLOT_INDEX, idx)
                putExtra(EXTRA_MEAL_NAME, slot.mealName)
                putExtra(EXTRA_TIME_WINDOW, slot.timeWindow)
                putExtra(EXTRA_FOOD_SUGGESTION, suggestion)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                REQ_CODE_MEAL_BASE + idx,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val triggerAt = computeNextDailyTriggerMillis(
                nowMillis = now,
                hour24 = slot.hour24,
                minute = slot.minute
            )
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                AlarmManager.INTERVAL_DAY,
                pi
            )
        }
    }

    fun computeNextWeeklyTriggerMillis(
        nowMillis: Long,
        dayOfWeek: Int,
        hour24: Int,
        minute: Int
    ): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.DAY_OF_WEEK, dayOfWeek)
            set(Calendar.HOUR_OF_DAY, hour24.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= nowMillis) {
            cal.add(Calendar.WEEK_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    fun computeNextDailyTriggerMillis(
        nowMillis: Long,
        hour24: Int,
        minute: Int
    ): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour24.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= nowMillis) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }
}
