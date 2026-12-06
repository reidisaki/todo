package com.example.todo.data

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class TodoRepositoryTest {

    // relaxed = true: DAO calls nobody set up just do nothing.
    private val dao = mockk<TodoDao>(relaxed = true)
    private val api = mockk<TodoApi>()
    private val todo = mockk<Todo>(name = "test")
    private val repository = TodoRepository(dao, api)

    @Test
    fun `fetch saves the demo todos when the request succeeds`() = runTest {
        coEvery { api.getTodos() } returns listOf(
            TodoDto(1, "Demo one", false),
            TodoDto(2, "Demo two", true),
        )

        assertTrue(repository.fetchDemoTodos())

        coVerify {
            dao.insertAll(
                listOf(
                    Todo(name = "Demo one", completed = false, remoteId = 1),
                    Todo(name = "Demo two", completed = true, remoteId = 2),
                )
            )
        }
    }

    @Test
    fun `adding a todo calls dao insert`() = runTest {
        coEvery { todo.name } returns "test"
        repository.add(todo.name)
        coVerify { dao.insert(todo) }
    }

    @Test
    fun `removing a todo calls dao delete`() = runTest {
        repository.delete(todo)
        coVerify { dao.delete(todo) }
    }

    @Test
    fun `update a todo calls dao update`() = runTest {
        repository.update(todo)
        coVerify { dao.update(todo) }
    }

    @Test
    fun `fetch saves nothing when the request fails`() = runTest {
        coEvery { api.getTodos() } throws IOException("No network")

        assertFalse(repository.fetchDemoTodos())

        coVerify(exactly = 0) { dao.insertAll(any()) }
    }
}
