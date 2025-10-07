package com.example.wellness.utils

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.wellness.receiver.HydrationAlarmReceiver
import com.example.wellness.data.HydrationSettings
import java.util.*

class HydrationAlarmManager(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleHydrationReminders(settings: HydrationSettings) {
        // Cancel existing reminders first
        cancelAllReminders()
        
        if (!settings.reminderEnabled) return

        when (settings.reminderMode) {
            "times" -> scheduleTimeBasedReminders(settings.reminderTimes)
            "interval" -> scheduleIntervalBasedReminders(settings)
            else -> scheduleTimeBasedReminders(settings.reminderTimes) // Default to time-based
        }
    }

    private fun scheduleTimeBasedReminders(reminderTimes: List<String>) {
        val calendar = Calendar.getInstance()
        val currentTime = Calendar.getInstance()
        var reminderId = 0

        // Schedule reminders for each specified time
        for (timeString in reminderTimes) {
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

            scheduleSingleReminder(calendar.timeInMillis, reminderId, timeString)
            reminderId++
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
        val maxReminders = 50 // Safety limit to prevent infinite scheduling

        // Schedule reminders between start and end time
        while (calendar.timeInMillis <= getEndTimeForDay(calendar, endTime) && reminderCount < maxReminders) {
            scheduleSingleReminder(calendar.timeInMillis, reminderCount, "interval")
            
            // Move to next reminder time
            calendar.add(Calendar.MINUTE, intervalMinutes)
            reminderCount++
        }
    }

    private fun scheduleSingleReminder(timeInMillis: Long, reminderId: Int, timeString: String) {
        val intent = Intent(context, HydrationAlarmReceiver::class.java).apply {
            action = "com.example.wellness.HYDRATION_REMINDER"
            putExtra("reminder_id", reminderId)
            putExtra("time_string", timeString)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminderId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Use setExactAndAllowWhileIdle for better reliability
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                timeInMillis,
                pendingIntent
            )
        }
    }

    fun cancelAllReminders() {
        // Cancel all possible reminder IDs (0-49)
        for (i in 0..49) {
            val intent = Intent(context, HydrationAlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                i,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
        }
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

    fun scheduleNextReminder(settings: HydrationSettings) {
        val intervalMillis = settings.reminderInterval * 60 * 1000L
        val nextReminderTime = System.currentTimeMillis() + intervalMillis
        
        val intent = Intent(context, HydrationAlarmReceiver::class.java).apply {
            action = "com.example.wellness.HYDRATION_REMINDER"
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            999, // Use a different ID for single reminders
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                nextReminderTime,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                nextReminderTime,
                pendingIntent
            )
        }
    }
}
