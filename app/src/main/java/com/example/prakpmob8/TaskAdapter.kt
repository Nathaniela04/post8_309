package com.example.prakpmob8

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.prakpmob8.databinding.ItemTaskBinding

class TaskAdapter(
    private val tasks: MutableList<Task>,
    private val onDelete: (Task) -> Unit,
    private val onEdit: (Task) -> Unit,
    private val onCheck: (Task, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val t = tasks[position]

        // tampilkan data (jika null -> empty string)
        holder.binding.textTitle.text = t.title ?: ""
        holder.binding.textDesc.text = t.description ?: ""
        holder.binding.textDeadline.text = t.deadline ?: ""

        // prevent triggering listener during bind
        holder.binding.checkDone.setOnCheckedChangeListener(null)
        holder.binding.checkDone.isChecked = t.done

        holder.binding.btnDelete.setOnClickListener { onDelete(t) }
        holder.binding.btnEdit.setOnClickListener { onEdit(t) }

        holder.binding.checkDone.setOnCheckedChangeListener { _, checked ->
            onCheck(t, checked)
        }
    }

    override fun getItemCount(): Int = tasks.size

    fun setData(newList: List<Task>) {
        tasks.clear()
        tasks.addAll(newList)
        notifyDataSetChanged()
    }
}
