package com.example.wellness.ui.hydration

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.example.wellness.R
import com.example.wellness.data.HydrationEntry
import java.text.SimpleDateFormat
import java.util.*

class HydrationAdapter(
    private val context: Context,
    private val hydrationEntries: MutableList<HydrationEntry>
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
    
    fun markNewEntryAdded() {
        lastAddedTimestamp = System.currentTimeMillis()
    }
}
