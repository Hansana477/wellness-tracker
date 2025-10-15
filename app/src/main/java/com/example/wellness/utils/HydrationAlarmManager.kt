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

        cancelAllReminders()
        scheduleIntervalBasedReminders(settings)
    }

    private fun scheduleIntervalBasedReminders(settings: HydrationSettings) {
        val intervalMinutes = settings.reminderInterval
        

        val nextReminderTime = System.currentTimeMillis() + (intervalMinutes * 60 * 1000L)
        scheduleSingleReminder(nextReminderTime, 0, "interval")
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


    fun scheduleNextReminder(settings: HydrationSettings) {

        val intervalMillis = settings.reminderInterval * 60 * 1000L
        val nextReminderTime = System.currentTimeMillis() + intervalMillis
        
        scheduleSingleReminder(nextReminderTime, 999, "interval")
    }
}
