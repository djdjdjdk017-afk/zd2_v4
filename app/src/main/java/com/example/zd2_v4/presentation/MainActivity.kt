package com.example.zd2_v4.presentation

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.zd2_v4.R

class MainActivity : AppCompatActivity() {

    private val vm: OrganizerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        vm.currentUser?.let { savedUser ->
            etLogin.setText(savedUser.login)
        }

        btnLogin.setOnClickListener {
            val login = etLogin.text.toString()
            val pass = etPassword.text.toString()

            when {
                login.isBlank() || pass.isBlank() -> {
                    Toast.makeText(this, "Заполните все поля!", Toast.LENGTH_SHORT).show()
                }
                vm.login(login, pass) -> {
                    startActivity(Intent(this, MenuActivity::class.java))
                    finish()
                }
                else -> {
                    Toast.makeText(this, "Неверный логин или пароль!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
