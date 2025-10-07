package com.example.wellness.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.wellness.service.HydrationNotificationService
import com.example.wellness.data.HydrationSettings
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HydrationReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            // Get hydration settings and current intake
            val prefs = applicationContext.getSharedPreferences("hydration_prefs", Context.MODE_PRIVATE)
            val settingsJson = prefs.getString("hydration_settings", null)
            val currentIntake = prefs.getInt("today_intake", 0)
            
            val settings = if (settingsJson != null) {
                try {
                    Gson().fromJson(settingsJson, HydrationSettings::class.java)
                } catch (e: Exception) {
                    HydrationSettings()
                }
            } else {
                HydrationSettings()
            }
            
            // Only show notification if reminders are enabled
            if (settings.reminderEnabled) {
                val notificationService = HydrationNotificationService(applicationContext)
                notificationService.showHydrationReminder(currentIntake, settings.dailyGoal)
            }
            
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
