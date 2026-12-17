package com.fni421.studytasktracker.agent

// Shared contract (Phase II brief, section 4.1). Do not change without telling the group.
// Zainab implements the real client; tests use a fake that returns scripted replies.

sealed class LlmReply {
    data class Text(val text: String) : LlmReply()
    data class ToolCalls(val calls: List<ToolCall>) : LlmReply()
}

interface LlmClient {
    suspend fun chat(messages: List<ChatMessage>, tools: List<ToolSpec>): LlmReply
}
