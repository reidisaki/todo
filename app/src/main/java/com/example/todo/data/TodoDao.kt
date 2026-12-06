package com.example.todo.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {

    @Query("SELECT * FROM Todo ORDER BY id DESC")
    fun getTodos(): Flow<List<Todo>>

    @Insert
    suspend fun insert(todo: Todo)

    // ignore duplicates
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(todos: List<Todo>)

    @Update
    suspend fun update(todo: Todo)

    @Delete
    suspend fun delete(todo: Todo)
}
