package com.example.wellnessmate.ui.mood

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessmate.databinding.ItemMoodEntryBinding
import java.text.SimpleDateFormat
import java.util.Locale

class MoodAdapter(private val entries: List<MoodEntry>) : RecyclerView.Adapter<MoodAdapter.ViewHolder>() {

    class ViewHolder(private val binding: ItemMoodEntryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(entry: MoodEntry) {
            binding.moodEmoji.text = MoodUtils.getEmojiForMood(entry.mood)
            binding.moodDate.text = SimpleDateFormat("EEE, MMM dd, hh:mm a", Locale.getDefault()).format(entry.date)
            binding.moodNote.text = entry.note
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMoodEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(entries[position])
    }

    override fun getItemCount(): Int = entries.size
}