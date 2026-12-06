package com.example.todo.ui

import app.cash.turbine.test
import com.example.todo.data.Todo
import com.example.todo.data.TodoRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TodoViewModelTest {

    private val repository = mockk<TodoRepository>(relaxed = true)
    private val todo = Todo(1, "Walk the dog")
    private lateinit var viewModel: TodoViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        every { repository.todos } returns flowOf(listOf(todo))
        viewModel = TodoViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `shows the todos from the repository`() {
        assertEquals(listOf(todo), viewModel.uiState.value.todos)
    }

    @Test
    fun `adds a todo with the trimmed name`() {
        viewModel.addTodo("  Buy milk  ")

        coVerify { repository.add("Buy milk") }
    }

    @Test
    fun `ignores a blank name`() {
        viewModel.addTodo("   ")

        coVerify(exactly = 0) { repository.add(any()) }
    }

    @Test
    fun `checking a todo saves it as completed`() {
        viewModel.setCompleted(todo, true)

        coVerify { repository.update(todo.copy(completed = true)) }
    }

    @Test
    fun `deleting a todo deletes it from the repository`() {
        viewModel.deleteTodo(todo)

        coVerify { repository.delete(todo) }
    }

    @Test
    fun `successful fetch clears loading and error`() = runTest {
        coEvery {
            repository.fetchDemoTodos()

        } coAnswers {
            delay(1000)
            true
        }

        viewModel.uiState.test {
            assertFalse(awaitItem().isLoading)
            viewModel.fetchDemoTodos()
            assertTrue(awaitItem().isLoading)

            assertFalse(awaitItem().isLoading)
        }
    }

    @Test
    fun `isLoading is true while the fetch is running`() = runTest {
        coEvery { repository.fetchDemoTodos() } coAnswers {
            delay(1000)
            true
        }

        viewModel.uiState.test {
            assertFalse(awaitItem().isLoading)
            viewModel.fetchDemoTodos()
            assertTrue(awaitItem().isLoading)
            assertFalse(awaitItem().isLoading)
        }
    }

    @Test
    fun `failed fetch sets fetchFailed until the error is shown`() = runTest {
        coEvery { repository.fetchDemoTodos() } coAnswers {
            delay(1000)
            false
        }

        viewModel.uiState.test {
            // initial call from setup
            assertFalse(awaitItem().isLoading)

            //make call wait 1 second
            viewModel.fetchDemoTodos()
            //fetchFailed  initially defaulted to false
            assertFalse(awaitItem().fetchFailed)
            //after the 1 second it comes back failed
            assertTrue(awaitItem().fetchFailed)
            viewModel.errorShown()
            //reset this to false
            assertFalse(awaitItem().fetchFailed)
        }
    }
}
