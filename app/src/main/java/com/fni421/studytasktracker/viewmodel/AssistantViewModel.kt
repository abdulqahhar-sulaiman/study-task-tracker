package com.fni421.studytasktracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.fni421.studytasktracker.agent.ChatMessage
import com.fni421.studytasktracker.agent.PendingAction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

// PLACEHOLDER: Kaamelah replaces the body so it uses AgentRunner and the real LlmClient.
// This in-memory version lets Alamin build and test the chat screen right now.
// Keep the public members exactly as they are (shared contract, brief section 4.3).
class AssistantViewModel(app: Application) : AndroidViewModel(app) {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages          // user and assistant text only

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _pending = MutableStateFlow<PendingAction?>(null)
    val pending: StateFlow<PendingAction?> = _pending

    fun send(text: String) {
        _messages.update {
            it + ChatMessage("user", text) + ChatMessage("assistant", "(placeholder reply to: $text)")
        }
    }

    fun confirm(approved: Boolean) {
        _pending.value = null
    }
}
