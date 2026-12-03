package com.example.zd2_v4.presentation

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.zd2_v4.R

class AddTaskActivity : AppCompatActivity() {

    private val vm: OrganizerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        val etTaskTitle = findViewById<EditText>(R.id.etTaskTitle)
        val btnSaveTask = findViewById<Button>(R.id.btnSaveTask)

        btnSaveTask.setOnClickListener {
            val title = etTaskTitle.text.toString()
            if (title.isBlank()) {
                Toast.makeText(this, "Введите текст задачи!", Toast.LENGTH_SHORT).show()
            } else {
                vm.addTask(title)
                Toast.makeText(this, "Задача добавлена!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
