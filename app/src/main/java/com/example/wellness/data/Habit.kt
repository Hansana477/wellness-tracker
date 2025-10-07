package com.example.wellness.data

import java.io.Serializable

data class Habit(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val time: String, // Format: "HH:mm"
    val frequency: String, // Daily, Weekly, etc.
    val description: String = "",
    val category: String = "General",
    val isReminderEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val completedDates: MutableList<String> = mutableListOf() // Store completion dates as "yyyy-MM-dd"
) : Serializable {

    /**
     * Check if habit is completed today
     */
    fun isCompletedToday(): Boolean {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())
        return completedDates?.contains(today) ?: false
    }

    /**
     * Mark habit as completed for today
     */
    fun markCompletedToday() {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())
        if (completedDates == null) {
            // This shouldn't happen with the default value, but handle it safely
            return
        }
        if (!completedDates.contains(today)) {
            completedDates.add(today)
        }
    }

    /**
     * Unmark habit as completed for today
     */
    fun unmarkCompletedToday() {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())
        completedDates?.remove(today)
    }

    /**
     * Get completion streak (consecutive days)
     */
    fun getCompletionStreak(): Int {
        if (completedDates.isNullOrEmpty()) return 0

        val sortedDates = completedDates.sortedDescending()
        val today = java.util.Calendar.getInstance()
        var streak = 0

        for (dateString in sortedDates) {
            val date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).parse(dateString) ?: continue
            val calendar = java.util.Calendar.getInstance().apply { time = date }

            if (calendar.get(java.util.Calendar.YEAR) == today.get(java.util.Calendar.YEAR) &&
                calendar.get(java.util.Calendar.DAY_OF_YEAR) == today.get(java.util.Calendar.DAY_OF_YEAR)) {
                streak++
                today.add(java.util.Calendar.DAY_OF_YEAR, -1)
            } else if (calendar.get(java.util.Calendar.YEAR) == today.get(java.util.Calendar.YEAR) &&
                      calendar.get(java.util.Calendar.DAY_OF_YEAR) == today.get(java.util.Calendar.DAY_OF_YEAR)) {
                streak++
                today.add(java.util.Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }

        return streak
    }

    /**
     * Get total completion count
     */
    fun getTotalCompletions(): Int = completedDates?.size ?: 0
}
