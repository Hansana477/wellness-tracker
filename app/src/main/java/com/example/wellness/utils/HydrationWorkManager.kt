package com.example.wellness.utils

import android.content.Context
import androidx.work.*
import com.example.wellness.data.HydrationSettings
import com.example.wellness.worker.HydrationReminderWorker
import java.util.*
import java.util.concurrent.TimeUnit

class HydrationWorkManager(private val context: Context) {

    private val workManager = WorkManager.getInstance(context)

    fun scheduleHydrationReminders(settings: HydrationSettings) {
        // Cancel existing reminders first
        cancelAllReminders()
        
        if (!settings.reminderEnabled) return

        when (settings.reminderMode) {
            "times" -> scheduleTimeBasedReminders(settings.reminderTimes)
            "interval" -> scheduleIntervalBasedReminders(settings)
            else -> scheduleTimeBasedReminders(settings.reminderTimes)
        }
    }

    private fun scheduleTimeBasedReminders(reminderTimes: List<String>) {
        val calendar = Calendar.getInstance()
        val currentTime = Calendar.getInstance()

        reminderTimes.forEachIndexed { index, timeString ->
            val time = parseTime(timeString)
            
            // Set the time for today
            calendar.set(Calendar.HOUR_OF_DAY, time.first)
            calendar.set(Calendar.MINUTE, time.second)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)

            // If time has passed today, schedule for tomorrow
            if (calendar.timeInMillis <= currentTime.timeInMillis) {
                calendar.add(Calendar.DAY_OF_MONTH, 1)
            }

            scheduleSingleReminder(calendar.timeInMillis, index, timeString)
        }
    }

    private fun scheduleIntervalBasedReminders(settings: HydrationSettings) {
        val startTime = parseTime(settings.startTime)
        val endTime = parseTime(settings.endTime)
        val intervalMinutes = settings.reminderInterval

        val calendar = Calendar.getInstance()
        val currentTime = Calendar.getInstance()
        
        // Set start time for today
        calendar.set(Calendar.HOUR_OF_DAY, startTime.first)
        calendar.set(Calendar.MINUTE, startTime.second)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)

        // If start time has passed today, schedule for tomorrow
        if (calendar.timeInMillis <= currentTime.timeInMillis) {
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        var reminderCount = 0
        val maxReminders = 50

        // Schedule reminders between start and end time
        while (calendar.timeInMillis <= getEndTimeForDay(calendar, endTime) && reminderCount < maxReminders) {
            scheduleSingleReminder(calendar.timeInMillis, reminderCount, "interval")
            
            // Move to next reminder time
            calendar.add(Calendar.MINUTE, intervalMinutes)
            reminderCount++
        }
    }

    private fun scheduleSingleReminder(timeInMillis: Long, reminderId: Int, timeString: String) {
        val delayMillis = timeInMillis - System.currentTimeMillis()
        
        if (delayMillis > 0) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .setRequiresBatteryNotLow(true)
                .build()

            val reminderWork = OneTimeWorkRequestBuilder<HydrationReminderWorker>()
                .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
                .setConstraints(constraints)
                .addTag("hydration_reminder_$reminderId")
                .addTag("hydration_reminder")
                .build()

            workManager.enqueue(reminderWork)
        }
    }

    fun cancelAllReminders() {
        workManager.cancelAllWorkByTag("hydration_reminder")
    }

    fun scheduleNextReminder(settings: HydrationSettings) {
        val intervalMillis = settings.reminderInterval * 60 * 1000L
        
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .setRequiresBatteryNotLow(true)
            .build()

        val reminderWork = OneTimeWorkRequestBuilder<HydrationReminderWorker>()
            .setInitialDelay(intervalMillis, TimeUnit.MILLISECONDS)
            .setConstraints(constraints)
            .addTag("hydration_reminder_next")
            .addTag("hydration_reminder")
            .build()

        workManager.enqueue(reminderWork)
    }

    private fun parseTime(timeString: String): Pair<Int, Int> {
        val parts = timeString.split(":")
        return Pair(parts[0].toInt(), parts[1].toInt())
    }

    private fun getEndTimeForDay(calendar: Calendar, endTime: Pair<Int, Int>): Long {
        val endCalendar = calendar.clone() as Calendar
        endCalendar.set(Calendar.HOUR_OF_DAY, endTime.first)
        endCalendar.set(Calendar.MINUTE, endTime.second)
        endCalendar.set(Calendar.SECOND, 59)
        endCalendar.set(Calendar.MILLISECOND, 999)
        return endCalendar.timeInMillis
    }
}
