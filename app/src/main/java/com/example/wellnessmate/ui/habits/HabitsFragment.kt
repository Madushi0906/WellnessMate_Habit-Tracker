package com.example.wellnessmate.ui.habits

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessmate.R
import com.mikhaellopez.circularprogressbar.CircularProgressBar
import android.graphics.Color

class HabitsFragment : Fragment() {

    private val viewModel: HabitViewModel by activityViewModels()
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressCircle: CircularProgressBar
    private lateinit var progressPercent: TextView
    private lateinit var progressText: TextView
    private lateinit var addHabitButton: Button
    private lateinit var adapter: HabitsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_habits, container, false)

        recyclerView = root.findViewById(R.id.habitsRecyclerView)
        progressCircle = root.findViewById(R.id.progressCircle)
        progressPercent = root.findViewById(R.id.progressPercent)
        progressText = root.findViewById(R.id.progressText)
        addHabitButton = root.findViewById(R.id.addHabitButton)

        adapter = HabitsAdapter(viewModel)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // Observers
        viewModel.habits.observe(viewLifecycleOwner) {
            adapter.setHabits(it)
            updateProgress()
        }

        viewModel.completedHabits.observe(viewLifecycleOwner) {
            adapter.notifyDataSetChanged()
            updateProgress()
        }

        addHabitButton.setOnClickListener {
            showAddHabitDialog()
        }

        return root
    }

    private fun updateProgress() {
        val percent = viewModel.getProgressPercent()
        progressCircle.setProgressWithAnimation(percent.toFloat(), 1000)
        progressPercent.text = "$percent%"
        progressText.text = viewModel.getProgressText()
    }

    private fun showAddHabitDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_habit, null)
        val editText = dialogView.findViewById<EditText>(R.id.habitEditText)
        val addButton = dialogView.findViewById<Button>(R.id.addButton)
        val cancelButton = dialogView.findViewById<Button>(R.id.cancelButton)

        val dialog = android.app.AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        addButton.setOnClickListener {
            val habitName = editText.text.toString().trim()
            if (habitName.isNotEmpty()) {
                viewModel.addHabit(habitName)
                dialog.dismiss()
            } else {
                editText.error = "Please enter a habit"
            }
        }

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}
