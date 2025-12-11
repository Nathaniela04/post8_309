package com.example.prakpmob8

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.prakpmob8.databinding.ActivityMainBinding
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TaskAdapter
    private lateinit var tasksRef: DatabaseReference
    private val taskList = mutableListOf<Task>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Firebase reference
        tasksRef = FirebaseDatabase.getInstance().getReference("tasks")

        // Adapter
        adapter = TaskAdapter(
            taskList,
            onDelete = { task -> deleteTask(task) },
            onEdit = { task -> editTask(task) },
            onCheck = { task, done -> updateCheck(task, done) }
        )

        // Recycler setup
        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter

        // FAB add task
        binding.fabAddTask.setOnClickListener {
            AddTaskDialog(this, tasksRef).show()
        }

        // Load / listen data
        listenTasks()
    }

    private fun listenTasks() {
        tasksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val tmp = mutableListOf<Task>()
                for (child in snapshot.children) {
                    val t = child.getValue(Task::class.java)
                    if (t != null) tmp.add(t)
                }

                // Sort: unfinished first
                tmp.sortWith(compareBy({ it.done }, { it.deadline ?: "" }))

                // Apply to list
                taskList.clear()
                taskList.addAll(tmp)
                adapter.notifyDataSetChanged()

                // 🔥 SHOW / HIDE empty layout
                if (taskList.isEmpty()) {
                    binding.layoutEmpty.visibility = View.VISIBLE
                    binding.rvTasks.visibility = View.GONE
                } else {
                    binding.layoutEmpty.visibility = View.GONE
                    binding.rvTasks.visibility = View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) { }
        })
    }

    private fun deleteTask(task: Task) {
        task.id?.let { tasksRef.child(it).removeValue() }
    }

    private fun editTask(task: Task) {
        EditTaskDialog(this, tasksRef, task).show()
    }

    private fun updateCheck(task: Task, done: Boolean) {
        task.id?.let { tasksRef.child(it).child("done").setValue(done) }
    }
}
