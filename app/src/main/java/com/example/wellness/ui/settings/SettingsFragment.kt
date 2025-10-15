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

        val switchNotifications = view.findViewById<SwitchMaterial>(R.id.switchNotifications)
        

        val textVersion = view.findViewById<MaterialTextView>(R.id.textVersion)
        

        val btnExportData = view.findViewById<MaterialButton>(R.id.btnExportData)
        val btnClearData = view.findViewById<MaterialButton>(R.id.btnClearData)
        val btnPrivacyPolicy = view.findViewById<MaterialButton>(R.id.btnPrivacyPolicy)
        val btnContactSupport = view.findViewById<MaterialButton>(R.id.btnContactSupport)


        switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            viewModel.updateNotificationsEnabled(isChecked)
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

        viewModel.appVersion.observe(viewLifecycleOwner, Observer { version ->
            view?.findViewById<MaterialTextView>(R.id.textVersion)?.text = version
        })
    }


    private fun exportData() {
        val data = viewModel.exportData()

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

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(""))
        startActivity(intent)
    }

    private fun contactSupport() {

        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:support@wellness.com")
            putExtra(Intent.EXTRA_SUBJECT, "Wellness App Support")
        }
        startActivity(intent)
    }
}