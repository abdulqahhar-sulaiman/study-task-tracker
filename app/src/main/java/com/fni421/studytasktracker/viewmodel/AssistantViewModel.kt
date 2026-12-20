package com.fni421.studytasktracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fni421.studytasktracker.agent.AgentResult
import com.fni421.studytasktracker.agent.AgentRunner
import com.fni421.studytasktracker.agent.ChatMessage
import com.fni421.studytasktracker.agent.PendingAction
import com.fni421.studytasktracker.data.AppDatabase
import com.fni421.studytasktracker.data.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AssistantViewModel(
    app: Application,
    private val runner: AgentRunner
) : AndroidViewModel(app) {

    // Default: builds the real runner, so Alamin's screen keeps working

    // TODO: re-enable when Zainab's LlmClient is merged
    // constructor(app: Application) : this(
    //     app,
    //     AgentRunner(
    //         llm = RealLlmClient(),
    //         repository = TaskRepository(AppDatabase.getDatabase(app).taskDao())
    //     )
    // )

    // Full history, including tool messages the model needs (the screen never sees these)
    private val history = mutableListOf<ChatMessage>()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages          // user and assistant text only

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _pending = MutableStateFlow<PendingAction?>(null)
    val pending: StateFlow<PendingAction?> = _pending

    fun send(text: String) {
        if (text.isBlank() || _isLoading.value) return
        history += ChatMessage(role = "user", content = text)
        publish()
        runAgent { runner.run(history.toList()) }
    }

    fun confirm(approved: Boolean) {
        val action = _pending.value ?: return
        _pending.value = null
        runAgent { runner.confirm(history.toList(), action.id, approved) }
    }

    // Runs one agent call in the background and updates the screen state
    private fun runAgent(call: suspend () -> AgentResult) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = call()
                history += result.newMessages
                _pending.value = result.pending
            } catch (e: Exception) {
                history += ChatMessage(role = "assistant", content = "Something went wrong: ${e.message}")
            } finally {
                _isLoading.value = false
                publish()
            }
        }
    }

    // The screen only gets plain user and assistant text, not tool calls or tool results
    private fun publish() {
        _messages.value = history.filter {
            it.role == "user" || (it.role == "assistant" && it.toolCalls.isEmpty() && it.content.isNotBlank())
        }
    }
}