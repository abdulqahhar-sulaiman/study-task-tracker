
package com.fni421.studytasktracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fni421.studytasktracker.agent.AgentRunner
import com.fni421.studytasktracker.agent.ChatMessage
import com.fni421.studytasktracker.agent.GeminiLlmClient
import com.fni421.studytasktracker.agent.PendingAction
import com.fni421.studytasktracker.data.AppDatabase
import com.fni421.studytasktracker.data.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AssistantViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = TaskRepository(
        AppDatabase.getDatabase(app).taskDao()
    )

    private val agentRunner = AgentRunner(
        llm = GeminiLlmClient(),
        repository = repository
    )

    private val conversationHistory = mutableListOf<ChatMessage>()

    private val _messages =
        MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _pending = MutableStateFlow<PendingAction?>(null)
    val pending: StateFlow<PendingAction?> = _pending

    fun send(text: String) {
        if (text.isBlank() || _isLoading.value) return

        viewModelScope.launch {
            _isLoading.value = true

            val userMessage = ChatMessage("user", text)
            conversationHistory.add(userMessage)
            _messages.update { it + userMessage }

            try {
                val result = agentRunner.run(conversationHistory.toList())

                conversationHistory.addAll(result.newMessages)
                _pending.value = result.pending

                _messages.update { current ->
                    current + result.newMessages.filter {
                        it.role == "assistant" && it.content.isNotBlank()
                    }
                }

            } catch (e: Exception) {
                _messages.update {
                    it + ChatMessage(
                        "assistant",
                        "Sorry, I couldn't process that request: ${e.message}"
                    )
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun confirm(approved: Boolean) {
        val action = _pending.value ?: return

        viewModelScope.launch {
            _isLoading.value = true
            _pending.value = null

            try {
                val result = agentRunner.confirm(
                    history = conversationHistory.toList(),
                    actionId = action.id,
                    approved = approved
                )

                conversationHistory.addAll(result.newMessages)
                _pending.value = result.pending

                _messages.update { current ->
                    current + result.newMessages.filter {
                        it.role == "assistant" && it.content.isNotBlank()
                    }
                }

            } catch (e: Exception) {
                _messages.update {
                    it + ChatMessage(
                        "assistant",
                        "Sorry, something went wrong: ${e.message}"
                    )
                }
            } finally {
                _isLoading.value = false
            }
        }
    }
}
