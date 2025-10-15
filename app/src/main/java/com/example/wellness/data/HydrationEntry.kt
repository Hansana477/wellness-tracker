package com.example.wellness.data

import java.io.Serializable

data class HydrationEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val amount: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = ""
) : Serializable

data class HydrationSettings(
    val dailyGoal: Int = 2000,
    val reminderMode: String = "times",
    val reminderTimes: List<String> = listOf("09:00", "12:00", "15:00", "18:00"),
    val reminderInterval: Int = 120,
    val startTime: String = "08:00",
    val endTime: String = "22:00",
    val glassSize: Int = 250,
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
