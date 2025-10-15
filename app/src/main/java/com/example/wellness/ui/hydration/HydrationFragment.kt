package com.example.wellness.ui.hydration

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.wellness.R
import com.example.wellness.data.HydrationSettings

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
    private lateinit var btnSaveSettings: Button
    private lateinit var listHydrationHistory: ListView
    
    // Reminder controls
    private lateinit var layoutIntervalSettings: LinearLayout
    
    private lateinit var hydrationAdapter: HydrationAdapter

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
        btnSaveSettings = view.findViewById(R.id.btnSaveSettings)
        listHydrationHistory = view.findViewById(R.id.listHydrationHistory)
        
        // Reminder controls
        layoutIntervalSettings = view.findViewById(R.id.layoutIntervalSettings)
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
        
        btnSaveSettings.setOnClickListener {
            try {
                val dailyGoal = etDailyGoal.text.toString().toInt()
                val reminderInterval = etReminderInterval.text.toString().toInt()
                
                if (dailyGoal <= 0) {
                    Toast.makeText(requireContext(), "Daily goal must be greater than 0", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                
                if (reminderInterval <= 0) {
                    Toast.makeText(requireContext(), "Reminder interval must be greater than 0", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                
                val settings = HydrationSettings(
                    dailyGoal = dailyGoal,
                    reminderMode = "interval",
                    reminderInterval = reminderInterval
                )
                
                viewModel.updateHydrationSettings(settings)
                Toast.makeText(requireContext(), "Settings saved successfully!", Toast.LENGTH_SHORT).show()
                
                // Show notification when settings are saved
                val notificationService = com.example.wellness.service.HydrationNotificationService(requireContext())
                notificationService.showSettingsSavedNotification(settings.reminderInterval)
                
                // Clear the form and reload settings
                clearSettingsForm()
                reloadSettingsFromViewModel()
                
            } catch (e: NumberFormatException) {
                Toast.makeText(requireContext(), "Please enter valid numbers", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    
    private fun clearSettingsForm() {
        // Reset to default values
        etDailyGoal.setText("2000")
        etReminderInterval.setText("120")
        
        
        // Hide custom amount input if visible
        layoutCustomAmount.visibility = View.GONE
    }
    
    private fun reloadSettingsFromViewModel() {
        // Get current settings from ViewModel and update UI
        val currentSettings = viewModel.hydrationSettingsLiveData.value
        currentSettings?.let { settings ->
            // Update daily goal
            etDailyGoal.setText(settings.dailyGoal.toString())
            
            // Update interval settings
            etReminderInterval.setText(settings.reminderInterval.toString())
            
            
            // Show confirmation message
            Toast.makeText(requireContext(), "Settings reloaded successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupHistory() {
        hydrationAdapter = HydrationAdapter(
            requireContext(), 
            mutableListOf(),
            onDeleteEntry = { entry ->
                viewModel.deleteHydrationEntry(entry)
            }
        )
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
            etReminderInterval.setText(settings.reminderInterval.toString())
        })
        
        // Observe today's entries
        viewModel.hydrationEntriesLiveData.observe(viewLifecycleOwner, Observer { entries ->
            val todayEntries = viewModel.getTodayEntries()
            hydrationAdapter = HydrationAdapter(
                requireContext(), 
                todayEntries.toMutableList(),
                onDeleteEntry = { entry ->
                    viewModel.deleteHydrationEntry(entry)
                }
            )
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