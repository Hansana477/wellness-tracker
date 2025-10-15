package com.example.wellness.data

import java.io.Serializable

data class MoodEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val moodRating: Int,
    val note: String = "",
    val tags: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis(),
    val energyLevel: Int = 3,
    val stressLevel: Int = 3,
    val activities: List<String> = emptyList()
) : Serializable {
    
    fun getMoodEmoji(): String {
        return when (moodRating) {
            1 -> "😢"
            2 -> "😔"
            3 -> "😐"
            4 -> "😊"
            5 -> "😄"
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
