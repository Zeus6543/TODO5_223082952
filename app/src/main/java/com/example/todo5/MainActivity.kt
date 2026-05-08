package com.example.todo5

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TaskAdapter
    private lateinit var btnAdd: Button
    private val tasks = mutableListOf<Task>()
    private val api = RetrofitClient.instance

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        btnAdd       = findViewById(R.id.btnAddTask)

        adapter = TaskAdapter(tasks,
            onEdit   = { task -> showEditDialog(task) },
            onDelete = { task -> deleteTask(task) },
            onToggle = { task -> toggleTask(task) }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        btnAdd.setOnClickListener { showAddDialog() }
        loadTasks()
    }

    private fun loadTasks() {
        lifecycleScope.launch {
            try {
                val response = api.getAllTasks()
                if (response.isSuccessful) {
                    tasks.clear()
                    response.body()?.let { tasks.addAll(it) }
                    adapter.notifyDataSetChanged()
                } else {
                    toast("Failed to load tasks")
                }
            } catch (e: Exception) {
                toast("Network error: ${e.message}")
            }
        }
    }

    private fun showAddDialog() {
        val view      = layoutInflater.inflate(R.layout.dialog_task, null)
        val etTitle   = view.findViewById<EditText>(R.id.etTitle)
        val etDesc    = view.findViewById<EditText>(R.id.etDescription)
        val btnLow    = view.findViewById<Button>(R.id.btnLow)
        val btnMedium = view.findViewById<Button>(R.id.btnMedium)
        val btnHigh   = view.findViewById<Button>(R.id.btnHigh)

        var selectedPriority = "low"

        fun resetButtons() {
            btnLow.backgroundTintList    = android.content.res.ColorStateList.valueOf(Color.parseColor("#333355"))
            btnMedium.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#333355"))
            btnHigh.backgroundTintList   = android.content.res.ColorStateList.valueOf(Color.parseColor("#333355"))
        }

        btnLow.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#2DC653"))

        btnLow.setOnClickListener {
            resetButtons()
            btnLow.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#2DC653"))
            selectedPriority = "low"
        }
        btnMedium.setOnClickListener {
            resetButtons()
            btnMedium.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#F77F00"))
            selectedPriority = "medium"
        }
        btnHigh.setOnClickListener {
            resetButtons()
            btnHigh.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#E63946"))
            selectedPriority = "high"
        }

        AlertDialog.Builder(this)
            .setTitle("Add New Task")
            .setView(view)
            .setPositiveButton("Add") { _, _ ->
                val title = etTitle.text.toString().trim()
                val desc  = etDesc.text.toString().trim()
                if (title.isEmpty()) { toast("Title cannot be empty"); return@setPositiveButton }
                createTask(Task(title = title, description = desc, priority = selectedPriority))
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun createTask(task: Task) {
        lifecycleScope.launch {
            try {
                val response = api.createTask(task = task)
                if (response.isSuccessful) {
                    toast("Task added!")
                    loadTasks()
                } else {
                    toast("Error creating task")
                }
            } catch (e: Exception) {
                toast("Network error: ${e.message}")
            }
        }
    }

    private fun showEditDialog(task: Task) {
        val view      = layoutInflater.inflate(R.layout.dialog_task, null)
        val etTitle   = view.findViewById<EditText>(R.id.etTitle)
        val etDesc    = view.findViewById<EditText>(R.id.etDescription)
        val btnLow    = view.findViewById<Button>(R.id.btnLow)
        val btnMedium = view.findViewById<Button>(R.id.btnMedium)
        val btnHigh   = view.findViewById<Button>(R.id.btnHigh)

        etTitle.setText(task.title)
        etDesc.setText(task.description)

        var selectedPriority = task.priority

        fun resetButtons() {
            btnLow.backgroundTintList    = android.content.res.ColorStateList.valueOf(Color.parseColor("#333355"))
            btnMedium.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#333355"))
            btnHigh.backgroundTintList   = android.content.res.ColorStateList.valueOf(Color.parseColor("#333355"))
        }

        resetButtons()
        when (task.priority) {
            "low"    -> btnLow.backgroundTintList    = android.content.res.ColorStateList.valueOf(Color.parseColor("#2DC653"))
            "medium" -> btnMedium.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#F77F00"))
            "high"   -> btnHigh.backgroundTintList   = android.content.res.ColorStateList.valueOf(Color.parseColor("#E63946"))
        }

        btnLow.setOnClickListener {
            resetButtons()
            btnLow.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#2DC653"))
            selectedPriority = "low"
        }
        btnMedium.setOnClickListener {
            resetButtons()
            btnMedium.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#F77F00"))
            selectedPriority = "medium"
        }
        btnHigh.setOnClickListener {
            resetButtons()
            btnHigh.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#E63946"))
            selectedPriority = "high"
        }

        AlertDialog.Builder(this)
            .setTitle("Edit Task")
            .setView(view)
            .setPositiveButton("Save") { _, _ ->
                val title = etTitle.text.toString().trim()
                val desc  = etDesc.text.toString().trim()
                if (title.isEmpty()) { toast("Title cannot be empty"); return@setPositiveButton }
                updateTask(task.copy(title = title, description = desc, priority = selectedPriority))
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateTask(task: Task) {
        lifecycleScope.launch {
            try {
                val response = api.updateTask(task = task)
                if (response.isSuccessful) {
                    toast("Task updated!")
                    loadTasks()
                } else {
                    toast("Error updating task")
                }
            } catch (e: Exception) {
                toast("Network error: ${e.message}")
            }
        }
    }

    private fun deleteTask(task: Task) {
        AlertDialog.Builder(this)
            .setTitle("Delete Task")
            .setMessage("Are you sure you want to delete \"${task.title}\"?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val response = api.deleteTask(id = task.id)
                        if (response.isSuccessful) {
                            toast("Task deleted")
                            loadTasks()
                        } else {
                            toast("Error deleting task")
                        }
                    } catch (e: Exception) {
                        toast("Network error: ${e.message}")
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun toggleTask(task: Task) {
        val toggled = task.copy(isDone = if (task.isDone == 0) 1 else 0)
        lifecycleScope.launch {
            try {
                val response = api.toggleTask(task = toggled)
                if (response.isSuccessful) { loadTasks() }
            } catch (e: Exception) {
                toast("Network error: ${e.message}")
            }
        }
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}

class TaskAdapter(
    private val tasks:    List<Task>,
    private val onEdit:   (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
    private val onToggle: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle:     TextView    = view.findViewById(R.id.tvTitle)
        val tvDesc:      TextView    = view.findViewById(R.id.tvDescription)
        val tvPriority:  TextView    = view.findViewById(R.id.tvPriority)
        val priorityBar: View        = view.findViewById(R.id.priorityBar)
        val cbDone:      CheckBox    = view.findViewById(R.id.cbDone)
        val btnEdit:     ImageButton = view.findViewById(R.id.btnEdit)
        val btnDel:      ImageButton = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(v)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.tvTitle.text = task.title
        holder.tvDesc.text  = task.description

        val color = when (task.priority) {
            "high"   -> Color.parseColor("#E63946")
            "medium" -> Color.parseColor("#F77F00")
            else     -> Color.parseColor("#2DC653")
        }
        val label = when (task.priority) {
            "high"   -> "HIGH"
            "medium" -> "MEDIUM"
            else     -> "LOW"
        }

        holder.tvPriority.text = label
        holder.tvPriority.backgroundTintList = android.content.res.ColorStateList.valueOf(color)
        holder.priorityBar.setBackgroundColor(color)

        holder.cbDone.isChecked = task.isDone == 1
        holder.cbDone.setOnCheckedChangeListener(null)
        holder.cbDone.setOnCheckedChangeListener { _, _ -> onToggle(task) }
        holder.btnEdit.setOnClickListener  { onEdit(task) }
        holder.btnDel.setOnClickListener   { onDelete(task) }
    }

    override fun getItemCount() = tasks.size
}