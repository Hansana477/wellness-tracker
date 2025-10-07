package com.example.wellness.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.wellness.ui.main.MainActivity
import com.example.wellness.R

class HydrationNotificationService(private val context: Context) {

    companion object {
        private const val CHANNEL_ID = "hydration_reminder_channel"
        private const val CHANNEL_NAME = "Hydration Reminders"
        private const val CHANNEL_DESCRIPTION = "Notifications for water intake reminders"
        private const val NOTIFICATION_ID = 1001
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                enableLights(true)
            }

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showHydrationReminder(currentIntake: Int = 0, dailyGoal: Int = 2000) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigate_to", "hydration")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val progressPercentage = if (dailyGoal > 0) {
            (currentIntake.toFloat() / dailyGoal.toFloat() * 100f).toInt()
        } else {
            0
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_hydration)
            .setContentTitle("💧 Time to Hydrate!")
            .setContentText("You've had ${currentIntake}ml today. Goal: ${dailyGoal}ml (${progressPercentage}%)")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Stay hydrated! Remember to drink water regularly throughout the day. " +
                        "Your current progress: ${currentIntake}ml / ${dailyGoal}ml"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 300, 200, 300))
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        with(NotificationManagerCompat.from(context)) {
            notify(NOTIFICATION_ID, notification)
        }
    }

    fun showGoalAchievedNotification() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigate_to", "hydration")
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_hydration)
            .setContentTitle("🎉 Hydration Goal Achieved!")
            .setContentText("Great job! You've reached your daily water intake goal.")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Congratulations! You've successfully reached your daily hydration goal. " +
                        "Keep up the great work staying hydrated!"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()

        with(NotificationManagerCompat.from(context)) {
            notify(NOTIFICATION_ID + 1, notification)
        }
    }
}
