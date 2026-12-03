package com.example.zd2_v4.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException

class OrganizerViewModel(application: Application) : AndroidViewModel(application) {

    private val userPrefs = UserPrefs(application)

    var currentUser: UserData? = userPrefs.getUser()
        private set

    fun login(login: String, password: String): Boolean {
        val cleanLogin = login.trim()
        val cleanPassword = password.trim()

        if (cleanLogin != "Guest" || cleanPassword != "pass123") {
            return false
        }

        userPrefs.saveUser(cleanLogin, cleanPassword)
        currentUser = userPrefs.getUser()
        return true
    }

    fun logout() {
        userPrefs.clearUser()
        currentUser = null
    }

    private val taskDao = AppDataBase.getDataBase(application).taskDao()

    val tasks: StateFlow<List<TaskEntity>> = taskDao.getAllTasks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addTask(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            taskDao.insertTask(TaskEntity(title = title.trim()))
        }
    }

    fun toggleTaskDone(task: TaskEntity) {
        viewModelScope.launch {
            taskDao.updateTask(task.copy(isDone = !task.isDone))
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            taskDao.deleteTask(task)
        }
    }

    var apiStatus: String = ""
        private set

    var isLoadingApi: Boolean = false
        private set

    fun fetchRandomTaskFromApi(onComplete: (String) -> Unit) {
        viewModelScope.launch {
            isLoadingApi = true
            apiStatus = "Загрузка..."
            onComplete(apiStatus)

            try {
                val remoteTodo = RetrofitClient.api.getRandomTodo()

                taskDao.insertTask(
                    TaskEntity(
                        title = "🌐 ${remoteTodo.todo}",
                        isDone = remoteTodo.completed
                    )
                )
                apiStatus = "Добавлено из сети!"
            } catch (e: HttpException) {
                apiStatus = "HTTP ошибка: ${e.code()}"
            } catch (e: Exception) {
                apiStatus = "Ошибка: ${e.javaClass.simpleName}"
            } finally {
                isLoadingApi = false
                onComplete(apiStatus)
            }
        }
    }
}
