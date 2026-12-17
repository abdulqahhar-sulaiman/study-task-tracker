
package com.fni421.studytasktracker.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var taskDao: TaskDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).build()

        taskDao = database.taskDao()
    }

    @After
    fun cleanup() {
        database.close()
    }

    @Test
    fun getAllOnce_returnsAllTasks() = runBlocking {
        taskDao.insert(
            Task(title = "Revise Algorithms", subject = "Algorithms")
        )

        taskDao.insert(
            Task(title = "Study Calculus", subject = "Mathematics")
        )

        val result = taskDao.getAllOnce()

        assertEquals(2, result.size)
        assertEquals("Study Calculus", result[0].title)
        assertEquals("Revise Algorithms", result[1].title)
    }

    @Test
    fun findBySubject_returnsMatchingTasks() = runBlocking {
        taskDao.insert(
            Task(title = "Revise Algorithms", subject = "Algorithms")
        )

        taskDao.insert(
            Task(title = "Study Calculus", subject = "Mathematics")
        )

        val result = taskDao.findBySubject("Algorithms")

        assertEquals(1, result.size)
        assertEquals("Algorithms", result[0].subject)
    }

    @Test
    fun findByTitle_returnsMatchingTasks() = runBlocking {
        taskDao.insert(
            Task(title = "Revise Algorithms", subject = "Algorithms")
        )

        taskDao.insert(
            Task(title = "Study Calculus", subject = "Mathematics")
        )

        val result = taskDao.findByTitle("Revise")

        assertEquals(1, result.size)
        assertTrue(result[0].title.contains("Revise"))
    }
}
