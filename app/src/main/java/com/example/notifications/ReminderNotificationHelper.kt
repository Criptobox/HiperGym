package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.model.TrainingGoal
import com.example.ui.navigation.HiperGymRoutes

object ReminderNotificationHelper {

    const val CHANNEL_WEIGHT_ID = "hipergym_weekly_weight"
    const val CHANNEL_MEALS_ID = "hipergym_meal_timing"
    const val CHANNEL_REST_ID = "hipergym_rest_timer"
    const val EXTRA_TARGET_ROUTE = "extra_target_route"

    private const val WEIGHT_NOTIFICATION_ID = 4001
    private const val REST_NOTIFICATION_ID = 4002
    private const val MEAL_NOTIFICATION_BASE_ID = 4100
    private const val BRAND_ACCENT_ARGB = 0xFFC6FF00.toInt()

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val weightChannel = NotificationChannel(
            CHANNEL_WEIGHT_ID,
            "Pesaje semanal",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Recordatorio semanal para registrar tu peso corporal"
        }

        val mealsChannel = NotificationChannel(
            CHANNEL_MEALS_ID,
            "Horarios de comida",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Avisos en tus horarios recomendados de comida según tu objetivo"
        }

        val restChannel = NotificationChannel(
            CHANNEL_REST_ID,
            "Descanso entre series",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Aviso cuando termina tu temporizador de descanso"
            enableVibration(true)
        }

        manager.createNotificationChannel(weightChannel)
        manager.createNotificationChannel(mealsChannel)
        manager.createNotificationChannel(restChannel)
    }

    fun showRestFinishedNotification(context: Context) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_TARGET_ROUTE, HiperGymRoutes.ACTIVE_WORKOUT)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            REST_NOTIFICATION_ID,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_REST_ID)
            .setSmallIcon(R.drawable.ic_stat_hipergym)
            .setColor(BRAND_ACCENT_ARGB)
            .setContentTitle("¡Descanso terminado!")
            .setContentText("Toca tu siguiente serie. Mantén buena técnica y control.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(REST_NOTIFICATION_ID, notification)
        }
    }

    fun cancelRestFinishedNotification(context: Context) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(REST_NOTIFICATION_ID)
        }
    }

    fun showWeeklyWeightNotification(context: Context, goal: TrainingGoal) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_ROUTE, HiperGymRoutes.PROGRESS)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            WEIGHT_NOTIFICATION_ID,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bodyText = when (goal) {
            TrainingGoal.MUSCLE_GAIN ->
                "Registra tu peso semanal en HiperGym para verificar tu subida controlada de masa."
            TrainingGoal.DEFINITION ->
                "Toca anotar tu peso de esta semana para controlar tu definición sin perder fuerza."
            TrainingGoal.WEIGHT_LOSS ->
                "Registra tu peso de esta semana y observa cómo baja tu curva de progreso."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_WEIGHT_ID)
            .setSmallIcon(R.drawable.ic_stat_hipergym)
            .setColor(BRAND_ACCENT_ARGB)
            .setContentTitle("¡Hora de tu pesaje semanal!")
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(WEIGHT_NOTIFICATION_ID, notification)
        }
    }

    fun showMealTimingNotification(
        context: Context,
        slotIndex: Int,
        mealName: String,
        timeWindow: String,
        foodSuggestion: String
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val notificationId = MEAL_NOTIFICATION_BASE_ID + slotIndex
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_ROUTE, HiperGymRoutes.NUTRITION)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bodyText = if (foodSuggestion.isNotBlank()) {
            "Horario ($timeWindow). Opciones: $foodSuggestion"
        } else {
            "Toca tu comida en el horario recomendado ($timeWindow)."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_MEALS_ID)
            .setSmallIcon(R.drawable.ic_stat_hipergym)
            .setColor(BRAND_ACCENT_ARGB)
            .setContentTitle("Hora de comer: $mealName")
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }
}
