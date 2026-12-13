package com.fni421.studytasktracker.agent

// Shared contract (Phase II brief, section 4.1). Do not change without telling the group.

data class ChatMessage(
    val role: String,                              // "system", "user", "assistant", or "tool"
    val content: String,
    val toolCalls: List<ToolCall> = emptyList(),   // set on assistant messages that call tools
    val toolCallId: String? = null                 // set on "tool" messages (the result of a call)
)

data class ToolSpec(
    val name: String,
    val description: String,
    val parametersJson: String                     // JSON Schema describing the arguments
)

data class ToolCall(
    val id: String,
    val name: String,
    val argumentsJson: String
)
