package com.example.todolist.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import androidx.core.content.edit

/**Repository yang bertanggung jawab simpan dan baca data Task ke SharedPreferences.*/
class TaskRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    /** Simpan seluruh list task ke SharedPreferences (overwrite) */
    fun saveAll(tasks: List<Task>) {
        val array = JSONArray()
        tasks.forEach { task ->
            val obj = JSONObject().apply {
                put("id",         task.id)
                put("title",      task.title)
                put("location",   task.location)
                put("deadline",   task.deadline)
                put("rewards",  task.rewards)
                put("difficulty", task.difficulty)
                put("isDone",     task.isDone)
            }
            array.put(obj)
        }
        prefs.edit { putString(KEY_TASKS, array.toString()) }
    }

    /** Baca list task dari SharedPreferences */
    fun loadAll(): List<Task> {
        val jsonString = prefs.getString(KEY_TASKS, null) ?: return emptyList()
        return try {
            val array = JSONArray(jsonString)
            (0 until array.length()).map { i ->
                val obj = array.getJSONObject(i)
                Task(
                    id         = obj.optLong("id"),
                    title      = obj.optString("title"),
                    location   = obj.optString("location", ""),
                    deadline   = obj.optLong("deadline", 0L),
                    rewards  = obj.optInt("rewards", 60),
                    difficulty = obj.optInt("difficulty", 2),
                    isDone     = obj.optBoolean("isDone", false)
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /** Hapus semua data (opsional, untuk reset) */
    fun clearAll() {
        prefs.edit { remove(KEY_TASKS) }
    }

    companion object {
        private const val PREFS_NAME = "daily_task_prefs"
        private const val KEY_TASKS  = "tasks_json"
    }
}
