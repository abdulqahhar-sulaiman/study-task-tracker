
package com.fni421.studytasktracker.ui

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.fni421.studytasktracker.viewmodel.AssistantViewModel
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AssistantScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var viewModel: AssistantViewModel

    @Before
    fun setup() {
        val application =
            ApplicationProvider.getApplicationContext<Application>()

        viewModel = AssistantViewModel(application)
    }

    @Test
    fun assistantTitleIsDisplayed() {
        composeTestRule.setContent {
            AssistantScreen(
                viewModel = viewModel,
                onBack = {}
            )
        }

        composeTestRule
            .onNodeWithText("Study Assistant")
            .assertIsDisplayed()
    }

    @Test
    fun backButtonCallsCallback() {
        var backClicked = false

        composeTestRule.setContent {
            AssistantScreen(
                viewModel = viewModel,
                onBack = { backClicked = true }
            )
        }

        composeTestRule
            .onNodeWithText("Back")
            .performClick()

        assertTrue(backClicked)
    }

    @Test
    fun sendingMessageDisplaysUserMessage() {
        composeTestRule.setContent {
            AssistantScreen(
                viewModel = viewModel,
                onBack = {}
            )
        }

        composeTestRule
            .onNodeWithText("Ask your assistant...")
            .performTextInput("Hello assistant")

        composeTestRule
            .onNodeWithText("Send")
            .performClick()

        composeTestRule
            .onNodeWithText("Hello assistant")
            .assertIsDisplayed()
    }

    @Test
    fun sendButtonIsDisabledWhenInputIsEmpty() {
        composeTestRule.setContent {
            AssistantScreen(
                viewModel = viewModel,
                onBack = {}
            )
        }

        composeTestRule
            .onNodeWithText("Send")
            .assertIsNotEnabled()
    }

    @Test
    fun sendingMessageDisplaysAssistantResponse() {
        composeTestRule.setContent {
            AssistantScreen(
                viewModel = viewModel,
                onBack = {}
            )
        }

        composeTestRule
            .onNodeWithText("Ask your assistant...")
            .performTextInput("Hello")

        composeTestRule
            .onNodeWithText("Send")
            .performClick()

        composeTestRule
            .onNodeWithText("(placeholder reply to: Hello)")
            .assertIsDisplayed()
    }
}
