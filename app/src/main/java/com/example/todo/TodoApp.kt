package com.example.todo

import android.app.Application
import androidx.room.Room
import com.example.todo.data.TodoApi
import com.example.todo.data.TodoDatabase
import com.example.todo.data.TodoRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class TodoApp : Application() {

    lateinit var repository: TodoRepository

    override fun onCreate() {
        super.onCreate()

        val database = Room.databaseBuilder(this, TodoDatabase::class.java, "todos.db").build()

        val json = Json { ignoreUnknownKeys = true }
        val api = Retrofit.Builder()
            .baseUrl("https://jsonplaceholder.typicode.com/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(TodoApi::class.java)

        repository = TodoRepository(database.todoDao(), api)
    }
}
