package com.fni421.studytasktracker.viewmodel


import android.app.Application
import com.fni421.studytasktracker.data.Task
import com.fni421.studytasktracker.data.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import kotlin.collections.emptyList

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModelTest {

    private val repo = mock<TaskRepository>()
    private lateinit var viewModel: TaskViewModel

    @Before
    fun setUp() {
        // viewModelScope uses the Main dispatcher, which doesn't exist in unit tests
        Dispatchers.setMain(UnconfinedTestDispatcher())
        whenever(repo.allTasks).thenReturn(flowOf(emptyList()))
        viewModel = TaskViewModel(mock<Application>(), repo)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun toggleDone_flipsIsDone() = runTest {
        val task = Task(1, "Revise", "Math", isDone = false)

        viewModel.toggleDone(task)

        verify(repo).update(task.copy(isDone = true))
    }

    @Test
    fun addTask_passesNewTaskToRepository() = runTest {
        viewModel.addTask("Revise", "Math")

        verify(repo).add(Task(title = "Revise", subject = "Math"))
    }
}