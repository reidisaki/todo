package com.example.todo.data

import kotlinx.coroutines.flow.Flow
import kotlin.coroutines.cancellation.CancellationException

class TodoRepository(
    private val todoDao: TodoDao,
    private val todoApi: TodoApi,
) {

    val todos: Flow<List<Todo>> = todoDao.getTodos()

    suspend fun add(name: String) {
        todoDao.insert(Todo(name = name))
    }

    suspend fun update(todo: Todo) {
        todoDao.update(todo)
    }

    suspend fun delete(todo: Todo) {
        todoDao.delete(todo)
    }

    suspend fun fetchDemoTodos(): Boolean {
        val demoTodos = try {
            todoApi.getTodos()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            //log exception here
            return false
        }

        todoDao.insertAll(
            demoTodos.map { Todo(name = it.title, completed = it.completed, remoteId = it.id) }
        )
        return true
    }
}
