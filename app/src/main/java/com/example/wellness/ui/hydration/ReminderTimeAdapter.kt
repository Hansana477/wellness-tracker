package com.example.wellness.ui.hydration

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.TextView
import com.example.wellness.R

class ReminderTimeAdapter(
    private val context: Context,
    private val reminderTimes: MutableList<String>,
    private val onRemoveTime: (String) -> Unit
) : BaseAdapter() {

    override fun getCount(): Int = reminderTimes.size

    override fun getItem(position: Int): String = reminderTimes[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_reminder_time, parent, false)

        val timeString = reminderTimes[position]
        
        view.findViewById<TextView>(R.id.tvReminderTime).text = timeString
        
        view.findViewById<Button>(R.id.btnRemoveTime).setOnClickListener {
            onRemoveTime(timeString)
        }

        return view
    }
}
