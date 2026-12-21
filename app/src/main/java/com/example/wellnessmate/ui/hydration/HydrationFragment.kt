package com.example.wellnessmate.ui.hydration

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.wellnessmate.R
import com.example.wellnessmate.databinding.FragmentHydrationBinding
import com.mikhaellopez.circularprogressbar.CircularProgressBar
import java.util.concurrent.TimeUnit

class HydrationFragment : Fragment() {

    private var _binding: FragmentHydrationBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HydrationViewModel by viewModels()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.toggleReminders(true)
            HydrationReminderReceiver.scheduleNextReminder(requireContext())
        } else {
            binding.reminderSwitch.isChecked = false
            viewModel.toggleReminders(false)
            Toast.makeText(requireContext(), "Notification permission required for reminders.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHydrationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observe glasses
        viewModel.glasses.observe(viewLifecycleOwner, Observer { glasses ->
            binding.glassesText.text = glasses.toString()
            binding.progressText.text = getString(R.string.progress_text, glasses, viewModel.goal.value)

            binding.progressCircle.setProgressWithAnimation(
                glasses.toFloat(),
                600 // animation duration (ms)
            )
        })

        // Observe goal
        viewModel.goal.observe(viewLifecycleOwner, Observer { goal ->
            binding.progressText.text = getString(R.string.progress_text, viewModel.glasses.value ?: 0, goal)
            binding.progressCircle.progressMax = goal.toFloat()
        })

        // Observe reminders
        viewModel.remindersEnabled.observe(viewLifecycleOwner, Observer { enabled ->
            binding.reminderSwitch.isChecked = enabled
        })

        viewModel.reminderInterval.observe(viewLifecycleOwner, Observer { interval ->
            // Optional: highlight the selected interval button
        })

        // Load saved prefs into ViewModel on create
        val prefs = requireContext().getSharedPreferences(HydrationReminderReceiver.PREFS_NAME, Context.MODE_PRIVATE)
        viewModel.toggleReminders(prefs.getBoolean(HydrationReminderReceiver.KEY_REMINDERS_ENABLED, false))
        viewModel.setReminderInterval(prefs.getInt(HydrationReminderReceiver.KEY_REMINDER_INTERVAL, 2))

        // Observe reminders enabled for saving and scheduling
        viewModel.remindersEnabled.observe(viewLifecycleOwner, Observer { enabled ->
            prefs.edit {
                putBoolean(HydrationReminderReceiver.KEY_REMINDERS_ENABLED, enabled)
            }
            if (enabled) {
                checkAndEnableReminders()
            } else {
                HydrationReminderReceiver.cancelReminder(requireContext())
            }
            updateNextReminderText()
        })

        // Observe reminder interval for saving and rescheduling
        viewModel.reminderInterval.observe(viewLifecycleOwner, Observer { interval ->
            prefs.edit {
                putInt(HydrationReminderReceiver.KEY_REMINDER_INTERVAL, interval)
            }
            if (viewModel.remindersEnabled.value == true) {
                HydrationReminderReceiver.cancelReminder(requireContext())
                HydrationReminderReceiver.scheduleNextReminder(requireContext())
            }
            updateNextReminderText()
        })

        // Buttons for adding glasses
        binding.oneGlassButton.setOnClickListener { viewModel.addGlasses(1) }
        binding.twoGlassesButton.setOnClickListener { viewModel.addGlasses(2) }
        binding.threeGlassesButton.setOnClickListener { viewModel.addGlasses(3) }
        binding.resetButton.setOnClickListener { viewModel.resetGlasses() }

        // Reminder switch with permission check
        binding.reminderSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(
                            requireContext(),
                            Manifest.permission.POST_NOTIFICATIONS
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        binding.reminderSwitch.isChecked = false
                        return@setOnCheckedChangeListener
                    }
                }
                viewModel.toggleReminders(true)
            } else {
                viewModel.toggleReminders(false)
            }
        }

        // Interval buttons
        binding.interval1hButton.setOnClickListener { viewModel.setReminderInterval(1) }
        binding.interval2hButton.setOnClickListener { viewModel.setReminderInterval(2) }
        binding.interval3hButton.setOnClickListener { viewModel.setReminderInterval(3) }
    }

    private fun checkAndEnableReminders() {
        val alarmManager = requireContext().getSystemService(android.content.Context.ALARM_SERVICE) as android.app.AlarmManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            Toast.makeText(requireContext(), "Please grant exact alarm permission in settings.", Toast.LENGTH_LONG).show()
            // Optionally guide user to settings (removed launcher for simplicity, add if needed)
            viewModel.toggleReminders(false)
            binding.reminderSwitch.isChecked = false
        } else {
            HydrationReminderReceiver.scheduleNextReminder(requireContext())
        }
    }

    private fun updateNextReminderText() {
        if (viewModel.remindersEnabled.value != true) {
            binding.nextReminder.text = getString(R.string.reminders_disabled)
            return
        }
        val interval = viewModel.reminderInterval.value ?: 2
        val nextTime = HydrationReminderReceiver.calculateNextReminderTime(interval)
        val now = System.currentTimeMillis()
        val minutesLeft = TimeUnit.MILLISECONDS.toMinutes(nextTime - now)
        binding.nextReminder.text = getString(R.string.next_reminder, minutesLeft)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}