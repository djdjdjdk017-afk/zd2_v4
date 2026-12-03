package com.example.zd2_v4.presentation

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers

data class RemoteTodoResponse(
    val id: Int,
    val todo: String,
    val completed: Boolean,
    val userId: Int
)

interface TodoApiService {
    @Headers("User-Agent: Mozilla/5.0")
    @GET("todos/random")
    suspend fun getRandomTodo(): RemoteTodoResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://dummyjson.com"

    val api: TodoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TodoApiService::class.java)
    }
}
