package com.example.wellness.data

import java.io.Serializable

data class MoodEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val moodRating: Int, // 1-5 scale (1 = very sad, 5 = very happy)
    val note: String = "",
    val tags: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis(),
    val energyLevel: Int = 3, // 1-5 scale (1 = very low, 5 = very high)
    val stressLevel: Int = 3, // 1-5 scale (1 = very low, 5 = very high)
    val activities: List<String> = emptyList() // Activities done that day
) : Serializable {
    
    fun getMoodEmoji(): String {
        return when (moodRating) {
            1 -> "😢" // Very Sad
            2 -> "😔" // Sad
            3 -> "😐" // Neutral
            4 -> "😊" // Happy
            5 -> "😄" // Very Happy
            else -> "😐"
        }
    }
    
    fun getMoodDescription(): String {
        return when (moodRating) {
            1 -> "Very Sad"
            2 -> "Sad"
            3 -> "Neutral"
            4 -> "Happy"
            5 -> "Very Happy"
            else -> "Unknown"
        }
    }
    
    fun getEnergyDescription(): String {
        return when (energyLevel) {
            1 -> "Very Low"
            2 -> "Low"
            3 -> "Medium"
            4 -> "High"
            5 -> "Very High"
            else -> "Unknown"
        }
    }
    
    fun getStressDescription(): String {
        return when (stressLevel) {
            1 -> "Very Low"
            2 -> "Low"
            3 -> "Medium"
            4 -> "High"
            5 -> "Very High"
            else -> "Unknown"
        }
    }
}
