package com.example.wellness.data

import java.io.Serializable

data class Habit(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val time: String,
    val frequency: String,
    val description: String = "",
    val category: String = "General",
    val isReminderEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val completedDates: MutableList<String> = mutableListOf()
) : Serializable {


    fun isCompletedToday(): Boolean {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())
        return completedDates?.contains(today) ?: false
    }


    fun markCompletedToday() {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())
        if (!completedDates.contains(today)) {
            completedDates.add(today)
        }
    }


    fun unmarkCompletedToday() {
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            .format(java.util.Date())
        completedDates?.remove(today)
    }


    fun getCompletionStreak(): Int {
        if (completedDates.isEmpty()) return 0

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


    fun getTotalCompletions(): Int = completedDates?.size ?: 0
}
