package com.example.wellness.utils

import android.content.Context
import com.example.wellness.data.HydrationSettings


class HydrationReminderManager(private val context: Context) {
    
    private val alarmManager = HydrationAlarmManager(context)
    
    fun scheduleHydrationReminders(settings: HydrationSettings) {
        alarmManager.scheduleHydrationReminders(settings)
    }
    
    fun cancelAllReminders() {
        alarmManager.cancelAllReminders()
    }
    
    fun scheduleNextReminder(settings: HydrationSettings) {
        alarmManager.scheduleNextReminder(settings)
    }
    
    companion object {

        fun withAlarmManager(context: Context): HydrationReminderManager {
            return HydrationReminderManager(context)
        }
    }
}
