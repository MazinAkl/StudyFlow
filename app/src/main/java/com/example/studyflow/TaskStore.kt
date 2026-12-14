package com.example.studyflow

import androidx.compose.runtime.mutableStateListOf
import org.json.JSONArray
import org.json.JSONObject

data class TaskItem(
    val id: Int,
    val title: String,
    val category: String,
    val dueDate: String,
    val completed: Boolean,
    val completedAt: Long = 0L
)


object TaskStore {

    val tasks = mutableStateListOf<TaskItem>()

    private const val DAY_MS = 24L * 60 * 60 * 1000
    private var currentEmail: String? = null
    private var nextId = 1

    private fun key(email: String) = "tasks_$email"


    fun load(email: String) {
        currentEmail = email
        val json = AppStorage.getString(key(email))
        val loaded = if (json != null) parse(json) else seedTasks(email)

        tasks.clear()
        tasks.addAll(loaded)
        nextId = (tasks.maxOfOrNull { it.id } ?: 0) + 1

        if (json == null) save()
    }


    fun addTask(title: String, category: String, dueDate: String) {
        tasks.add(0, TaskItem(nextId++, title, category, dueDate, false))
        save()
    }


    fun updateTask(id: Int, title: String, category: String, dueDate: String) {
        val index = tasks.indexOfFirst { it.id == id }
        if (index >= 0) {
            tasks[index] = tasks[index].copy(
                title = title,
                category = category,
                dueDate = dueDate
            )
            save()
        }
    }

    fun deleteTask(id: Int) {
        tasks.removeAll { it.id == id }
        save()
    }


    fun toggle(id: Int) {
        val index = tasks.indexOfFirst { it.id == id }
        if (index >= 0) {
            val task = tasks[index]
            val nowCompleted = !task.completed
            tasks[index] = task.copy(
                completed = nowCompleted,
                completedAt = if (nowCompleted) System.currentTimeMillis() else 0L
            )
            save()
        }
    }

    fun pendingCount(): Int = tasks.count { !it.completed }

    fun completedCount(): Int = tasks.count { it.completed }


    fun completedBetween(startMs: Long, endMs: Long): Int =
        tasks.count { it.completed && it.completedAt in startMs until endMs }



    private fun save() {
        val email = currentEmail ?: return
        val arr = JSONArray()
        tasks.forEach { t ->
            arr.put(
                JSONObject()
                    .put("id", t.id)
                    .put("title", t.title)
                    .put("category", t.category)
                    .put("dueDate", t.dueDate)
                    .put("completed", t.completed)
                    .put("completedAt", t.completedAt)
            )
        }
        AppStorage.putString(key(email), arr.toString())
    }

    private fun parse(json: String): List<TaskItem> {
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                TaskItem(
                    id = o.getInt("id"),
                    title = o.getString("title"),
                    category = o.getString("category"),
                    dueDate = o.getString("dueDate"),
                    completed = o.getBoolean("completed"),
                    completedAt = o.optLong("completedAt", 0L)
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }


    private fun seedTasks(email: String): List<TaskItem> {
        val now = System.currentTimeMillis()
        return when (email) {
            "student@example.com" -> listOf(
                TaskItem(1, "Algorithms Assignment", "Assignment", "Oct 25, 2026", false),
                TaskItem(2, "Database Project", "Project", "Oct 27, 2026", false),
                TaskItem(3, "UX Design Report", "Report", "Oct 29, 2026", false),
                TaskItem(4, "Operating Systems Quiz", "Quiz", "Oct 20, 2026", true, now),
                TaskItem(5, "Data Structures HW", "Assignment", "Oct 18, 2026", true, now - 2 * DAY_MS)
            )
            "ahmed@studyflow.com" -> listOf(
                TaskItem(1, "Networks Lab Report", "Report", "Nov 2, 2026", false),
                TaskItem(2, "Software Engineering Quiz", "Quiz", "Nov 5, 2026", false),
                TaskItem(3, "Operating Systems Project", "Project", "Nov 9, 2026", false),
                TaskItem(4, "Linear Algebra HW", "Assignment", "Oct 28, 2026", false),
                TaskItem(5, "Discrete Math Quiz", "Quiz", "Oct 15, 2026", true, now),
                TaskItem(6, "AI Assignment 1", "Assignment", "Oct 12, 2026", true, now - DAY_MS),
                TaskItem(7, "Compilers Report", "Report", "Oct 10, 2026", true, now - 3 * DAY_MS)
            )
            "sara@studyflow.com" -> listOf(
                TaskItem(1, "Statistics Assignment", "Assignment", "Nov 1, 2026", false),
                TaskItem(2, "Marketing Case Study", "Project", "Nov 4, 2026", false),
                TaskItem(3, "Database Systems Quiz", "Quiz", "Oct 30, 2026", true, now),
                TaskItem(4, "Research Paper Draft", "Report", "Oct 22, 2026", true, now),
                TaskItem(5, "Web Dev Lab", "Assignment", "Oct 19, 2026", true, now - 2 * DAY_MS),
                TaskItem(6, "Physics Quiz", "Quiz", "Oct 16, 2026", true, now - 4 * DAY_MS)
            )
            else -> emptyList()
        }
    }
}