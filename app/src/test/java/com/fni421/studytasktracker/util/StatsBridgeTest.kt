package com.fni421.studytasktracker.util

import com.fni421.studytasktracker.data.Task
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StatsBridgeTest {

    @Test
    fun tasksToJson_containsAllFields() {
        val json = tasksToJson(
            listOf(Task(id = 1, title = "Revise algorithms", subject = "Algorithms", isDone = true))
        )

        val item = JSONArray(json).getJSONObject(0)
        assertEquals(1, item.getInt("id"))
        assertEquals("Revise algorithms", item.getString("title"))
        assertEquals("Algorithms", item.getString("subject"))
        assertTrue(item.getBoolean("isDone"))
    }

    @Test
    fun tasksToJson_emptyList_givesEmptyArray() {
        assertEquals("[]", tasksToJson(emptyList()))
    }

    @Test
    fun parseUpdates_readsIdAndDoneState() {
        val updates = parseUpdates("""[{"id":3,"isDone":true},{"id":5,"isDone":false}]""")

        assertEquals(listOf(TaskUpdate(3, true), TaskUpdate(5, false)), updates)
    }

    @Test
    fun parseUpdates_nullBlankOrInvalid_givesEmptyList() {
        assertTrue(parseUpdates(null).isEmpty())
        assertTrue(parseUpdates("").isEmpty())
        assertTrue(parseUpdates("not json").isEmpty())
        assertTrue(parseUpdates("""[{"id":1}]""").isEmpty())
    }
}