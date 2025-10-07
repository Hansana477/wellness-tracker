package com.example.wellness.ui.settings

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.wellness.R

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val prefs: SharedPreferences = context.getSharedPreferences("wellness_settings", Context.MODE_PRIVATE)

    // Notification settings
    private val _notificationsEnabled = MutableLiveData<Boolean>()
    val notificationsEnabled: LiveData<Boolean> = _notificationsEnabled

    private val _hydrationRemindersEnabled = MutableLiveData<Boolean>()
    val hydrationRemindersEnabled: LiveData<Boolean> = _hydrationRemindersEnabled

    private val _reminderFrequency = MutableLiveData<String>()
    val reminderFrequency: LiveData<String> = _reminderFrequency

    // Goal settings
    private val _waterGoal = MutableLiveData<String>()
    val waterGoal: LiveData<String> = _waterGoal

    private val _units = MutableLiveData<String>()
    val units: LiveData<String> = _units

    // Appearance settings
    private val _theme = MutableLiveData<String>()
    val theme: LiveData<String> = _theme

    // App info
    private val _appVersion = MutableLiveData<String>()
    val appVersion: LiveData<String> = _appVersion

    init {
        loadSettings()
        _appVersion.value = getAppVersion()
    }

    private fun loadSettings() {
        // Load notification settings
        _notificationsEnabled.value = prefs.getBoolean("notifications_enabled", true)
        _hydrationRemindersEnabled.value = prefs.getBoolean("hydration_reminders_enabled", true)
        _reminderFrequency.value = prefs.getString("reminder_frequency", context.getString(R.string.every_2_hours)) ?: context.getString(R.string.every_2_hours)

        // Load goal settings
        _waterGoal.value = prefs.getString("water_goal", "8 glasses") ?: "8 glasses"
        _units.value = prefs.getString("units", context.getString(R.string.metric)) ?: context.getString(R.string.metric)

        // Load appearance settings
        _theme.value = prefs.getString("theme", context.getString(R.string.system_theme)) ?: context.getString(R.string.system_theme)
    }

    fun updateNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("notifications_enabled", enabled).apply()
        _notificationsEnabled.value = enabled
    }

    fun updateHydrationRemindersEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("hydration_reminders_enabled", enabled).apply()
        _hydrationRemindersEnabled.value = enabled
    }

    fun updateReminderFrequency(frequency: String) {
        prefs.edit().putString("reminder_frequency", frequency).apply()
        _reminderFrequency.value = frequency
    }

    fun updateWaterGoal(goal: String) {
        prefs.edit().putString("water_goal", goal).apply()
        _waterGoal.value = goal
    }

    fun updateUnits(units: String) {
        prefs.edit().putString("units", units).apply()
        _units.value = units
    }

    fun updateTheme(theme: String) {
        prefs.edit().putString("theme", theme).apply()
        _theme.value = theme
    }

    private fun getAppVersion(): String {
        return try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            packageInfo.versionName ?: "1.0.0"
        } catch (e: Exception) {
            "1.0.0"
        }
    }

    fun clearAllData() {
        // Clear all SharedPreferences
        prefs.edit().clear().apply()
        
        // Reset to default values
        loadSettings()
    }

    fun exportData(): String {
        // Create a simple JSON-like export of settings
        val settings = """
            {
                "notifications_enabled": ${_notificationsEnabled.value},
                "hydration_reminders_enabled": ${_hydrationRemindersEnabled.value},
                "reminder_frequency": "${_reminderFrequency.value}",
                "water_goal": "${_waterGoal.value}",
                "units": "${_units.value}",
                "theme": "${_theme.value}",
                "export_date": "${System.currentTimeMillis()}"
            }
        """.trimIndent()
        
        return settings
    }
}