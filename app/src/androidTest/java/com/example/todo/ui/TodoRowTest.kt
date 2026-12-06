package com.example.todo.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.todo.data.Todo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TodoRowTest {

    // Starts an empty activity and lets the test set its content.
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsTheNameAndAnUncheckedBox() {
        composeRule.setContent {
            TodoRow(Todo(1, "Buy milk"), {}, {})
        }

        composeRule.onNodeWithText("Buy milk").assertIsDisplayed()
        composeRule.onNode(isToggleable()).assertIsOff()
    }

    @Test
    fun tappingTheCheckboxSendsTrue() {
        var checked: Boolean? = null
        composeRule.setContent {
            TodoRow(Todo(1, "Buy milk"), { checked = it }, {})
        }

        composeRule.onNode(isToggleable()).performClick()

        assertEquals(true, checked)
    }
}