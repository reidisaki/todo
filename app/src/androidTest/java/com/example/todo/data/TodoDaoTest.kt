package com.example.todo.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TodoDaoTest {

    private lateinit var database: TodoDatabase
    private lateinit var dao: TodoDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, TodoDatabase::class.java).build()
        dao = database.todoDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `todos come back newest first`() = runBlocking {
        dao.insert(Todo(name = "First"))
        dao.insert(Todo(name = "Second"))

        assertEquals(listOf("Second", "First"), dao.getTodos().first().map { it.name })
    }

    @Test
    fun `insertAll skips demo todos that are already saved`() = runBlocking {
        dao.insertAll(listOf(Todo(name = "Demo", remoteId = 1)))
        val saved = dao.getTodos().first().single()
        dao.update(saved.copy(completed = true))

        dao.insertAll(
            listOf(
                Todo(name = "Demo from second fetch", remoteId = 1),
                Todo(name = "Another demo", remoteId = 2),
            )
        )

        val todos = dao.getTodos().first()
        assertEquals(2, todos.size)
        val demo = todos.single { it.remoteId == 1L }
        assertEquals("Demo", demo.name)
        assertTrue(demo.completed)
    }

    @Test
    fun `todos added in the app are not treated as duplicates`() = runBlocking {
        dao.insert(Todo(name = "One"))
        dao.insert(Todo(name = "Two"))

        assertEquals(2, dao.getTodos().first().size)
    }

    @Test
    fun `update and delete change the saved todo`() = runBlocking {
        dao.insert(Todo(name = "Read a book"))
        val todo = dao.getTodos().first().single()

        dao.update(todo.copy(completed = true))
        assertTrue(dao.getTodos().first().single().completed)

        dao.delete(todo)
        assertTrue(dao.getTodos().first().isEmpty())
    }
}
