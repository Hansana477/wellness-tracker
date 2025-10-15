package com.example.wellness.ui.mood

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.wellness.data.MoodEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class MoodViewModel(application: Application) : AndroidViewModel(application) {

    private val gson = Gson()
    private val moodEntries = mutableListOf<MoodEntry>()
    
    private val _moodEntries = MutableLiveData<List<MoodEntry>>()
    val moodEntriesLiveData: LiveData<List<MoodEntry>> = _moodEntries
    
    private val _currentMood = MutableLiveData<MoodEntry?>()
    val currentMoodLiveData: LiveData<MoodEntry?> = _currentMood
    
    private val _averageMood = MutableLiveData<Float>()
    val averageMoodLiveData: LiveData<Float> = _averageMood
    
    private val _moodStreak = MutableLiveData<Int>()
    val moodStreakLiveData: LiveData<Int> = _moodStreak

    init {
        loadMoodEntries()
        updateCurrentMood()
        calculateAverageMood()
        calculateMoodStreak()
    }

    fun addMoodEntry(moodEntry: MoodEntry) {
        // Check if there's already an entry for today
        val today = getTodayDate()
        val existingEntryIndex = moodEntries.indexOfFirst { 
            isSameDay(Date(it.timestamp), today) 
        }
        
        if (existingEntryIndex >= 0) {
            // Replace existing entry for today
            moodEntries[existingEntryIndex] = moodEntry
        } else {
            // Add new entry
            moodEntries.add(moodEntry)
        }
        
        // Sort by timestamp (newest first)
        moodEntries.sortByDescending { it.timestamp }
        
        saveMoodEntries()
        updateCurrentMood()
        calculateAverageMood()
        calculateMoodStreak()
        _moodEntries.value = moodEntries.toList()
    }

    fun getMoodEntries(): List<MoodEntry> = moodEntries.toList()
    
    fun deleteMoodEntry(moodEntry: MoodEntry) {
        moodEntries.removeAll { 
            it.timestamp == moodEntry.timestamp && 
            it.moodRating == moodEntry.moodRating &&
            it.energyLevel == moodEntry.energyLevel &&
            it.stressLevel == moodEntry.stressLevel
        }
        
        saveMoodEntries()
        updateCurrentMood()
        calculateAverageMood()
        calculateMoodStreak()
        _moodEntries.value = moodEntries.toList()
    }

    private fun updateCurrentMood() {
        val today = getTodayDate()
        val todayMood = moodEntries.find { 
            isSameDay(Date(it.timestamp), today) 
        }
        _currentMood.value = todayMood
    }

    private fun calculateAverageMood() {
        if (moodEntries.isEmpty()) {
            _averageMood.value = 0f
            return
        }
        
        val average = moodEntries.map { it.moodRating }.average().toFloat()
        _averageMood.value = average
    }

    private fun calculateMoodStreak() {
        if (moodEntries.isEmpty()) {
            _moodStreak.value = 0
            return
        }
        
        val sortedEntries = moodEntries.sortedByDescending { it.timestamp }
        var streak = 0
        var currentDate = Calendar.getInstance()
        
        for (entry in sortedEntries) {
            val entryDate = Calendar.getInstance().apply { 
                timeInMillis = entry.timestamp 
            }
            
            if (isSameDay(currentDate.time, entryDate.time)) {
                streak++
                currentDate.add(Calendar.DAY_OF_MONTH, -1)
            } else if (getDaysDifference(currentDate.time, entryDate.time) == 1) {
                streak++
                currentDate = entryDate
            } else {
                break
            }
        }
        
        _moodStreak.value = streak
    }

    private fun isSameDay(date1: Date, date2: Date): Boolean {
        val cal1 = Calendar.getInstance().apply { time = date1 }
        val cal2 = Calendar.getInstance().apply { time = date2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun getDaysDifference(date1: Date, date2: Date): Int {
        val cal1 = Calendar.getInstance().apply { time = date1 }
        val cal2 = Calendar.getInstance().apply { time = date2 }
        val diffInMillis = cal1.timeInMillis - cal2.timeInMillis
        return (diffInMillis / (24 * 60 * 60 * 1000)).toInt()
    }

    private fun getTodayDate(): Date {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.time
    }

    private fun saveMoodEntries() {
        val prefs = getApplication<Application>().getSharedPreferences("mood_prefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val moodEntriesJson = gson.toJson(moodEntries)
        editor.putString("mood_entries", moodEntriesJson)
        editor.apply()
    }

    private fun loadMoodEntries() {
        val prefs = getApplication<Application>().getSharedPreferences("mood_prefs", Context.MODE_PRIVATE)
        val moodEntriesJson = prefs.getString("mood_entries", null)
        
        if (moodEntriesJson != null) {
            try {
                val type = object : TypeToken<List<MoodEntry>>() {}.type
                val loadedEntries: List<MoodEntry> = gson.fromJson(moodEntriesJson, type)
                moodEntries.clear()
                moodEntries.addAll(loadedEntries)
                moodEntries.sortByDescending { it.timestamp }
            } catch (e: Exception) {
                // Handle corrupted data
                moodEntries.clear()
            }
        }
        
        _moodEntries.value = moodEntries.toList()
    }

    fun getMoodStats(): Map<String, Any> {
        val stats = mutableMapOf<String, Any>()
        
        if (moodEntries.isNotEmpty()) {
            stats["totalEntries"] = moodEntries.size
            stats["averageMood"] = moodEntries.map { it.moodRating }.average()
            stats["averageEnergy"] = moodEntries.map { it.energyLevel }.average()
            stats["averageStress"] = moodEntries.map { it.stressLevel }.average()
            stats["currentStreak"] = _moodStreak.value ?: 0
            
            // Most common mood
            val moodCounts = moodEntries.groupingBy { it.moodRating }.eachCount()
            stats["mostCommonMood"] = moodCounts.maxByOrNull { it.value }?.key ?: 3
            
            // Mood distribution
            val moodDistribution = (1..5).associateWith { rating ->
                moodEntries.count { it.moodRating == rating }
            }
            stats["moodDistribution"] = moodDistribution
        }
        
        return stats
    }
}