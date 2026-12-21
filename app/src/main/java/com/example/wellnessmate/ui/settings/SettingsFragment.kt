package com.example.wellnessmate.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import android.widget.Button
import android.widget.Switch
import android.widget.Spinner
import android.widget.CompoundButton
import com.example.wellnessmate.R

class SettingsFragment : Fragment() {

    private lateinit var viewModel: SettingsViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)

        viewModel = ViewModelProvider(this).get(SettingsViewModel::class.java)

        val notificationsSwitch = view.findViewById<Switch>(R.id.notificationsSwitch)
        val intervalSpinner = view.findViewById<Spinner>(R.id.intervalSpinner)
        val startTimeSpinner = view.findViewById<Spinner>(R.id.startTimeSpinner)
        val endTimeSpinner = view.findViewById<Spinner>(R.id.endTimeSpinner)
        val exportButton = view.findViewById<Button>(R.id.exportDataButton)

        // Initialize UI with ViewModel values
        notificationsSwitch.isChecked = viewModel.isNotificationsEnabled
        intervalSpinner.setSelection(viewModel.reminderIntervalIndex)
        startTimeSpinner.setSelection(viewModel.startTimeIndex)
        endTimeSpinner.setSelection(viewModel.endTimeIndex)

        // Listeners
        notificationsSwitch.setOnCheckedChangeListener { _: CompoundButton, isChecked: Boolean ->
            viewModel.isNotificationsEnabled = isChecked
        }

        exportButton.setOnClickListener {
            viewModel.exportData()
        }

        return view
    }
}
