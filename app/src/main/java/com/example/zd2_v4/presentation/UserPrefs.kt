package com.example.zd2_v4.presentation

import android.content.Context
import com.google.gson.Gson

data class UserData(
    val login: String,
    val password: String
)

class UserPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("organizer_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveUser(login: String, password: String) {
        val user = UserData(login.trim(), password.trim())
        val json = gson.toJson(user)
        prefs.edit().putString("user_json", json).apply()
    }

    fun getUser(): UserData? {
        val json = prefs.getString("user_json", null) ?: return null
        return try {
            gson.fromJson(json, UserData::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun clearUser() {
        prefs.edit().remove("user_json").apply()
    }
}
