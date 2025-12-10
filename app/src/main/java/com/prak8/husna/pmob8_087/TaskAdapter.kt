package com.prak8.husna.pmob8_087

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.prak8.husna.pmob8_087.databinding.ItemTaskBinding

class TaskAdapter(private val tasks: List<Task>, private val onDeleteClick: (Task) -> Unit) :
    RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task, onDeleteClick: (Task) -> Unit) {
            // Pastikan data di-bind dengan benar ke tampilan
            binding.tvTaskTitle.text = task.title        // Bind task title ke tvTaskTitle
            binding.tvTaskDescription.text = task.description // Bind task description ke tvTaskDescription
            binding.tvTaskDate.text = task.deadline      // Bind task deadline ke tvTaskDate

            // Handle delete button click
            binding.btnDeleteTask.setOnClickListener {
                onDeleteClick(task)  // Call onDeleteClick jika tombol hapus diklik
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.bind(task, onDeleteClick)
    }

    override fun getItemCount() = tasks.size
}

