package com.example.wellness.ui.mood

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.wellness.R
import com.example.wellness.data.MoodEntry
import java.text.SimpleDateFormat
import java.util.*

class MoodAdapter(
    private val context: Context,
    private val moodEntries: MutableList<MoodEntry>,
    private val onDeleteEntry: (MoodEntry) -> Unit
) : BaseAdapter() {

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    override fun getCount(): Int = moodEntries.size

    override fun getItem(position: Int): MoodEntry = moodEntries[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_mood_entry, parent, false)

        val moodEntry = moodEntries[position]
        

        view.findViewById<TextView>(R.id.tvMoodEmoji).text = moodEntry.getMoodEmoji()
        view.findViewById<TextView>(R.id.tvMoodDescription).text = moodEntry.getMoodDescription()
        

        val date = Date(moodEntry.timestamp)
        view.findViewById<TextView>(R.id.tvDate).text = dateFormat.format(date)
        view.findViewById<TextView>(R.id.tvTime).text = timeFormat.format(date)
        

        view.findViewById<TextView>(R.id.tvEnergyLevel).text = "Energy: ${moodEntry.getEnergyDescription()}"
        view.findViewById<TextView>(R.id.tvStressLevel).text = "Stress: ${moodEntry.getStressDescription()}"
        

        val noteView = view.findViewById<TextView>(R.id.tvNote)
        if (moodEntry.note.isNotEmpty()) {
            noteView.text = moodEntry.note
            noteView.visibility = View.VISIBLE
        } else {
            noteView.visibility = View.GONE
        }
        

        val tagsView = view.findViewById<TextView>(R.id.tvTags)
        if (moodEntry.tags.isNotEmpty()) {
            tagsView.text = moodEntry.tags.joinToString(", ")
            tagsView.visibility = View.VISIBLE
        } else {
            tagsView.visibility = View.GONE
        }

        // Setup delete button
        view.findViewById<Button>(R.id.btnDelete).setOnClickListener {
            showDeleteConfirmationDialog(moodEntry)
        }

        return view
    }
    
    private fun showDeleteConfirmationDialog(moodEntry: MoodEntry) {
        val moodDescription = moodEntry.getMoodDescription()
        val date = dateFormat.format(Date(moodEntry.timestamp))
        val time = timeFormat.format(Date(moodEntry.timestamp))
        
        AlertDialog.Builder(context)
            .setTitle("Delete Mood Entry")
            .setMessage("Are you sure you want to delete your $moodDescription mood from $date at $time?")
            .setPositiveButton("Delete") { _, _ ->
                onDeleteEntry(moodEntry)
                Toast.makeText(context, "Mood entry deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
