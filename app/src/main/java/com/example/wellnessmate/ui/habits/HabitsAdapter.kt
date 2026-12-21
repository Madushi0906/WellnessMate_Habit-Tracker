package com.example.wellnessmate.ui.habits

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.wellnessmate.R
import com.google.android.material.snackbar.Snackbar

class HabitsAdapter(private val viewModel: HabitViewModel) :
    RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {

    private var habits: List<String> = emptyList()

    fun setHabits(newHabits: List<String>) {
        habits = newHabits
        notifyDataSetChanged()
    }

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val checkBox: CheckBox = itemView.findViewById(R.id.habitCheckBox)
        val editBtn: ImageButton = itemView.findViewById(R.id.editButton)
        val deleteBtn: ImageButton = itemView.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val habit = habits[position]
        holder.checkBox.text = habit
        holder.checkBox.isChecked = viewModel.isHabitCompleted(habit)

        holder.checkBox.setOnCheckedChangeListener { _, _ ->
            viewModel.toggleHabitCompletion(habit)
        }

        holder.deleteBtn.setOnClickListener {
            viewModel.removeHabit(habit)
            Snackbar.make(holder.itemView, "\"$habit\" deleted", Snackbar.LENGTH_SHORT).show()
        }

        holder.editBtn.setOnClickListener {
            showEditHabitDialog(holder.itemView, habit, position)
        }
    }

    override fun getItemCount(): Int = habits.size

    private fun showEditHabitDialog(view: View, habit: String, position: Int) {
        val dialogView = LayoutInflater.from(view.context).inflate(R.layout.dialog_add_habit, null)
        val editText = dialogView.findViewById<EditText>(R.id.habitEditText)
        val addButton = dialogView.findViewById<Button>(R.id.addButton)
        val cancelButton = dialogView.findViewById<Button>(R.id.cancelButton)

        // Set dialog title to "Edit Habit" and prefill with current habit name
        editText.setText(habit)
        addButton.text = "Update"

        val dialog = AlertDialog.Builder(view.context)
            .setTitle("Edit Habit")
            .setView(dialogView)
            .create()

        addButton.setOnClickListener {
            val newHabitName = editText.text.toString().trim()
            if (newHabitName.isNotEmpty()) {
                viewModel.updateHabit(habit, newHabitName)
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