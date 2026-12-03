package com.example.zd2_v4.presentation

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.zd2_v4.R

class MenuActivity : AppCompatActivity() {

    private val vm: OrganizerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val btnOpenTasks = findViewById<Button>(R.id.btnOpenTasks)
        val btnOpenAddTask = findViewById<Button>(R.id.btnOpenAddTask)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        val userName = vm.currentUser?.login ?: "Гость"
        tvWelcome.text = "Привет, $userName!"

        btnOpenTasks.setOnClickListener {
            startActivity(Intent(this, TaskListActivity::class.java))
        }

        btnOpenAddTask.setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }

        btnLogout.setOnClickListener {
            vm.logout()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}
