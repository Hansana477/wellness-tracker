package com.example.wellness.ui.settings

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.wellness.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textview.MaterialTextView

class SettingsFragment : Fragment() {

    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)
        
        setupUI(view)
        setupObservers()
        
        return view
    }

    private fun setupUI(view: View) {
        // Notification switches
        val switchNotifications = view.findViewById<SwitchMaterial>(R.id.switchNotifications)
        val switchHydrationReminders = view.findViewById<SwitchMaterial>(R.id.switchHydrationReminders)
        
        // Text views for display values
        val textReminderFrequency = view.findViewById<MaterialTextView>(R.id.textReminderFrequency)
        val textWaterGoal = view.findViewById<MaterialTextView>(R.id.textWaterGoal)
        val textUnits = view.findViewById<MaterialTextView>(R.id.textUnits)
        val textTheme = view.findViewById<MaterialTextView>(R.id.textTheme)
        val textVersion = view.findViewById<MaterialTextView>(R.id.textVersion)
        
        // Buttons
        val btnExportData = view.findViewById<MaterialButton>(R.id.btnExportData)
        val btnClearData = view.findViewById<MaterialButton>(R.id.btnClearData)
        val btnPrivacyPolicy = view.findViewById<MaterialButton>(R.id.btnPrivacyPolicy)
        val btnContactSupport = view.findViewById<MaterialButton>(R.id.btnContactSupport)

        // Set up click listeners
        switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            viewModel.updateNotificationsEnabled(isChecked)
        }

        switchHydrationReminders.setOnCheckedChangeListener { _, isChecked ->
            viewModel.updateHydrationRemindersEnabled(isChecked)
        }

        textReminderFrequency.setOnClickListener {
            showReminderFrequencyDialog()
        }

        textWaterGoal.setOnClickListener {
            showWaterGoalDialog()
        }

        textUnits.setOnClickListener {
            showUnitsDialog()
        }

        textTheme.setOnClickListener {
            showThemeDialog()
        }

        btnExportData.setOnClickListener {
            exportData()
        }

        btnClearData.setOnClickListener {
            showClearDataDialog()
        }

        btnPrivacyPolicy.setOnClickListener {
            openPrivacyPolicy()
        }

        btnContactSupport.setOnClickListener {
            contactSupport()
        }
    }

    private fun setupObservers() {
        viewModel.notificationsEnabled.observe(viewLifecycleOwner, Observer { enabled ->
            view?.findViewById<SwitchMaterial>(R.id.switchNotifications)?.isChecked = enabled
        })

        viewModel.hydrationRemindersEnabled.observe(viewLifecycleOwner, Observer { enabled ->
            view?.findViewById<SwitchMaterial>(R.id.switchHydrationReminders)?.isChecked = enabled
        })

        viewModel.reminderFrequency.observe(viewLifecycleOwner, Observer { frequency ->
            view?.findViewById<MaterialTextView>(R.id.textReminderFrequency)?.text = frequency
        })

        viewModel.waterGoal.observe(viewLifecycleOwner, Observer { goal ->
            view?.findViewById<MaterialTextView>(R.id.textWaterGoal)?.text = goal
        })

        viewModel.units.observe(viewLifecycleOwner, Observer { units ->
            view?.findViewById<MaterialTextView>(R.id.textUnits)?.text = units
        })

        viewModel.theme.observe(viewLifecycleOwner, Observer { theme ->
            view?.findViewById<MaterialTextView>(R.id.textTheme)?.text = theme
        })

        viewModel.appVersion.observe(viewLifecycleOwner, Observer { version ->
            view?.findViewById<MaterialTextView>(R.id.textVersion)?.text = version
        })
    }

    private fun showReminderFrequencyDialog() {
        val frequencies = arrayOf(
            getString(R.string.every_hour),
            getString(R.string.every_2_hours),
            getString(R.string.every_3_hours),
            getString(R.string.every_4_hours)
        )

        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.reminder_frequency))
            .setItems(frequencies) { _, which ->
                viewModel.updateReminderFrequency(frequencies[which])
            }
            .show()
    }

    private fun showWaterGoalDialog() {
        val currentGoal = viewModel.waterGoal.value ?: "8 glasses"
        val currentUnits = viewModel.units.value ?: getString(R.string.metric)
        
        val goals = if (currentUnits == getString(R.string.metric)) {
            arrayOf("6 glasses", "8 glasses", "10 glasses", "12 glasses", "2000ml", "2500ml", "3000ml")
        } else {
            arrayOf("6 glasses", "8 glasses", "10 glasses", "12 glasses", "64 oz", "80 oz", "96 oz")
        }

        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.water_intake_goal))
            .setItems(goals) { _, which ->
                viewModel.updateWaterGoal(goals[which])
            }
            .show()
    }

    private fun showUnitsDialog() {
        val units = arrayOf(getString(R.string.metric), getString(R.string.imperial))

        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.units))
            .setItems(units) { _, which ->
                viewModel.updateUnits(units[which])
                // Update water goal when units change
                val currentGoal = viewModel.waterGoal.value ?: "8 glasses"
                if (units[which] == getString(R.string.metric)) {
                    viewModel.updateWaterGoal("8 glasses")
                } else {
                    viewModel.updateWaterGoal("8 glasses")
                }
            }
            .show()
    }

    private fun showThemeDialog() {
        val themes = arrayOf(
            getString(R.string.light_theme),
            getString(R.string.dark_theme),
            getString(R.string.system_theme)
        )

        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.theme))
            .setItems(themes) { _, which ->
                viewModel.updateTheme(themes[which])
                // Note: Theme change would require app restart to take effect
                Toast.makeText(requireContext(), getString(R.string.settings_saved), Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun exportData() {
        val data = viewModel.exportData()
        // In a real app, you would save this to a file and share it
        Toast.makeText(requireContext(), getString(R.string.data_exported), Toast.LENGTH_SHORT).show()
    }

    private fun showClearDataDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(R.string.clear_data))
            .setMessage(getString(R.string.confirm_clear_data))
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                viewModel.clearAllData()
                Toast.makeText(requireContext(), getString(R.string.data_cleared), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }

    private fun openPrivacyPolicy() {
        // In a real app, this would open your privacy policy URL
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com/privacy"))
        startActivity(intent)
    }

    private fun contactSupport() {
        // In a real app, this would open email or support form
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:support@example.com")
            putExtra(Intent.EXTRA_SUBJECT, "Wellness App Support")
        }
        startActivity(intent)
    }
}