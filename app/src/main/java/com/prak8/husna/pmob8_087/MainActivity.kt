package com.prak8.husna.pmob8_087

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.prak8.husna.pmob8_087.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var rvTasks: RecyclerView
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var tasksRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inisialisasi RecyclerView dan adapter
        rvTasks = findViewById(R.id.rvTasks)
        rvTasks.layoutManager = LinearLayoutManager(this)

        // Inisialisasi referensi Firebase untuk "tasks"
        tasksRef = FirebaseDatabase.getInstance().getReference("tasks")

        // Ambil tugas dari Firebase
        fetchTasks()

        // Aksi tombol Floating Action Button untuk menambahkan tugas
        findViewById<FloatingActionButton>(R.id.fabAddTasks).setOnClickListener {
            val addTaskDialog = AddTaskDialog(this, tasksRef)
            addTaskDialog.show()
        }
    }

    // Fungsi untuk mengambil tugas dari Firebase dan menetapkan ID
    private fun fetchTasks() {
        tasksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val tasks = mutableListOf<Task>()
                for (data in snapshot.children) {
                    val task = data.getValue(Task::class.java)
                    task?.let {
                        it.id = data.key // Menetapkan ID berdasarkan key dari Firebase
                        tasks.add(it)
                    }
                }

                // Menetapkan adapter untuk RecyclerView
                taskAdapter = TaskAdapter(tasks) { task -> deleteTask(task) }
                rvTasks.adapter = taskAdapter

                // Menampilkan empty state atau not found jika tidak ada data
                val emptyStateLayout = findViewById<LinearLayout>(R.id.layoutEmptyState)
                if (tasks.isEmpty()) {
                    emptyStateLayout.visibility = View.VISIBLE
                    rvTasks.visibility = View.GONE
                } else {
                    emptyStateLayout.visibility = View.GONE
                    rvTasks.visibility = View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error: ${error.message}", Toast.LENGTH_SHORT)
                    .show()
            }
        })
    }

    // Fungsi untuk menghapus tugas dari Firebase berdasarkan ID
    private fun deleteTask(task: Task) {
        task.id?.let {
            tasksRef.child(it).removeValue()
                .addOnSuccessListener {
                    Toast.makeText(this, "Tugas berhasil dihapus!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { error ->
                    Toast.makeText(this, error.message, Toast.LENGTH_SHORT).show()
                }
        } ?: Toast.makeText(this, "ID Tugas tidak ditemukan!", Toast.LENGTH_SHORT).show()
    }
}
