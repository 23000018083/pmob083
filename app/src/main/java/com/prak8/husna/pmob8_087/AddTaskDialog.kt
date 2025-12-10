package com.prak8.husna.pmob8_087

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.prak8.husna.pmob8_087.databinding.UploadDialogBinding
import java.text.SimpleDateFormat
import java.util.*

class AddTaskDialog(
    private val context: Context,
    private val tasksRef: DatabaseReference
) {
    fun show() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(context))

        // Menampilkan DatePickerDialog untuk memilih deadline
        dialogBinding.editTextRelease.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                context,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedCalendar = Calendar.getInstance()
                    selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    dialogBinding.editTextRelease.setText(dateFormat.format(selectedCalendar.time))
                },
                year, month, day
            )

            // Menentukan tanggal deadline (misalnya 10 Desember 2025)
            val deadlineCalendar = Calendar.getInstance()
            deadlineCalendar.set(2025, Calendar.DECEMBER, 10)  // Tanggal deadline: 10 Desember 2025

            // Membatasi tanggal yang lebih kecil dari deadline (set tanggal minimal)
            datePickerDialog.datePicker.minDate = deadlineCalendar.timeInMillis  // Set min date ke deadline

            datePickerDialog.show()
        }

        MaterialAlertDialogBuilder(context)
            .setTitle("Tambah Tugas")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { dialog, _ ->
                val title = dialogBinding.editTextTitleTask.text.toString()
                val description = dialogBinding.editTextDescription.text.toString()
                val deadline = dialogBinding.editTextRelease.text.toString()

                if (title.isEmpty() || deadline.isEmpty()) {
                    Toast.makeText(context, "Isi semua data!", Toast.LENGTH_SHORT).show()
                } else {
                    saveDataToFirebase(title, description, deadline)
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun saveDataToFirebase(title: String, description: String, deadline: String) {
        val id = tasksRef.push().key
        val newTask = Task(title, description, deadline)

        id?.let {
            tasksRef.child(it).setValue(newTask)
                .addOnSuccessListener {
                    Toast.makeText(context, "Tugas berhasil ditambah!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(context, error.message, Toast.LENGTH_SHORT).show()
                }
        }
    }
}
