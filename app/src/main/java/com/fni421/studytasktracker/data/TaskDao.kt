
package com.fni421.studytasktracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    // Existing functions

    @Query("SELECT * FROM tasks ORDER BY id DESC")
    fun getAll(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getById(id: Int): Task?

    @Insert
    suspend fun insert(task: Task)

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    // Phase II additions (Arqam)

    @Query("SELECT * FROM tasks ORDER BY id DESC")
    suspend fun getAllOnce(): List<Task>

    @Query("SELECT * FROM tasks WHERE subject LIKE :subject")
    suspend fun findBySubject(subject: String): List<Task>

    @Query("SELECT * FROM tasks WHERE title LIKE '%' || :text || '%'")
    suspend fun findByTitle(text: String): List<Task>
}
