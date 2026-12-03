package com.example.zd2_v4.presentation

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.zd2_v4.R
import kotlinx.coroutines.launch

class TaskListActivity : AppCompatActivity() {

    private val vm: OrganizerViewModel by viewModels()
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_list)

        val btnFetchApi = findViewById<Button>(R.id.btnFetchApi)
        val btnGoToAdd = findViewById<Button>(R.id.btnGoToAdd)
        val rvTasks = findViewById<RecyclerView>(R.id.rvTasks)

        rvTasks.layoutManager = LinearLayoutManager(this)

        adapter = TaskAdapter(
            onToggleDone = { task -> vm.toggleTaskDone(task) },
            onDelete = { task -> vm.deleteTask(task) }
        )
        rvTasks.adapter = adapter

        lifecycleScope.launch {
            vm.tasks.collect { list ->
                adapter.submitList(list)
            }
        }

        btnFetchApi.setOnClickListener {
            if (!vm.isLoadingApi) {
                vm.fetchRandomTaskFromApi { status ->
                    Toast.makeText(this, status, Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnGoToAdd.setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }
    }
}

class TaskAdapter(
    private val onToggleDone: (TaskEntity) -> Unit,
    private val onDelete: (TaskEntity) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private var items: List<TaskEntity> = emptyList()

    fun submitList(newList: List<TaskEntity>) {
        items = newList
        notifyDataSetChanged()
    }

    class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cbDone: CheckBox = view.findViewById(R.id.cbDone)
        val tvTitle: TextView = view.findViewById(R.id.tvTaskTitle)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDeleteTask)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = items[position]
        holder.tvTitle.text = task.title

        holder.cbDone.setOnCheckedChangeListener(null)
        holder.cbDone.isChecked = task.isDone

        if (task.isDone) {
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        holder.cbDone.setOnCheckedChangeListener { _, _ ->
            onToggleDone(task)
        }

        holder.btnDelete.setOnClickListener {
            onDelete(task)
        }
    }

    override fun getItemCount(): Int = items.size
}
