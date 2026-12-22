package com.fni421.studytasktracker.util

import com.fni421.studytasktracker.data.Task
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

// Connection to the Study Stats Flutter app (Phase II brief, section 4.7).

const val STATS_PACKAGE = "com.fni421.studystats"
const val STATS_ACTIVITY = "com.fni421.studystats.MainActivity"
const val EXTRA_TASKS_JSON = "tasks_json"
const val EXTRA_UPDATES_JSON = "updates_json"

// A change made in the Flutter app: this task is now done or not done.
data class TaskUpdate(val id: Int, val isDone: Boolean)

// Builds the JSON sent to Flutter: [{"id":1,"title":"...","subject":"...","isDone":false}]
fun tasksToJson(tasks: List<Task>): String {
    val array = JSONArray()
    tasks.forEach { task ->
        array.put(
            JSONObject().apply {
                put("id", task.id)
                put("title", task.title)
                put("subject", task.subject)
                put("isDone", task.isDone)
            }
        )
    }
    return array.toString()
}

// Reads the JSON returned by Flutter: [{"id":1,"isDone":true}]
// Anything missing or invalid gives an empty list, so a bad result changes nothing.
fun parseUpdates(json: String?): List<TaskUpdate> {
    if (json.isNullOrBlank()) return emptyList()
    return try {
        val array = JSONArray(json)
        (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            TaskUpdate(id = item.getInt("id"), isDone = item.getBoolean("isDone"))
        }
    } catch (e: JSONException) {
        emptyList()
    }
}