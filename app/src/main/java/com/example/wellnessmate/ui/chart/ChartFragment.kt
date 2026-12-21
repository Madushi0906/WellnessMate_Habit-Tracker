package com.example.wellnessmate.ui.chart

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.example.wellnessmate.databinding.FragmentChartBinding
import androidx.fragment.app.activityViewModels
import com.example.wellnessmate.ui.habits.HabitViewModel
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import android.graphics.Color

class ChartFragment : Fragment() {

    private var _binding: FragmentChartBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ChartViewModel
    private val habitViewModel: HabitViewModel by activityViewModels()

    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: android.view.ViewGroup?,
        savedInstanceState: Bundle?
    ): android.view.View {
        _binding = FragmentChartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: android.view.View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(this).get(ChartViewModel::class.java)

        viewModel.moodScores.observe(viewLifecycleOwner) { moodScores ->
            val entries = moodScores.mapIndexed { index, score ->
                Entry(index.toFloat(), score.toFloat())
            }

            val dataSet = LineDataSet(entries, "Mood Trend")
            binding.lineChart.data = LineData(dataSet)
            binding.lineChart.invalidate()
        }

        // Observe habits and update pie chart (Completed vs Remaining)
        val updatePie: () -> Unit = {
            val total = habitViewModel.habits.value?.size ?: 0
            val done = habitViewModel.completedHabits.value?.size ?: 0
            val remaining = (total - done).coerceAtLeast(0)

            val entries = mutableListOf<PieEntry>()
            if (total == 0) {
                entries.add(PieEntry(1f, "No Habits"))
            } else {
                if (done > 0) entries.add(PieEntry(done.toFloat(), "Completed"))
                if (remaining > 0) entries.add(PieEntry(remaining.toFloat(), "Remaining"))
            }

            val dataSet = PieDataSet(entries, "Today's Habits")
            dataSet.colors = listOf(Color.parseColor("#2E7D32"), Color.parseColor("#BDBDBD"))
            dataSet.valueTextColor = Color.DKGRAY
            dataSet.valueTextSize = 12f

            binding.habitPieChart.description.isEnabled = false
            binding.habitPieChart.isDrawHoleEnabled = true
            binding.habitPieChart.setHoleColor(Color.TRANSPARENT)
            binding.habitPieChart.legend.isEnabled = true
            binding.habitPieChart.setUsePercentValues(true)

            binding.habitPieChart.data = PieData(dataSet)
            binding.habitPieChart.invalidate()
            binding.habitPieChart.animateY(600)
        }

        habitViewModel.habits.observe(viewLifecycleOwner) { updatePie() }
        habitViewModel.completedHabits.observe(viewLifecycleOwner) { updatePie() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
