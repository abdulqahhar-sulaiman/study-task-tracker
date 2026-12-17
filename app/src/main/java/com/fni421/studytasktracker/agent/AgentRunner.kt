package com.fni421.studytasktracker.agent

import com.fni421.studytasktracker.data.TaskRepository

// Shared contract (Phase II brief, section 4.2). Do not change the public signatures.

data class PendingAction(val id: String, val description: String)

data class AgentResult(
    val newMessages: List<ChatMessage>,
    val pending: PendingAction? = null
)

// PLACEHOLDER: Mahmoud replaces the bodies with the real tool loop.
class AgentRunner(
    private val llm: LlmClient,
    private val repository: TaskRepository,
    private val maxSteps: Int = 5
) {
    // history already contains the user's new message
    suspend fun run(history: List<ChatMessage>): AgentResult =
        AgentResult(listOf(ChatMessage(role = "assistant", content = "(placeholder reply)")))

    suspend fun confirm(
        history: List<ChatMessage>,
        actionId: String,
        approved: Boolean
    ): AgentResult = AgentResult(emptyList())
}
