package com.example.todo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.todo.TodoApp
import com.example.todo.data.Todo
import com.example.todo.data.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TodoUiState(
    val todos: List<Todo> = emptyList(),
    val isLoading: Boolean = false,
    val fetchFailed: Boolean = false,
)

class TodoViewModel(private val repository: TodoRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(TodoUiState())
    val uiState: StateFlow<TodoUiState> = _uiState

    init {
        viewModelScope.launch {
            repository.todos.collect { todos ->
                _uiState.update { it.copy(todos) }
            }
        }
    }

    fun addTodo(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return

        viewModelScope.launch {
            repository.add(trimmed)
        }
    }

    fun setCompleted(todo: Todo, completed: Boolean) {
        viewModelScope.launch {
            repository.update(todo.copy(completed = completed))
        }
    }

    fun deleteTodo(todo: Todo) {
        viewModelScope.launch {
            repository.delete(todo)
        }
    }

    fun fetchDemoTodos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, fetchFailed = false) }
            val success = repository.fetchDemoTodos()
            _uiState.update { it.copy(isLoading = false, fetchFailed = !success) }
        }
    }

    fun errorShown() {
        _uiState.update { it.copy(fetchFailed = false) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                TodoViewModel((this[APPLICATION_KEY] as TodoApp).repository)
            }
        }
    }
}
