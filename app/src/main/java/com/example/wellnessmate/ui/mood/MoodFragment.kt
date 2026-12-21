package com.example.wellnessmate.ui.mood

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wellnessmate.databinding.FragmentMoodBinding
import java.text.SimpleDateFormat
import java.util.Locale

class MoodFragment : Fragment() {

    private var _binding: FragmentMoodBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MoodViewModel
    private lateinit var adapter: MoodAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(requireActivity()).get(MoodViewModel::class.java)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.moodList.layoutManager = LinearLayoutManager(context)
        adapter = MoodAdapter(emptyList())
        binding.moodList.adapter = adapter

        viewModel.moodEntries.observe(viewLifecycleOwner) { entries ->
            adapter = MoodAdapter(entries)
            binding.moodList.adapter = adapter

            binding.totalEntries.text = viewModel.getTotalEntries().toString()
            val latestMood = viewModel.getLatestMood()
            if (latestMood != null) {
                binding.latestMood.text = MoodUtils.getEmojiForMood(latestMood)
            } else {
                binding.latestMood.text = ""
            }
            binding.daysTracked.text = viewModel.getDaysTracked().toString()
            binding.happyDays.text = "${viewModel.getHappyDaysLast7()}"
        }

        binding.addMoodButton.setOnClickListener {
            MoodDialogFragment().show(parentFragmentManager, "MoodDialog")
        }

        binding.shareButton.setOnClickListener {
            val entries = viewModel.moodEntries.value.orEmpty()
            if (entries.isNotEmpty()) {
                val shareText = buildString {
                    append("My Mood Journal:\n\n")
                    entries.forEach { entry ->
                        append("${SimpleDateFormat("EEE, MMM dd, hh:mm a", Locale.getDefault()).format(entry.date)} - ${MoodUtils.getEmojiForMood(entry.mood)}: ${entry.note}\n")
                    }
                }
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                startActivity(Intent.createChooser(shareIntent, "Share Mood Journal"))
            } else {
                Toast.makeText(context, "No entries to share!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}