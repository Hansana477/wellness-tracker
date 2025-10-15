package com.example.wellness.ui.hydration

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
import com.example.wellness.data.HydrationEntry
import java.text.SimpleDateFormat
import java.util.*

class HydrationAdapter(
    private val context: Context,
    private val hydrationEntries: MutableList<HydrationEntry>,
    private val onDeleteEntry: (HydrationEntry) -> Unit
) : BaseAdapter() {

    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private var lastAddedTimestamp: Long = 0

    override fun getCount(): Int = hydrationEntries.size

    override fun getItem(position: Int): HydrationEntry = hydrationEntries[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_hydration_entry, parent, false)

        val entry = hydrationEntries[position]
        
        // Set amount
        view.findViewById<TextView>(R.id.tvAmount).text = "${entry.amount}ml"
        
        // Set time
        val date = Date(entry.timestamp)
        view.findViewById<TextView>(R.id.tvTime).text = timeFormat.format(date)
        
        // Set note if available
        val noteView = view.findViewById<TextView>(R.id.tvNote)
        if (entry.note.isNotEmpty()) {
            noteView.text = entry.note
            noteView.visibility = View.VISIBLE
        } else {
            noteView.visibility = View.GONE
        }

        // Setup delete button
        view.findViewById<Button>(R.id.btnDelete).setOnClickListener {
            showDeleteConfirmationDialog(entry)
        }

        // Highlight newly added entries (first item and recently added)
        val isNewlyAdded = position == 0 && entry.timestamp > lastAddedTimestamp - 5000 // Within 5 seconds
        if (isNewlyAdded) {
            view.setBackgroundColor(context.getColor(android.R.color.holo_blue_light))
            // Reset background after a short delay
            view.postDelayed({
                view.setBackgroundColor(context.getColor(android.R.color.transparent))
            }, 2000)
        } else {
            view.setBackgroundColor(context.getColor(android.R.color.transparent))
        }

        return view
    }
    
    private fun showDeleteConfirmationDialog(entry: HydrationEntry) {
        AlertDialog.Builder(context)
            .setTitle("Delete Entry")
            .setMessage("Are you sure you want to delete ${entry.amount}ml from ${timeFormat.format(Date(entry.timestamp))}?")
            .setPositiveButton("Delete") { _, _ ->
                onDeleteEntry(entry)
                Toast.makeText(context, "Entry deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    fun markNewEntryAdded() {
        lastAddedTimestamp = System.currentTimeMillis()
    }
}
