package com.example.wellness.ui.habits

import android.app.TimePickerDialog
import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import com.example.wellness.R
import com.example.wellness.data.Habit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.*

class HabitFragment : Fragment() {

    private lateinit var etHabitName: com.google.android.material.textfield.TextInputEditText
    private lateinit var etHabitDescription: com.google.android.material.textfield.TextInputEditText
    private lateinit var btnTimePicker: Button
    private lateinit var spinnerFrequency: Spinner
    private lateinit var spinnerCategory: Spinner
    private lateinit var switchReminder: Switch
    private lateinit var btnAddHabit: Button
    private lateinit var listHabits: ListView
    private lateinit var adapter: HabitAdapter
    private val habits = mutableListOf<Habit>()
    
    // Progress tracking views
    private lateinit var progressBarHabits: ProgressBar
    private lateinit var tvProgressPercentage: TextView
    private lateinit var tvCompletedCount: TextView
    private lateinit var tvTotalHabits: TextView
    private lateinit var tvStreakInfo: TextView
    
    private var selectedTime = "09:00"
    private val gson = Gson()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_habit, container, false)

        initializeViews(view)
        setupSpinners()
        setupTimePicker()
        setupAddButton()
        loadHabits()
        updateProgress()

        adapter = HabitAdapter(
            requireContext(), 
            habits,
            onHabitCompleted = { habit ->
                saveHabits()
                updateProgress()
                adapter.notifyDataSetChanged()
            },
            onHabitDeleted = { habit ->
                showDeleteConfirmation(habit)
            }
        )
        listHabits.adapter = adapter

        return view
    }

    private fun initializeViews(view: View) {
        etHabitName = view.findViewById(R.id.etHabitName)
        etHabitDescription = view.findViewById(R.id.etHabitDescription)
        btnTimePicker = view.findViewById(R.id.btnTimePicker)
        spinnerFrequency = view.findViewById(R.id.spinnerFrequency)
        spinnerCategory = view.findViewById(R.id.spinnerCategory)
        switchReminder = view.findViewById(R.id.switchReminder)
        btnAddHabit = view.findViewById(R.id.btnAddHabit)
        listHabits = view.findViewById(R.id.listHabits)
        
        // Progress tracking views
        progressBarHabits = view.findViewById(R.id.progressBarHabits)
        tvProgressPercentage = view.findViewById(R.id.tvProgressPercentage)
        tvCompletedCount = view.findViewById(R.id.tvCompletedCount)
        tvTotalHabits = view.findViewById(R.id.tvTotalHabits)
        tvStreakInfo = view.findViewById(R.id.tvStreakInfo)
    }

    private fun setupSpinners() {
        // Frequency options
        val frequencyOptions = arrayOf("Daily", "Weekly", "Monthly", "Custom")
        val frequencyAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, frequencyOptions)
        frequencyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFrequency.adapter = frequencyAdapter

        // Category options
        val categoryOptions = arrayOf("Health", "Fitness", "Work", "Personal", "Learning", "General")
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categoryOptions)
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = categoryAdapter
    }

    private fun setupTimePicker() {
        btnTimePicker.text = selectedTime
        
        btnTimePicker.setOnClickListener {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            TimePickerDialog(
                requireContext(),
                { _, selectedHour, selectedMinute ->
                    selectedTime = String.format("%02d:%02d", selectedHour, selectedMinute)
                    btnTimePicker.text = selectedTime
                },
                hour,
                minute,
                true
            ).show()
        }
    }

    private fun setupAddButton() {
        btnAddHabit.setOnClickListener {
            if (validateInput()) {
                val habit = Habit(
                    name = etHabitName.text.toString().trim(),
                    time = selectedTime,
                    frequency = spinnerFrequency.selectedItem.toString(),
                    description = etHabitDescription.text.toString().trim(),
                    category = spinnerCategory.selectedItem.toString(),
                    isReminderEnabled = switchReminder.isChecked
                )
                
                habits.add(habit)
                saveHabits()
                adapter.notifyDataSetChanged()
                updateProgress()
                clearInputs()
                Toast.makeText(requireContext(), "Habit added successfully!", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun showDeleteConfirmation(habit: Habit) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete '${habit.name}'? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                habits.remove(habit)
                saveHabits()
                adapter.notifyDataSetChanged()
                updateProgress()
                Toast.makeText(requireContext(), "Habit deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateProgress() {
        val totalHabits = habits.size
        val completedToday = habits.count { it.isCompletedToday() }

        // Update progress bar
        val percentage = if (totalHabits > 0) {
            (completedToday.toFloat() / totalHabits.toFloat() * 100f).toInt()
        } else {
            0
        }

        progressBarHabits.progress = percentage
        tvProgressPercentage.text = "$percentage%"
        tvCompletedCount.text = completedToday.toString()
        tvTotalHabits.text = totalHabits.toString()

        // Update streak info
        val longestStreak = habits.maxOfOrNull { it.getCompletionStreak() } ?: 0
        val totalCompletions = habits.sumOf { it.getTotalCompletions() }

        tvStreakInfo.text = when {
            longestStreak > 0 && totalCompletions > 0 ->
                "🔥 Longest streak: $longestStreak days • Total completions: $totalCompletions"
            longestStreak > 0 ->
                "🔥 Longest streak: $longestStreak days"
            totalCompletions > 0 ->
                "✅ Total completions: $totalCompletions"
            else ->
                "Start building your habits!"
        }
    }

    private fun validateInput(): Boolean {
        val habitName = etHabitName.text.toString().trim()
        
        if (habitName.isEmpty()) {
            etHabitName.error = "Please enter a habit name"
            return false
        }
        
        if (habitName.length < 2) {
            etHabitName.error = "Habit name must be at least 2 characters"
            return false
        }
        
        return true
    }

    private fun clearInputs() {
        etHabitName.text?.clear()
        etHabitDescription.text?.clear()
        selectedTime = "09:00"
        btnTimePicker.text = selectedTime
        spinnerFrequency.setSelection(0)
        spinnerCategory.setSelection(0)
        switchReminder.isChecked = true
    }

    private fun saveHabits() {
        val prefs = requireActivity().getSharedPreferences("habit_prefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val habitsJson = gson.toJson(habits)
        editor.putString("habit_list", habitsJson)
        editor.apply()
    }

    private fun loadHabits() {
        val prefs = requireActivity().getSharedPreferences("habit_prefs", Context.MODE_PRIVATE)
        val habitsJson = prefs.getString("habit_list", null)
        
        if (habitsJson != null) {
            try {
                val type = object : TypeToken<List<Habit>>() {}.type
                val loadedHabits: List<Habit> = gson.fromJson(habitsJson, type)
                habits.clear()
                
                // Migrate habits that don't have completedDates field
                for (habit in loadedHabits) {
                    // Create a new habit with the completedDates field if it's null
                    val migratedHabit = if (habit.completedDates == null) {
                        Habit(
                            id = habit.id,
                            name = habit.name,
                            time = habit.time,
                            frequency = habit.frequency,
                            description = habit.description,
                            category = habit.category,
                            isReminderEnabled = habit.isReminderEnabled,
                            createdAt = habit.createdAt,
                            completedDates = mutableListOf()
                        )
                    } else {
                        habit
                    }
                    habits.add(migratedHabit)
                }
                
                // Save migrated habits back to storage
                if (loadedHabits.any { it.completedDates == null }) {
                    saveHabits()
                }
            } catch (e: Exception) {
                // Handle migration from old format or corrupted data
                habits.clear()
            }
        }
    }
}