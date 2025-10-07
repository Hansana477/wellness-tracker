package com.example.wellness.ui.hydration

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.wellness.R
import com.example.wellness.data.HydrationSettings
import java.util.*

class HydrationFragment : Fragment() {

    private val viewModel: HydrationViewModel by viewModels()
    
    private lateinit var progressBarHydration: ProgressBar
    private lateinit var tvProgressPercentage: TextView
    private lateinit var tvCurrentIntake: TextView
    private lateinit var tvDailyGoal: TextView
    private lateinit var tvRemainingAmount: TextView
    private lateinit var btnAdd250ml: Button
    private lateinit var btnAdd500ml: Button
    private lateinit var btnAddCustom: Button
    private lateinit var layoutCustomAmount: LinearLayout
    private lateinit var etCustomAmount: com.google.android.material.textfield.TextInputEditText
    private lateinit var btnConfirmCustom: Button
    private lateinit var etDailyGoal: EditText
    private lateinit var etReminderInterval: EditText
    private lateinit var switchReminders: Switch
    private lateinit var btnSaveSettings: Button
    private lateinit var listHydrationHistory: ListView
    
    // New reminder time controls
    private lateinit var radioGroupReminderMode: RadioGroup
    private lateinit var radioTimeBased: RadioButton
    private lateinit var radioIntervalBased: RadioButton
    private lateinit var layoutSpecificTimes: LinearLayout
    private lateinit var layoutIntervalSettings: LinearLayout
    private lateinit var btnAddTime: Button
    private lateinit var btnClearAllTimes: Button
    private lateinit var listReminderTimes: ListView
    private lateinit var btnStartTime: Button
    private lateinit var btnEndTime: Button
    
