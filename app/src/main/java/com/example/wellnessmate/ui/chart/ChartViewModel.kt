package com.example.wellnessmate.ui.chart

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ChartViewModel : ViewModel() {
    private val _moodScores = MutableLiveData<List<Double>>()
    val moodScores: LiveData<List<Double>> get() = _moodScores

    init {
        // Sample data based on the image: Sep 17-23, mood scores [1.0, 2.0, 3.0, 3.0, 4.0, 4.0, 5.0]
        _moodScores.value = listOf(1.0, 2.0, 3.0, 3.0, 4.0, 4.0, 5.0)
    }
}