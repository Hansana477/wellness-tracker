package com.example.wellness.utils

import android.content.Context
import com.example.wellness.data.HydrationEntry
import com.example.wellness.data.HydrationSettings
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class HydrationDataManager(private val context: Context) {
    
    private val gson = Gson()
    private val prefs = context.getSharedPreferences("hydration_prefs", Context.MODE_PRIVATE)
    
    fun addWaterIntake(amount: Int, note: String = "") {
        val entry = HydrationEntry(
            amount = amount,
            note = note
        )
        
        val entries = getHydrationEntries().toMutableList()
        entries.add(entry)
        entries.sortByDescending { it.timestamp }
        
        saveHydrationEntries(entries)
    }
    
    fun getTodayIntake(): Int {
        val today = getTodayDate()
        return getHydrationEntries()
            .filter { isSameDay(Date(it.timestamp), today) }
            .sumOf { it.amount }
    }
    
    fun getDailyGoal(): Int {
        val settings = getHydrationSettings()
        return settings.dailyGoal
    }
    
    fun getHydrationEntries(): List<HydrationEntry> {
        val entriesJson = prefs.getString("hydration_entries", null)
        return if (entriesJson != null) {
            try {
                val type = object : TypeToken<List<HydrationEntry>>() {}.type
                gson.fromJson(entriesJson, type)
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }
    
    fun getHydrationSettings(): HydrationSettings {
        val settingsJson = prefs.getString("hydration_settings", null)
        return if (settingsJson != null) {
            try {
                gson.fromJson(settingsJson, HydrationSettings::class.java)
            } catch (e: Exception) {
                HydrationSettings()
            }
        } else {
            HydrationSettings()
        }
    }
    
    private fun saveHydrationEntries(entries: List<HydrationEntry>) {
        val editor = prefs.edit()
        val entriesJson = gson.toJson(entries)
        editor.putString("hydration_entries", entriesJson)
        
        // Update today's intake
        val todayIntake = getTodayIntake()
        editor.putInt("today_intake", todayIntake)
        
        editor.apply()
    }
    
    private fun getTodayDate(): Date {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.time
    }
    
    private fun isSameDay(date1: Date, date2: Date): Boolean {
        val calendar1 = Calendar.getInstance()
        val calendar2 = Calendar.getInstance()
        calendar1.time = date1
        calendar2.time = date2
        
        return calendar1.get(Calendar.YEAR) == calendar2.get(Calendar.YEAR) &&
                calendar1.get(Calendar.DAY_OF_YEAR) == calendar2.get(Calendar.DAY_OF_YEAR)
    }
}
