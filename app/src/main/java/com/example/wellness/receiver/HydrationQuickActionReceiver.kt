package com.example.wellness.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.wellness.data.HydrationEntry
import com.example.wellness.utils.HydrationDataManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HydrationQuickActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "com.example.wellness.QUICK_ADD_WATER") {
            val amount = intent.getIntExtra("amount", 250)
            
            // Add water intake directly
            val dataManager = HydrationDataManager(context)
            dataManager.addWaterIntake(amount)
            
            // Show confirmation toast
            Toast.makeText(context, "Added ${amount}ml of water!", Toast.LENGTH_SHORT).show()
            
            // Update notification to show new progress
            val notificationService = com.example.wellness.service.HydrationNotificationService(context)
            val currentIntake = dataManager.getTodayIntake()
            val dailyGoal = dataManager.getDailyGoal()
            notificationService.showHydrationReminder(currentIntake, dailyGoal)
        }
    }
}
