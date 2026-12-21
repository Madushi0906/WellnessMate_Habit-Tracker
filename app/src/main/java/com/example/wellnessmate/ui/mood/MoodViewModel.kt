package com.example.wellnessmate.ui.mood

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.util.Calendar
import java.util.Date

data class MoodEntry(val mood: String, val note: String, val date: Date)

class MoodViewModel : ViewModel() {
    private val _moodEntries = MutableLiveData<List<MoodEntry>>(emptyList())
    val moodEntries: LiveData<List<MoodEntry>> = _moodEntries

    fun addMoodEntry(mood: String, note: String) {
        val current = _moodEntries.value.orEmpty().toMutableList()
        current.add(MoodEntry(mood, note, Date()))
        _moodEntries.value = current.sortedByDescending { it.date }
    }

    fun getTotalEntries(): Int = _moodEntries.value?.size ?: 0

    fun getLatestMood(): String? = _moodEntries.value?.firstOrNull()?.mood

    fun getDaysTracked(): Int {
        return _moodEntries.value.orEmpty().map { getDayKey(it.date) }.toSet().size
    }

    fun getHappyDaysLast7(): Int {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -7)
        val last7 = cal.time
        val positiveMoods = setOf("ecstatic", "happy", "loved")

        return _moodEntries.value.orEmpty()
            .filter { it.date.after(last7) && positiveMoods.contains(it.mood.lowercase()) }
            .map { getDayKey(it.date) }
            .toSet()
            .size
    }

    private fun getDayKey(date: Date): Long {
        val cal = Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}