package com.sucy.mytodoapp

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.sucy.mytodoapp.FirebaseHelper
import com.sucy.mytodoapp.Task
import com.sucy.mytodoapp.databinding.ActivityMainBinding
import com.sucy.mytodoapp.NotificationHelper
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.EventListener

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TaskAdapter
    private val tasks = mutableListOf<Task>()
    private var listener: ListenerRegistration? = null

    private val USE_FIRESTORE = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NotificationHelper.createChannel(this)

        adapter = TaskAdapter(tasks, onEdit = { t -> openEditDialog(t) }, onDelete = { t -> deleteTask(t) }, onToggle = { t -> toggleTask(t) })
        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter

        binding.fabAdd.setOnClickListener { openAddDialog() }
        binding.emptyState.visibility = View.GONE

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 99)
        }


        if (USE_FIRESTORE) {
            observeTasksFirestore()
        } else {
            // TODO: implement Retrofit list fetch & updates
        }
    }

    private fun observeTasksFirestore() {
        listener = FirebaseHelper.getTasksQuery().addSnapshotListener(EventListener { snapshot, e ->
            if (e != null) return@EventListener
            if (snapshot != null) {
                tasks.clear()
                for (doc in snapshot.documents) {
                    val t = doc.toObject(Task::class.java)
                    t?.id = doc.id
                    if (t != null) tasks.add(t)
                }
                tasks.sortWith(compareBy<Task> { it.completed }.thenByDescending { it.createdAt as Comparable<*>? })
                adapter.setData(tasks)
                binding.emptyState.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
            }
        })
    }

    private fun openAddDialog() {
        val dlg = AddEditTaskDialog(null, onSave = { task ->
            if (USE_FIRESTORE) {
                FirebaseHelper.addTask(task, onSuccess = {}, onError = { it.printStackTrace() })
            } else {
                // call Retrofit add
            }
        }, onCancel = {})
        dlg.show(supportFragmentManager, "add")
    }

    private fun openEditDialog(task: Task) {
        val dlg = AddEditTaskDialog(task, onSave = { t ->
            if (USE_FIRESTORE) {
                FirebaseHelper.updateTask(t, onSuccess = {
                    NotificationHelper.show(this, 1001, "Tugas Diperbarui", "Tugas '${t.title}' diperbarui")
                }, onError = { it.printStackTrace() })
            } else {
                // Retrofit update
            }
        }, onCancel = {})
        dlg.show(supportFragmentManager, "edit")
    }

    private fun deleteTask(task: Task) {
        if (USE_FIRESTORE) {
            FirebaseHelper.deleteTask(task.id, onSuccess = {
                NotificationHelper.show(this, 1002, "Tugas Dihapus", "Tugas '${task.title}' dihapus")
            }, onError = { it.printStackTrace() })
        } else {
            // Retrofit delete
        }
    }

    private fun toggleTask(task: Task) {
        if (USE_FIRESTORE) {
            FirebaseHelper.updateTask(task, onSuccess = {}, onError = { it.printStackTrace() })
        } else {
            // Retrofit update completed flag
        }
    }

    override fun onDestroy() {
        listener?.remove()
        super.onDestroy()
    }
}
