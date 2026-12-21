package com.fni421.studytasktracker.agent

import com.fni421.studytasktracker.data.Task
import com.fni421.studytasktracker.data.TaskRepository
import org.json.JSONObject

sealed class ToolExecution {
    data class Success(val result: String) : ToolExecution()
    data class NeedsConfirmation(val task: Task) : ToolExecution()
    data class Error(val message: String) : ToolExecution()
}

object TaskTools {

    val definitions = listOf(

        ToolSpec(
            name = "add_task",
            description = "Creates a new study task.",
            parametersJson = """{
                "type": "object",
                "properties": {
                    "title": {"type": "string"},
                    "subject": {"type": "string"}
                },
                "required": ["title", "subject"]
            }"""
        ),

        ToolSpec(
            name = "list_tasks",
            description = "Lists tasks, optionally filtered by subject or completion status.",
            parametersJson = """{
                "type": "object",
                "properties": {
                    "subject": {"type": "string"},
                    "done": {"type": "boolean"}
                }
            }"""
        ),

        ToolSpec(
            name = "update_task",
            description = "Updates a task title or subject.",
            parametersJson = """{
                "type": "object",
                "properties": {
                    "id": {"type": "integer"},
                    "title": {"type": "string"},
                    "subject": {"type": "string"}
                },
                "required": ["id"]
            }"""
        ),

        ToolSpec(
            name = "toggle_task",
            description = "Changes a task completion status.",
            parametersJson = """{
                "type": "object",
                "properties": {
                    "id": {"type": "integer"}
                },
                "required": ["id"]
            }"""
        ),

        ToolSpec(
            name = "delete_task",
            description = "Deletes a task after user confirmation.",
            parametersJson = """{
                "type": "object",
                "properties": {
                    "id": {"type": "integer"}
                },
                "required": ["id"]
            }"""
        )
    )

    suspend fun execute(
        call: ToolCall,
        repository: TaskRepository,
        allowDelete: Boolean = false
    ): ToolExecution {

        return try {
            val args = JSONObject(call.argumentsJson)

            when (call.name) {

                "add_task" -> {
                    val title = args.getString("title")
                    val subject = args.getString("subject")

                    repository.add(
                        Task(title = title, subject = subject)
                    )

                    ToolExecution.Success(
                        "Task '$title' added successfully."
                    )
                }

                "list_tasks" -> {
                    var tasks = repository.getAllOnce()

                    if (args.has("subject")) {
                        val subject = args.getString("subject")
                        tasks = tasks.filter {
                            it.subject.contains(subject, ignoreCase = true)
                        }
                    }

                    if (args.has("done")) {
                        val done = args.getBoolean("done")
                        tasks = tasks.filter { it.isDone == done }
                    }

                    val result = if (tasks.isEmpty()) {
                        "No tasks found."
                    } else {
                        tasks.joinToString("\n") {
                            "ID: ${it.id}, Title: ${it.title}, Subject: ${it.subject}, Done: ${it.isDone}"
                        }
                    }

                    ToolExecution.Success(result)
                }

                "update_task" -> {
                    val id = args.getInt("id")
                    val task = repository.getTask(id)
                        ?: return ToolExecution.Error("Task $id not found.")

                    val updatedTask = task.copy(
                        title = if (args.has("title"))
                            args.getString("title") else task.title,

                        subject = if (args.has("subject"))
                            args.getString("subject") else task.subject
                    )

                    repository.update(updatedTask)

                    ToolExecution.Success(
                        "Task $id updated successfully."
                    )
                }

                "toggle_task" -> {
                    val id = args.getInt("id")
                    val task = repository.getTask(id)
                        ?: return ToolExecution.Error("Task $id not found.")

                    repository.update(
                        task.copy(isDone = !task.isDone)
                    )

                    ToolExecution.Success(
                        "Task $id completion status changed."
                    )
                }

                "delete_task" -> {
                    val id = args.getInt("id")
                    val task = repository.getTask(id)
                        ?: return ToolExecution.Error("Task $id not found.")

                    if (!allowDelete) {
                        return ToolExecution.NeedsConfirmation(task)
                    }

                    repository.delete(task)

                    ToolExecution.Success(
                        "Task '${task.title}' deleted successfully."
                    )
                }

                else -> ToolExecution.Error(
                    "Unknown tool: ${call.name}"
                )
            }

        } catch (e: Exception) {
            ToolExecution.Error(
                "Tool execution failed: ${e.message}"
            )
        }
    }
}