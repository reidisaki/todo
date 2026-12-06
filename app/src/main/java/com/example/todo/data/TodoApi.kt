package com.example.todo.data

import kotlinx.serialization.Serializable
import retrofit2.http.GET

interface TodoApi {

    @GET("todos")
    suspend fun getTodos(): List<TodoDto>
}

@Serializable
data class TodoDto(
    val id: Long,
    val title: String,
    val completed: Boolean,
)
