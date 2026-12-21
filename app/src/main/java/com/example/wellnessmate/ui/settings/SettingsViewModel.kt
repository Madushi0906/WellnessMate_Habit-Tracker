package com.example.wellnessmate.ui.settings

import androidx.lifecycle.ViewModel

class SettingsViewModel : ViewModel() {
    var isNotificationsEnabled: Boolean = true
        get() = field
        set(value) {
            field = value
        }

    var reminderIntervalIndex: Int = 0
        get() = field
        set(value) {
            field = value
        }

    var startTimeIndex: Int = 0
        get() = field
        set(value) {
            field = value
        }

    var endTimeIndex: Int = 0
        get() = field
        set(value) {
            field = value
        }

    fun exportData() {
        // Implement data export logic here
        // e.g., save to file or trigger export intent
    }
}
