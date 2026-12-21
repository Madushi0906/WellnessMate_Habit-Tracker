package com.example.wellnessmate.ui.hydration

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class HydrationViewModel : ViewModel() {

    // Water tracking
    private val _glasses = MutableLiveData(0)
    val glasses: LiveData<Int> get() = _glasses

    private val _goal = MutableLiveData(8) // Default goal = 8 glasses
    val goal: LiveData<Int> get() = _goal

    // Reminder settings
    private val _reminderInterval = MutableLiveData(2) // Default 2 hours
    val reminderInterval: LiveData<Int> get() = _reminderInterval

    private val _remindersEnabled = MutableLiveData(false)
    val remindersEnabled: LiveData<Boolean> get() = _remindersEnabled

    // Increase glasses count
    fun addGlasses(count: Int) {
        val newCount = (_glasses.value ?: 0) + count
        _glasses.value = if (newCount <= (_goal.value ?: 8)) newCount else _goal.value
    }

    // Reset progress
    fun resetGlasses() {
        _glasses.value = 0
    }

    // Update reminder interval
    fun setReminderInterval(interval: Int) {
        _reminderInterval.value = interval
    }

    // Enable/disable reminders
    fun toggleReminders(enabled: Boolean) {
        _remindersEnabled.value = enabled
    }

    // Allow updating goal if needed later
    fun setGoal(newGoal: Int) {
        _goal.value = newGoal
    }
}