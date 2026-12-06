package com.example.todo.ui

import android.R.attr.text
import android.widget.Toast
import android.widget.Toast.makeText
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todo.R
import com.example.todo.data.Todo

@Composable
fun TodoScreen(viewModel: TodoViewModel = viewModel(factory = TodoViewModel.Factory)) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // rememberSaveable keeps the typed name when the screen rotates
    var name by rememberSaveable { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val fetchErrorText = stringResource(R.string.fetch_error)
    var deleteId by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(uiState.fetchFailed) {
        if (uiState.fetchFailed) {
            snackbarHostState.showSnackbar(fetchErrorText)
            viewModel.errorShown()
        }
    }

    Scaffold(
        topBar = { TopAppBar({ Text(stringResource(R.string.title_todos)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    name,
                    { name = it },
                    Modifier.weight(1f),
                    label = { Text(stringResource(R.string.todo_name)) },
                    singleLine = true,
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    {
                        viewModel.addTodo(name)
                        name = ""
                    },
                    enabled = name.isNotBlank(),
                ) {
                    Text(stringResource(R.string.add))
                }
            }

            Button(
                { viewModel.fetchDemoTodos() },
                Modifier.padding(vertical = 8.dp),
                !uiState.isLoading,
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(stringResource(R.string.fetch_demo_todos))
            }

            if (uiState.todos.isEmpty()) {
                Text(stringResource(R.string.no_todos), Modifier.padding(top = 16.dp))
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(uiState.todos) { todo ->
                        TodoRow(
                            todo,
                            { checked -> viewModel.setCompleted(todo, checked) },
                            { deleteId = todo.id },
                        )
                    }
                }
            }
        }
    }
    val todoToDelete = uiState.todos.find { it.id == deleteId }
    if (todoToDelete != null) {
        AlertDialog(
            { deleteId = null },
            {
                TextButton({
                    viewModel.deleteTodo(todoToDelete)
                    makeText(
                        context,
                        context.getString(R.string.deleted,todoToDelete.name),
                        Toast.LENGTH_SHORT
                    ).show()
                }) { Text(stringResource(R.string.yes)) }
            },
            dismissButton = {
                TextButton({ deleteId = null }) { Text(stringResource(R.string.cancel)) }
            },
            title = { Text(stringResource(R.string.delete_title)) },
            text = { Text(todoToDelete.name) }
        )
    }
}


@Composable
fun TodoRow(
    todo: Todo,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(todo.completed, onCheckedChange)
        Text(todo.name, Modifier.weight(1f))
        IconButton(onDelete) {
            Icon(Icons.Default.Delete, stringResource(R.string.delete))
        }
    }
}
