package com.example.wellnessmate.ui.mood

object MoodUtils {
    fun getEmojiForMood(mood: String): String {
        return when (mood.lowercase()) {
            "ecstatic" -> "😀"
            "happy" -> "🙂"
            "neutral" -> "😐"
            "sad" -> "🙁"
            "crying" -> "😢"
            "angry" -> "😡"
            "tired" -> "😴"
            "loved" -> "🤗"
            "anxious" -> "😰"
            "confused" -> "🤔"
            else -> "😐" // Fallback
        }
    }
}