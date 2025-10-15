package com.example.wellness.ui.hydration

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.wellness.data.HydrationEntry
import com.example.wellness.data.HydrationSettings
import com.example.wellness.utils.HydrationReminderManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class HydrationViewModel(application: Application) : AndroidViewModel(application) {

    private val gson = Gson()
    private val hydrationEntries = mutableListOf<HydrationEntry>()
    // Use AlarmManager by default, but can be changed to WorkManager
    private val reminderManager = HydrationReminderManager.withAlarmManager(application)
    
    private val _hydrationEntries = MutableLiveData<List<HydrationEntry>>()
    val hydrationEntriesLiveData: LiveData<List<HydrationEntry>> = _hydrationEntries
    
    private val _todayIntake = MutableLiveData<Int>()
    val todayIntakeLiveData: LiveData<Int> = _todayIntake
    
    private val _hydrationSettings = MutableLiveData<HydrationSettings>()
    val hydrationSettingsLiveData: LiveData<HydrationSettings> = _hydrationSettings
    
    private val _progressPercentage = MutableLiveData<Float>()
    val progressPercentageLiveData: LiveData<Float> = _progressPercentage
    
    private val _remainingAmount = MutableLiveData<Int>()
    val remainingAmountLiveData: LiveData<Int> = _remainingAmount

    init {
        loadHydrationData()
        updateTodayIntake()
    }

    fun addWaterIntake(amount: Int, note: String = "") {
        val entry = HydrationEntry(
            amount = amount,
            note = note
        )
        
        hydrationEntries.add(entry)
        hydrationEntries.sortByDescending { it.timestamp }
        saveHydrationData()
        updateTodayIntake()
        checkGoalAchievement()
        
        // Notify observers that entries have been updated
        _hydrationEntries.value = hydrationEntries.toList()
    }

    fun removeWaterIntake(entry: HydrationEntry) {
        hydrationEntries.remove(entry)
        saveHydrationData()
        updateTodayIntake()
        
        // Notify observers that entries have been updated
        _hydrationEntries.value = hydrationEntries.toList()
    }

    fun updateHydrationSettings(settings: HydrationSettings) {
        _hydrationSettings.value = settings
        saveSettings(settings)
        
        // Reschedule reminders with new settings
        reminderManager.scheduleHydrationReminders(settings)
    }
    
    fun deleteHydrationEntry(entry: HydrationEntry) {
        removeWaterIntake(entry)
    }

    private fun updateTodayIntake() {
        val today = getTodayDate()
        val todayIntake = hydrationEntries
            .filter { isSameDay(Date(it.timestamp), today) }
            .sumOf { it.amount }
        
        _todayIntake.value = todayIntake
        
        val settings = _hydrationSettings.value ?: HydrationSettings()
        _progressPercentage.value = settings.getProgressPercentage(todayIntake)
        _remainingAmount.value = maxOf(0, settings.dailyGoal - todayIntake)
    }

    private fun checkGoalAchievement() {
        val todayIntake = _todayIntake.value ?: 0
        val dailyGoal = _hydrationSettings.value?.dailyGoal ?: 2000
        
        if (todayIntake >= dailyGoal) {
            // Show goal achieved notification
            val notificationService = com.example.wellness.service.HydrationNotificationService(getApplication())
            notificationService.showGoalAchievedNotification()
        }
    }

    private fun isSameDay(date1: Date, date2: Date): Boolean {
        val cal1 = Calendar.getInstance().apply { time = date1 }
        val cal2 = Calendar.getInstance().apply { time = date2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    private fun getTodayDate(): Date {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.time
    }

    fun getTodayEntries(): List<HydrationEntry> {
        val today = getTodayDate()
        return hydrationEntries
            .filter { isSameDay(Date(it.timestamp), today) }
            .sortedByDescending { it.timestamp }
    }

    fun getWeeklyIntake(): List<Pair<String, Int>> {
        val calendar = Calendar.getInstance()
        val weeklyData = mutableListOf<Pair<String, Int>>()
        val dateFormat = SimpleDateFormat("EEE", Locale.getDefault())
        
        // Get last 7 days
        for (i in 6 downTo 0) {
            calendar.add(Calendar.DAY_OF_MONTH, -i)
            val dayDate = calendar.time
            
            val dayIntake = hydrationEntries
                .filter { isSameDay(Date(it.timestamp), dayDate) }
                .sumOf { it.amount }
            
            weeklyData.add(Pair(dateFormat.format(dayDate), dayIntake))
            calendar.add(Calendar.DAY_OF_MONTH, i) // Reset calendar
        }
        
        return weeklyData
    }

    fun getHydrationStats(): Map<String, Any> {
        val stats = mutableMapOf<String, Any>()
        
        if (hydrationEntries.isNotEmpty()) {
            val todayIntake = _todayIntake.value ?: 0
            val dailyGoal = _hydrationSettings.value?.dailyGoal ?: 2000
            val weeklyData = getWeeklyIntake()
            
            stats["todayIntake"] = todayIntake
            stats["dailyGoal"] = dailyGoal
            stats["progressPercentage"] = _progressPercentage.value ?: 0f
            stats["remainingAmount"] = _remainingAmount.value ?: dailyGoal
            stats["weeklyData"] = weeklyData
            stats["averageDailyIntake"] = weeklyData.map { it.second }.average()
            stats["goalAchieved"] = todayIntake >= dailyGoal
        }
        
        return stats
    }

    private fun saveHydrationData() {
        val prefs = getApplication<Application>().getSharedPreferences("hydration_prefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        
        val entriesJson = gson.toJson(hydrationEntries)
        editor.putString("hydration_entries", entriesJson)
        
        val todayIntake = _todayIntake.value ?: 0
        editor.putInt("today_intake", todayIntake)
        
        editor.apply()
    }

    private fun loadHydrationData() {
        val prefs = getApplication<Application>().getSharedPreferences("hydration_prefs", Context.MODE_PRIVATE)
        
        // Load hydration entries
        val entriesJson = prefs.getString("hydration_entries", null)
        if (entriesJson != null) {
            try {
                val type = object : TypeToken<List<HydrationEntry>>() {}.type
                val loadedEntries: List<HydrationEntry> = gson.fromJson(entriesJson, type)
                hydrationEntries.clear()
                hydrationEntries.addAll(loadedEntries)
                hydrationEntries.sortByDescending { it.timestamp }
            } catch (e: Exception) {
                hydrationEntries.clear()
            }
        }
        
        // Load settings
        val settingsJson = prefs.getString("hydration_settings", null)
        val settings = if (settingsJson != null) {
            try {
                gson.fromJson(settingsJson, HydrationSettings::class.java)
            } catch (e: Exception) {
                HydrationSettings()
            }
        } else {
            HydrationSettings()
        }
        
        _hydrationSettings.value = settings
        _hydrationEntries.value = hydrationEntries.toList()
        
        // Schedule reminders
        reminderManager.scheduleHydrationReminders(settings)
    }

    private fun saveSettings(settings: HydrationSettings) {
        val prefs = getApplication<Application>().getSharedPreferences("hydration_prefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val settingsJson = gson.toJson(settings)
        editor.putString("hydration_settings", settingsJson)
        editor.apply()
    }
}