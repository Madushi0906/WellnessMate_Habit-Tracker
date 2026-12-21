package com.example.wellnessmate.ui.mood

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Toast
import android.widget.GridLayout
import android.view.Gravity
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.example.wellnessmate.databinding.DialogMoodBinding

class MoodDialogFragment : DialogFragment() {

    private var _binding: DialogMoodBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MoodViewModel
    private var selectedMood: String? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogMoodBinding.inflate(LayoutInflater.from(context))
        viewModel = ViewModelProvider(requireActivity()).get(MoodViewModel::class.java)

        val builder = AlertDialog.Builder(requireContext())
        builder.setView(binding.root)

        // Create mood selection dynamically with TextViews
        val moods = listOf("Ecstatic", "Happy", "Neutral", "Sad", "Crying", "Angry", "Tired", "Loved", "Anxious", "Confused")
        val emojis = listOf("😀", "🙂", "😐", "🙁", "😢", "😡", "😴", "🤗", "😰", "🤔")
        val moodContainer = binding.moodGrid

        moods.forEachIndexed { index, mood ->
            val textView = TextView(context).apply {
                text = emojis[index]
                textSize = 32f
                gravity = Gravity.CENTER
                setPadding(16, 16, 16, 16)
                setOnClickListener { selectedMood = mood; updateSelection(this) }
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                }
            }
            moodContainer.addView(textView)
        }

        // Save mood
        binding.saveMood.setOnClickListener {
            selectedMood?.let {
                val note = binding.moodNote.text.toString()
                viewModel.addMoodEntry(it, note)
                Toast.makeText(requireContext(), "Mood saved!", Toast.LENGTH_SHORT).show()
                dismiss()
            } ?: Toast.makeText(requireContext(), "Please select a mood", Toast.LENGTH_SHORT).show()
        }

        // Cancel
        binding.cancelMood.setOnClickListener {
            dismiss()
        }

        return builder.create()
    }

    private fun updateSelection(selectedView: TextView) {
        binding.moodGrid?.let { container ->
            for (i in 0 until container.childCount) {
                val view = container.getChildAt(i) as? TextView
                view?.setBackgroundResource(android.R.color.transparent)
            }
        }
        selectedView.setBackgroundResource(android.R.color.holo_blue_light)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}