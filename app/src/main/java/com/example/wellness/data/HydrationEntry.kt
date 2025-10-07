package com.example.wellness.data

import java.io.Serializable

data class HydrationEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val amount: Int, // Amount in milliliters
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = ""
) : Serializable

data class HydrationSettings(
    val dailyGoal: Int = 2000, // Daily goal in milliliters (default 2L)
    val reminderEnabled: Boolean = true,
    val reminderMode: String = "times", // "times" or "interval"
    val reminderTimes: List<String> = listOf("09:00", "12:00", "15:00", "18:00"), // Specific reminder times
    val reminderInterval: Int = 120, // Interval in minutes (default 2 hours) - used only if mode is "interval"
    val startTime: String = "08:00", // When to start reminders (24-hour format) - used only if mode is "interval"
    val endTime: String = "22:00", // When to stop reminders (24-hour format) - used only if mode is "interval"
    val glassSize: Int = 250, // Default glass size in milliliters
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true
) : Serializable {
    
    fun getDailyGoalInGlasses(): Int {
        return dailyGoal / glassSize
    }
    
    fun getProgressPercentage(currentIntake: Int): Float {
        return if (dailyGoal > 0) {
            (currentIntake.toFloat() / dailyGoal.toFloat() * 100f).coerceAtMost(100f)
        } else {
            0f
        }
    }
}
