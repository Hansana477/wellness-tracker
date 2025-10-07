package com.example.wellness.utils

import android.content.Context
import com.example.wellness.data.HydrationSettings

/**
 * Hybrid reminder manager that can use either AlarmManager or WorkManager
 * based on the specified preference
 */
class HydrationReminderManager(
    private val context: Context,
    private val useWorkManager: Boolean = false // Set to true to use WorkManager instead of AlarmManager
) {
    
    private val alarmManager = HydrationAlarmManager(context)
    private val workManager = HydrationWorkManager(context)
    
    fun scheduleHydrationReminders(settings: HydrationSettings) {
        if (useWorkManager) {
            workManager.scheduleHydrationReminders(settings)
        } else {
            alarmManager.scheduleHydrationReminders(settings)
        }
    }
    
    fun cancelAllReminders() {
        if (useWorkManager) {
            workManager.cancelAllReminders()
        } else {
            alarmManager.cancelAllReminders()
        }
    }
    
    fun scheduleNextReminder(settings: HydrationSettings) {
        if (useWorkManager) {
            workManager.scheduleNextReminder(settings)
        } else {
            alarmManager.scheduleNextReminder(settings)
        }
    }
    
    companion object {
        // Factory method to create with WorkManager
        fun withWorkManager(context: Context): HydrationReminderManager {
            return HydrationReminderManager(context, useWorkManager = true)
        }
        
        // Factory method to create with AlarmManager (default)
        fun withAlarmManager(context: Context): HydrationReminderManager {
            return HydrationReminderManager(context, useWorkManager = false)
        }
    }
}
