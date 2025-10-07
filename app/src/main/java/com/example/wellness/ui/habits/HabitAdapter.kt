package com.example.wellness.ui.habits

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import com.example.wellness.R
import com.example.wellness.data.Habit

class HabitAdapter(
    private val context: Context,
    private val habits: MutableList<Habit>,
    private val onHabitCompleted: (Habit) -> Unit,
    private val onHabitDeleted: (Habit) -> Unit
) : BaseAdapter() {

    override fun getCount(): Int = habits.size

    override fun getItem(position: Int): Habit = habits[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_habit, parent, false)

        val habit = habits[position]
        
        view.findViewById<TextView>(R.id.tvHabitName).text = habit.name
        view.findViewById<TextView>(R.id.tvHabitTime).text = "Time: ${habit.time}"
        view.findViewById<TextView>(R.id.tvHabitFrequency).text = "Frequency: ${habit.frequency}"
        view.findViewById<TextView>(R.id.tvHabitCategory).text = "Category: ${habit.category}"
        
        // Set description if available
        val descriptionView = view.findViewById<TextView>(R.id.tvHabitDescription)
        if (habit.description.isNotEmpty()) {
            descriptionView.text = habit.description
            descriptionView.visibility = View.VISIBLE
        } else {
            descriptionView.visibility = View.GONE
        }
        
        // Set reminder icon
        val reminderIcon = view.findViewById<ImageView>(R.id.ivReminderIcon)
        reminderIcon.visibility = if (habit.isReminderEnabled) View.VISIBLE else View.GONE

        // Set completion checkbox
        val completionCheckbox = view.findViewById<CheckBox>(R.id.cbCompleted)
        
        // Remove any existing listener to prevent conflicts during view recycling
        completionCheckbox.setOnCheckedChangeListener(null)
        
        // Set the checkbox state
        completionCheckbox.isChecked = habit.isCompletedToday()
        
        // Set the listener after setting the state
        completionCheckbox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                habit.markCompletedToday()
            } else {
                habit.unmarkCompletedToday()
            }
            onHabitCompleted(habit)
        }

        // Set completion stats
        val streakCount = view.findViewById<TextView>(R.id.tvStreakCount)
        val streak = habit.getCompletionStreak()
        streakCount.text = if (streak > 0) "🔥 $streak day streak" else ""

        val totalCompletions = view.findViewById<TextView>(R.id.tvTotalCompletions)
        val total = habit.getTotalCompletions()
        totalCompletions.text = if (total > 0) "✅ $total total" else ""

        // Set delete button
        val deleteButton = view.findViewById<ImageView>(R.id.ivDeleteHabit)
        deleteButton.setOnClickListener {
            onHabitDeleted(habit)
        }

        return view
    }
}