    private lateinit var hydrationAdapter: HydrationAdapter
    private lateinit var reminderTimeAdapter: ReminderTimeAdapter
    private val reminderTimes = mutableListOf<String>()
    private var startTime = "08:00"
    private var endTime = "22:00"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_hydration, container, false)
        
        initializeViews(view)
        setupQuickAddButtons()
        setupSettings()
        setupHistory()
        observeViewModel()
        
        return view
    }

    private fun initializeViews(view: View) {
        progressBarHydration = view.findViewById(R.id.progressBarHydration)
        tvProgressPercentage = view.findViewById(R.id.tvProgressPercentage)
        tvCurrentIntake = view.findViewById(R.id.tvCurrentIntake)
        tvDailyGoal = view.findViewById(R.id.tvDailyGoal)
        tvRemainingAmount = view.findViewById(R.id.tvRemainingAmount)
        btnAdd250ml = view.findViewById(R.id.btnAdd250ml)
        btnAdd500ml = view.findViewById(R.id.btnAdd500ml)
        btnAddCustom = view.findViewById(R.id.btnAddCustom)
        layoutCustomAmount = view.findViewById(R.id.layoutCustomAmount)
        etCustomAmount = view.findViewById(R.id.etCustomAmount)
        btnConfirmCustom = view.findViewById(R.id.btnConfirmCustom)
        etDailyGoal = view.findViewById(R.id.etDailyGoal)
        etReminderInterval = view.findViewById(R.id.etReminderInterval)
        switchReminders = view.findViewById(R.id.switchReminders)
        btnSaveSettings = view.findViewById(R.id.btnSaveSettings)
        listHydrationHistory = view.findViewById(R.id.listHydrationHistory)
        
        // New reminder time controls
        radioGroupReminderMode = view.findViewById(R.id.radioGroupReminderMode)
        radioTimeBased = view.findViewById(R.id.radioTimeBased)
        radioIntervalBased = view.findViewById(R.id.radioIntervalBased)
        layoutSpecificTimes = view.findViewById(R.id.layoutSpecificTimes)
        layoutIntervalSettings = view.findViewById(R.id.layoutIntervalSettings)
        btnAddTime = view.findViewById(R.id.btnAddTime)
        btnClearAllTimes = view.findViewById(R.id.btnClearAllTimes)
        listReminderTimes = view.findViewById(R.id.listReminderTimes)
        btnStartTime = view.findViewById(R.id.btnStartTime)
        btnEndTime = view.findViewById(R.id.btnEndTime)
    }

    private fun setupQuickAddButtons() {
        btnAdd250ml.setOnClickListener {
            viewModel.addWaterIntake(250)
            Toast.makeText(requireContext(), "Added 250ml", Toast.LENGTH_SHORT).show()
            hydrationAdapter.markNewEntryAdded()
            scrollToNewEntry()
        }
        
        btnAdd500ml.setOnClickListener {
            viewModel.addWaterIntake(500)
            Toast.makeText(requireContext(), "Added 500ml", Toast.LENGTH_SHORT).show()
            hydrationAdapter.markNewEntryAdded()
            scrollToNewEntry()
        }
        
        btnAddCustom.setOnClickListener {
            layoutCustomAmount.visibility = if (layoutCustomAmount.visibility == View.GONE) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        
        btnConfirmCustom.setOnClickListener {
            val amountText = etCustomAmount.text.toString().trim()
            if (amountText.isNotEmpty()) {
                try {
                    val amount = amountText.toInt()
                    if (amount > 0) {
                        viewModel.addWaterIntake(amount)
                        Toast.makeText(requireContext(), "Added ${amount}ml", Toast.LENGTH_SHORT).show()
                        etCustomAmount.text?.clear()
                        layoutCustomAmount.visibility = View.GONE
                        hydrationAdapter.markNewEntryAdded()
                        scrollToNewEntry()
                    } else {
                        Toast.makeText(requireContext(), "Please enter a positive amount", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: NumberFormatException) {
                    Toast.makeText(requireContext(), "Please enter a valid number", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "Please enter an amount", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSettings() {
        // Setup reminder mode radio group
        radioGroupReminderMode.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.radioTimeBased -> {
                    layoutSpecificTimes.visibility = View.VISIBLE
                    layoutIntervalSettings.visibility = View.GONE
                }
                R.id.radioIntervalBased -> {
                    layoutSpecificTimes.visibility = View.GONE
                    layoutIntervalSettings.visibility = View.VISIBLE
                }
            }
        }
        
        // Setup reminder times list
        reminderTimeAdapter = ReminderTimeAdapter(
            requireContext(),
            reminderTimes,
            onRemoveTime = { timeToRemove ->
                reminderTimes.remove(timeToRemove)
                reminderTimeAdapter.notifyDataSetChanged()
            }
        )
        listReminderTimes.adapter = reminderTimeAdapter
        
        // Setup add time button
        btnAddTime.setOnClickListener {
            showTimePicker { selectedTime ->
                if (!reminderTimes.contains(selectedTime)) {
                    reminderTimes.add(selectedTime)
                    reminderTimes.sort()
                    reminderTimeAdapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(requireContext(), "This time is already added", Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        // Setup clear all times button
        btnClearAllTimes.setOnClickListener {
            reminderTimes.clear()
            reminderTimeAdapter.notifyDataSetChanged()
        }
        
        // Setup start time picker
        btnStartTime.setOnClickListener {
            showTimePicker { selectedTime ->
                startTime = selectedTime
                btnStartTime.text = selectedTime
            }
        }
        
        // Setup end time picker
        btnEndTime.setOnClickListener {
            showTimePicker { selectedTime ->
                endTime = selectedTime
                btnEndTime.text = selectedTime
            }
        }
        
        btnSaveSettings.setOnClickListener {
            try {
                val dailyGoal = etDailyGoal.text.toString().toInt()
                val reminderEnabled = switchReminders.isChecked
                
                if (dailyGoal <= 0) {
                    Toast.makeText(requireContext(), "Daily goal must be greater than 0", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                
                val settings = if (radioTimeBased.isChecked) {
                    if (reminderTimes.isEmpty()) {
                        Toast.makeText(requireContext(), "Please add at least one reminder time", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    HydrationSettings(
                        dailyGoal = dailyGoal,
                        reminderEnabled = reminderEnabled,
                        reminderMode = "times",
                        reminderTimes = reminderTimes.toList()
                    )
                } else {
                    val reminderInterval = etReminderInterval.text.toString().toInt()
                    if (reminderInterval <= 0) {
                        Toast.makeText(requireContext(), "Reminder interval must be greater than 0", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    HydrationSettings(
                        dailyGoal = dailyGoal,
                        reminderEnabled = reminderEnabled,
                        reminderMode = "interval",
                        reminderInterval = reminderInterval,
                        startTime = startTime,
                        endTime = endTime
                    )
                }
                
                viewModel.updateHydrationSettings(settings)
                Toast.makeText(requireContext(), "Settings saved successfully!", Toast.LENGTH_SHORT).show()
                
                // Clear the form and reload settings
                clearSettingsForm()
                reloadSettingsFromViewModel()
                
            } catch (e: NumberFormatException) {
                Toast.makeText(requireContext(), "Please enter valid numbers", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun showTimePicker(onTimeSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        TimePickerDialog(
            requireContext(),
            { _, selectedHour, selectedMinute ->
                val timeString = String.format("%02d:%02d", selectedHour, selectedMinute)
                onTimeSelected(timeString)
            },
            hour,
            minute,
            true
        ).show()
    }
    
    private fun clearSettingsForm() {
        // Clear reminder times list
        reminderTimes.clear()
        reminderTimeAdapter.notifyDataSetChanged()
        
        // Reset to default values
        etDailyGoal.setText("2000")
        etReminderInterval.setText("120")
        startTime = "08:00"
        endTime = "22:00"
        btnStartTime.text = startTime
        btnEndTime.text = endTime
        
        // Reset to time-based mode
        radioTimeBased.isChecked = true
        layoutSpecificTimes.visibility = View.VISIBLE
        layoutIntervalSettings.visibility = View.GONE
        
        // Reset reminder switch
        switchReminders.isChecked = true
        
        // Hide custom amount input if visible
        layoutCustomAmount.visibility = View.GONE
    }
    
    private fun reloadSettingsFromViewModel() {
        // Get current settings from ViewModel and update UI
        val currentSettings = viewModel.hydrationSettingsLiveData.value
        currentSettings?.let { settings ->
            // Update daily goal
            etDailyGoal.setText(settings.dailyGoal.toString())
            
            // Update reminder mode
            if (settings.reminderMode == "times") {
                radioTimeBased.isChecked = true
                layoutSpecificTimes.visibility = View.VISIBLE
                layoutIntervalSettings.visibility = View.GONE
                
                // Update reminder times
                reminderTimes.clear()
                reminderTimes.addAll(settings.reminderTimes)
                reminderTimeAdapter.notifyDataSetChanged()
            } else {
                radioIntervalBased.isChecked = true
                layoutSpecificTimes.visibility = View.GONE
                layoutIntervalSettings.visibility = View.VISIBLE
                
                // Update interval settings
                etReminderInterval.setText(settings.reminderInterval.toString())
                startTime = settings.startTime
                endTime = settings.endTime
                btnStartTime.text = startTime
                btnEndTime.text = endTime
            }
            
            // Update reminder enabled switch
            switchReminders.isChecked = settings.reminderEnabled
            
            // Show confirmation message
            Toast.makeText(requireContext(), "Settings reloaded successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupHistory() {
        hydrationAdapter = HydrationAdapter(requireContext(), mutableListOf())
        listHydrationHistory.adapter = hydrationAdapter
    }

    private fun observeViewModel() {
        // Observe today's intake
        viewModel.todayIntakeLiveData.observe(viewLifecycleOwner, Observer { intake ->
            tvCurrentIntake.text = "${intake}ml"
        })
        
        // Observe progress percentage
        viewModel.progressPercentageLiveData.observe(viewLifecycleOwner, Observer { percentage ->
            progressBarHydration.progress = percentage.toInt()
            tvProgressPercentage.text = "${percentage.toInt()}%"
        })
        
        // Observe remaining amount
        viewModel.remainingAmountLiveData.observe(viewLifecycleOwner, Observer { remaining ->
            tvRemainingAmount.text = "Remaining: ${remaining}ml"
        })
        
        // Observe hydration settings
        viewModel.hydrationSettingsLiveData.observe(viewLifecycleOwner, Observer { settings ->
            tvDailyGoal.text = "${settings.dailyGoal}ml"
            etDailyGoal.setText(settings.dailyGoal.toString())
            switchReminders.isChecked = settings.reminderEnabled
            
            // Update reminder mode
            if (settings.reminderMode == "times") {
                radioTimeBased.isChecked = true
                reminderTimes.clear()
                reminderTimes.addAll(settings.reminderTimes)
                reminderTimeAdapter.notifyDataSetChanged()
            } else {
                radioIntervalBased.isChecked = true
                etReminderInterval.setText(settings.reminderInterval.toString())
                startTime = settings.startTime
                endTime = settings.endTime
                btnStartTime.text = startTime
                btnEndTime.text = endTime
            }
        })
        
        // Observe today's entries
        viewModel.hydrationEntriesLiveData.observe(viewLifecycleOwner, Observer { entries ->
            val todayEntries = viewModel.getTodayEntries()
            hydrationAdapter = HydrationAdapter(requireContext(), todayEntries.toMutableList())
            listHydrationHistory.adapter = hydrationAdapter
            
            // Auto-scroll to the newest entry (index 0) after adapter is updated
            if (todayEntries.isNotEmpty()) {
                listHydrationHistory.post {
                    listHydrationHistory.setSelection(0)
                }
            }
        })
    }
    
    /**
     * Scrolls to the newest entry in the hydration history list
     */
    private fun scrollToNewEntry() {
        // Use post to ensure the UI update happens after the adapter is refreshed
        listHydrationHistory.post {
            if (hydrationAdapter.count > 0) {
                // First set selection to the top
                listHydrationHistory.setSelection(0)
                
                // Then smoothly scroll to position 0 for better visual effect
                listHydrationHistory.postDelayed({
                    listHydrationHistory.smoothScrollToPosition(0)
                }, 100)
            }
        }
    }
}