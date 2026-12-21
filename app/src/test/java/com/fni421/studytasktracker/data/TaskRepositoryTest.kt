package com.fni421.studytasktracker.data

import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class TaskRepositoryTest {

    private val dao = mock<TaskDao>()
    private lateinit var repo: TaskRepository

    @Before
    fun setUp() {
        whenever(dao.getAll()).thenReturn(flowOf(emptyList()))
        repo = TaskRepository(dao)
    }

    @Test
    fun findBySubject_returnsWhatTheDaoReturns() = runTest {
        val tasks = listOf(Task(1, "Revise", "Math"))
        whenever(dao.findBySubject("Math")).thenReturn(tasks)

        assertEquals(tasks, repo.findBySubject("Math"))
    }

    @Test
    fun getAllOnce_returnsWhatTheDaoReturns() = runTest {
        val tasks = listOf(Task(1, "Revise", "Math"), Task(2, "Read", "Physics"))
        whenever(dao.getAllOnce()).thenReturn(tasks)

        assertEquals(tasks, repo.getAllOnce())
    }
}