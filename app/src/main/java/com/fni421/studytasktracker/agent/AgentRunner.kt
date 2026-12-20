package com.fni421.studytasktracker.agent

import com.fni421.studytasktracker.data.TaskRepository

data class PendingAction(val id: String, val description: String)

data class AgentResult(
    val newMessages: List<ChatMessage>,
    val pending: PendingAction? = null
)

class AgentRunner(
    private val llm: LlmClient,
    private val repository: TaskRepository,
    private val maxSteps: Int = 5
) {

    suspend fun run(history: List<ChatMessage>): AgentResult {
        return continueLoop(history.toMutableList())
    }

    suspend fun confirm(
        history: List<ChatMessage>,
        actionId: String,
        approved: Boolean
    ): AgentResult {

        val call = history.asReversed()
            .firstNotNullOfOrNull { message ->
                message.toolCalls.firstOrNull { it.id == actionId }
            }

        if (call == null || call.name != "delete_task") {
            return AgentResult(
                listOf(
                    ChatMessage(
                        role = "assistant",
                        content = "Pending deletion action not found."
                    )
                )
            )
        }

        val messages = history.toMutableList()

        val result = if (approved) {
            TaskTools.execute(
                call = call,
                repository = repository,
                allowDelete = true
            )
        } else {
            ToolExecution.Success("Deletion cancelled by the user.")
        }

        val toolMessage = ChatMessage(
            role = "tool",
            content = when (result) {
                is ToolExecution.Success -> result.result
                is ToolExecution.Error -> result.message
                is ToolExecution.NeedsConfirmation ->
                    "Deletion still requires confirmation."
            },
            toolCallId = call.id
        )

        messages.add(toolMessage)

        return continueLoop(messages, mutableListOf(toolMessage))
    }

    private suspend fun continueLoop(
        messages: MutableList<ChatMessage>,
        initialNewMessages: MutableList<ChatMessage> = mutableListOf()
    ): AgentResult {

        val newMessages = initialNewMessages

        repeat(maxSteps.coerceAtLeast(0)) {

            when (
                val reply = llm.chat(
                    messages = messages,
                    tools = TaskTools.definitions
                )
            ) {

                is LlmReply.Text -> {
                    val assistantMessage = ChatMessage(
                        role = "assistant",
                        content = reply.text
                    )

                    messages.add(assistantMessage)
                    newMessages.add(assistantMessage)

                    return AgentResult(newMessages)
                }

                is LlmReply.ToolCalls -> {

                    val assistantMessage = ChatMessage(
                        role = "assistant",
                        content = "",
                        toolCalls = reply.calls
                    )

                    messages.add(assistantMessage)
                    newMessages.add(assistantMessage)

                    for (call in reply.calls) {

                        when (
                            val result = TaskTools.execute(
                                call = call,
                                repository = repository
                            )
                        ) {

                            is ToolExecution.Success -> {
                                val toolMessage = ChatMessage(
                                    role = "tool",
                                    content = result.result,
                                    toolCallId = call.id
                                )

                                messages.add(toolMessage)
                                newMessages.add(toolMessage)
                            }

                            is ToolExecution.Error -> {
                                val toolMessage = ChatMessage(
                                    role = "tool",
                                    content = result.message,
                                    toolCallId = call.id
                                )

                                messages.add(toolMessage)
                                newMessages.add(toolMessage)
                            }

                            is ToolExecution.NeedsConfirmation -> {
                                return AgentResult(
                                    newMessages = newMessages,
                                    pending = PendingAction(
                                        id = call.id,
                                        description = "Delete task '${result.task.title}'?"
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        val limitMessage = ChatMessage(
            role = "assistant",
            content = "I've reached the maximum of $maxSteps steps. Please try a simpler request."
        )

        newMessages.add(limitMessage)

        return AgentResult(newMessages)
    }
}