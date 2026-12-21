package com.example.wellnessmate.ui.habits

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class HabitViewModel : ViewModel() {
    val habits = MutableLiveData<MutableList<String>>(mutableListOf("Drink Water", "Meditate"))
    val completedHabits = MutableLiveData<MutableSet<String>>(mutableSetOf())

    fun addHabit(habit: String) {
        habits.value?.add(habit)
        habits.value = habits.value
    }

    fun removeHabit(habit: String) {
        habits.value?.remove(habit)
        completedHabits.value?.remove(habit)
        habits.value = habits.value
        completedHabits.value = completedHabits.value
    }

    fun updateHabit(oldHabit: String, newHabit: String) {
        val habitList = habits.value
        val index = habitList?.indexOf(oldHabit)
        if (index != null && index >= 0) {
            habitList[index] = newHabit
            habits.value = habitList
            // Update completedHabits if the habit was completed
            if (completedHabits.value?.contains(oldHabit) == true) {
                completedHabits.value?.remove(oldHabit)
                completedHabits.value?.add(newHabit)
                completedHabits.value = completedHabits.value
            }
        }
    }

    fun toggleHabitCompletion(habit: String) {
        val completed = completedHabits.value
        if (completed?.contains(habit) == true) {
            completed.remove(habit)
        } else {
            completed?.add(habit)
        }
        completedHabits.value = completed
    }

    fun isHabitCompleted(habit: String): Boolean {
        return completedHabits.value?.contains(habit) ?: false
    }

    fun getProgressText(): String {
        val total = habits.value?.size ?: 0
        val done = completedHabits.value?.size ?: 0
        return "$done of $total habits completed today"
    }

    fun getProgressPercent(): Int {
        val total = habits.value?.size ?: 0
        val done = completedHabits.value?.size ?: 0
        return if (total > 0) (done.toFloat() / total * 100).toInt() else 0
    }
}