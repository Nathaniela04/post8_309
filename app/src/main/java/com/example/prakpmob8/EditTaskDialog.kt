package com.example.prakpmob8

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.example.prakpmob8.databinding.UploadDialogBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.*

class EditTaskDialog(
    private val context: Context,
    private val tasksRef: DatabaseReference,
    private val oldTask: Task
) {

    fun show() {
        val binding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        binding.editTextTaskTitle.setText(oldTask.title ?: "")
        binding.editTextTaskDesc.setText(oldTask.description ?: "")
        binding.editTextDeadline.setText(oldTask.deadline ?: "")

        binding.editTextDeadline.setOnClickListener {
            val cal = Calendar.getInstance()
            val dialog = DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    val sel = Calendar.getInstance()
                    sel.set(year, month, dayOfMonth)
                    val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    binding.editTextDeadline.setText(fmt.format(sel.time))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            )
            dialog.datePicker.minDate = System.currentTimeMillis() - 1000
            dialog.show()
        }

        MaterialAlertDialogBuilder(context)
            .setTitle("Edit Tugas")
            .setView(binding.root)
            .setPositiveButton("Simpan") { _, _ ->
                val title = binding.editTextTaskTitle.text.toString().trim()
                val desc = binding.editTextTaskDesc.text.toString().trim()
                val deadline = binding.editTextDeadline.text.toString().trim()

                if (title.isEmpty()) {
                    binding.editTextTaskTitle.error = "Judul wajib diisi!"
                    Toast.makeText(context, "Judul wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (deadline.isEmpty()) {
                    binding.editTextDeadline.error = "Deadline wajib diisi!"
                    Toast.makeText(context, "Deadline wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val updated = Task(
                    id = oldTask.id,
                    title = title,
                    description = desc,
                    deadline = deadline,
                    done = oldTask.done
                )

                tasksRef.child(oldTask.id!!).setValue(updated)
                    .addOnSuccessListener {
                        Toast.makeText(context, "Perubahan disimpan", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(context, "Gagal: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
