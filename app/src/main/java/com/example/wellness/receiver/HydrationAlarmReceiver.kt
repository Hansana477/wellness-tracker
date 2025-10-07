package com.example.wellness.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.wellness.service.HydrationNotificationService
import com.example.wellness.data.HydrationSettings
import com.google.gson.Gson

class HydrationAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "com.example.wellness.HYDRATION_REMINDER") {
            // Get current hydration settings and intake
            val prefs = context.getSharedPreferences("hydration_prefs", Context.MODE_PRIVATE)
            val settingsJson = prefs.getString("hydration_settings", null)
            val currentIntake = prefs.getInt("today_intake", 0)
            
            val settings = if (settingsJson != null) {
                try {
                    Gson().fromJson(settingsJson, HydrationSettings::class.java)
                } catch (e: Exception) {
                    HydrationSettings() // Default settings
                }
            } else {
                HydrationSettings() // Default settings
            }
            
            // Only show notification if reminders are enabled
            if (settings.reminderEnabled) {
                val notificationService = HydrationNotificationService(context)
                notificationService.showHydrationReminder(currentIntake, settings.dailyGoal)
            }
        }
    }
}
