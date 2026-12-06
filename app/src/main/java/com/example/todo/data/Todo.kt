package com.example.todo.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    indices = [Index(value = ["remoteId"], unique = true)],
)
data class Todo(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val completed: Boolean = false,
    // Id from the demo API. Null for todos added in the app.
    val remoteId: Long? = null,
)