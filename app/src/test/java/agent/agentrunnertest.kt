package com.fni421.studytasktracker.agent

import com.fni421.studytasktracker.data.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class AgentRunnerTest {

    private class FakeDao : TaskDao {
        val tasks = mutableListOf<Task>()

        override fun getAll(): Flow<List<Task>> =
            MutableStateFlow(tasks.toList())

        override suspend fun getById(id: Int): Task? =
            tasks.find { it.id == id }

        override suspend fun insert(task: Task) {
            tasks.add(task.copy(id = if (task.id == 0) (tasks.size + 1) else task.id))
        }

        override suspend fun update(task: Task) {
            val index = tasks.indexOfFirst { it.id == task.id }
            if (index != -1) tasks[index] = task
        }

        override suspend fun delete(task: Task) {
            tasks.removeAll { it.id == task.id }
        }

        override suspend fun getAllOnce(): List<Task> = tasks.toList()

        override suspend fun findBySubject(subject: String): List<Task> =
            tasks.filter { it.subject.contains(subject, ignoreCase = true) }

        override suspend fun findByTitle(text: String): List<Task> =
            tasks.filter { it.title.contains(text, ignoreCase = true) }
    }

    private class FakeLlmClient(
        private val replies: MutableList<LlmReply>
    ) : LlmClient {
        var callCount = 0

        override suspend fun chat(
            messages: List<ChatMessage>,
            tools: List<ToolSpec>
        ): LlmReply {
            callCount++
            return replies.removeAt(0)
        }
    }

    @Test
    fun `returns assistant text when LLM responds with text`() = runTest {
        val llm = FakeLlmClient(
            mutableListOf(LlmReply.Text("Hello!"))
        )

        val runner = AgentRunner(llm, TaskRepository(FakeDao()))
        val result = runner.run(emptyList())

        assertEquals("Hello!", result.newMessages.last().content)
        assertEquals(1, llm.callCount)
        assertNull(result.pending)
    }

    @Test
    fun `stops after maximum number of steps`() = runTest {
        val llm = FakeLlmClient(
            mutableListOf(
                LlmReply.ToolCalls(emptyList()),
                LlmReply.ToolCalls(emptyList())
            )
        )

        val runner = AgentRunner(
            llm,
            TaskRepository(FakeDao()),
            maxSteps = 2
        )

        val result = runner.run(emptyList())

        assertEquals(2, llm.callCount)
        assertTrue(result.newMessages.last().content.contains("maximum"))
    }

    @Test
    fun `delete request requires confirmation`() = runTest {
        val dao = FakeDao()
        val task = Task(id = 1, title = "Math", subject = "Calculus")
        dao.tasks.add(task)

        val call = ToolCall(
            id = "delete1",
            name = "delete_task",
            argumentsJson = """{"id":1}"""
        )

        val result = TaskTools.execute(
            call,
            TaskRepository(dao)
        )

        assertTrue(result is ToolExecution.NeedsConfirmation)
        assertEquals(1, dao.tasks.size)
    }

    @Test
    fun `approved deletion deletes the task`() = runTest {
        val dao = FakeDao()
        dao.tasks.add(Task(id = 1, title = "Math", subject = "Calculus"))

        val call = ToolCall("delete1", "delete_task", """{"id":1}""")

        val llm = FakeLlmClient(
            mutableListOf(
                LlmReply.ToolCalls(listOf(call)),
                LlmReply.Text("Task deleted.")
            )
        )

        val runner = AgentRunner(llm, TaskRepository(dao))
        val pendingResult = runner.run(emptyList())

        val result = runner.confirm(
            pendingResult.newMessages,
            "delete1",
            approved = true
        )

        assertTrue(dao.tasks.isEmpty())
        assertEquals("Task deleted.", result.newMessages.last().content)
    }

    @Test
    fun `rejected deletion keeps the task`() = runTest {
        val dao = FakeDao()
        dao.tasks.add(Task(id = 1, title = "Math", subject = "Calculus"))

        val call = ToolCall("delete1", "delete_task", """{"id":1}""")

        val llm = FakeLlmClient(
            mutableListOf(
                LlmReply.ToolCalls(listOf(call)),
                LlmReply.Text("Deletion cancelled.")
            )
        )

        val runner = AgentRunner(llm, TaskRepository(dao))
        val pendingResult = runner.run(emptyList())

        runner.confirm(
            pendingResult.newMessages,
            "delete1",
            approved = false
        )

        assertEquals(1, dao.tasks.size)
        assertEquals("Math", dao.tasks.first().title)
    }
    @Test
    fun `add task tool creates a task`() = runTest {
        val dao = FakeDao()
        val repository = TaskRepository(dao)

        val call = ToolCall(
            "add1",
            "add_task",
            """{"title":"Study Mobile","subject":"Mobile Computing"}"""
        )

        val result = TaskTools.execute(call, repository)

        assertTrue(result is ToolExecution.Success)
        assertEquals(1, dao.tasks.size)
        assertEquals("Study Mobile", dao.tasks[0].title)
    }

    @Test
    fun `list tasks tool returns existing tasks`() = runTest {
        val dao = FakeDao()
        dao.tasks.add(Task(id = 1, title = "Study Mobile", subject = "Mobile Computing"))

        val result = TaskTools.execute(
            ToolCall("list1", "list_tasks", """{}"""),
            TaskRepository(dao)
        )

        assertTrue(result is ToolExecution.Success)
        assertTrue((result as ToolExecution.Success).result.contains("Study Mobile"))
    }

    @Test
    fun `update task tool changes task details`() = runTest {
        val dao = FakeDao()
        dao.tasks.add(Task(id = 1, title = "Old Title", subject = "Mobile"))

        val result = TaskTools.execute(
            ToolCall(
                "update1",
                "update_task",
                """{"id":1,"title":"New Title"}"""
            ),
            TaskRepository(dao)
        )

        assertTrue(result is ToolExecution.Success)
        assertEquals("New Title", dao.tasks[0].title)
    }

    @Test
    fun `toggle task tool changes completion status`() = runTest {
        val dao = FakeDao()
        dao.tasks.add(Task(id = 1, title = "Study Mobile", subject = "Mobile", isDone = false))

        val result = TaskTools.execute(
            ToolCall("toggle1", "toggle_task", """{"id":1}"""),
            TaskRepository(dao)
        )

        assertTrue(result is ToolExecution.Success)
        assertTrue(dao.tasks[0].isDone)
    }
}