package com.example.todolist.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.todolist.data.Task
import com.example.todolist.data.TaskRepository

/**
 * Enum untuk mode sorting task.
 * Tiap mode punya label yang ditampilkan di UI.
 */
enum class SortMode(val label: String) {
    DEFAULT("Default"),
    DEADLINE_EARLIEST("Earliest Deadline"),
    DEADLINE_LATEST("Latest Deadline"),
    STATUS("Status")
}

/**
 * ViewModel yang menyimpan semua state UI dan handle logika bisnis (add, toggle, delete, sort).
 * Data di-persist otomatis ke SharedPreferences setiap kali berubah.
 */
class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = TaskRepository(application)
    private val _tasks = mutableStateListOf<Task>()
    var sortMode by mutableStateOf(SortMode.DEFAULT)
        private set
    val tasks: List<Task> get() = when (sortMode) {
        SortMode.DEFAULT -> _tasks.toList()
        SortMode.DEADLINE_EARLIEST -> _tasks.sortedWith(
            compareBy(
                { it.deadline == 0L },
                { if (it.deadline == 0L) Long.MAX_VALUE else it.deadline }
            )
        )
        SortMode.DEADLINE_LATEST -> _tasks.sortedWith(
            compareBy<Task> { it.deadline == 0L }
                .thenByDescending { it.deadline }
        )
        SortMode.STATUS -> _tasks.sortedBy { it.isDone }
    }

    /** State toast message */
    var toastMessage by mutableStateOf<String?>(null)
        private set

    init {
        val saved = repo.loadAll()
        if (saved.isEmpty()) {
            _tasks.addAll(
                listOf(
                    Task(1L, "Belajar persiapan ETS", "Kamar kos", 0L, 60, 2),
                    Task(2L, "Beli obat", "Apotek di sekitar Mulyosari", 0L, 40, 1),
                    Task(3L, "Menyicil tugas akhir", "Laboratorium/Perpustakaan", 0L, 100, 3),
                    Task(4L, "Oshikatsu bersama Ei gembul", "Cafe", 0L, 60, 2),
                )
            )
            persist()
        } else {
            _tasks.addAll(saved)
        }
    }

    // computed properties

    val totalCount    : Int get() = _tasks.size
    val completedCount: Int get() = _tasks.count { it.isDone }
    val progress      : Float get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount
    val totalPrimoEarned: Int get() = _tasks.filter { it.isDone }.sumOf { it.rewards }

    // Actions


    fun addTask(
        title      : String,
        location   : String,
        deadline   : Long,
        rewards  : Int,
        difficulty : Int,
    ) {
        if (title.isBlank()) {
            toastMessage = "Title cannot be empty"
            return
        }
        _tasks.add(
            Task(
                id         = System.currentTimeMillis(),
                title      = title.trim(),
                location   = location.trim(),
                deadline   = deadline,
                rewards  = rewards,
                difficulty = difficulty,
                isDone     = false
            )
        )
        persist()
    }

    fun toggleTaskDone(id: Long) {
        val idx = _tasks.indexOfFirst { it.id == id }
        if (idx == -1) return
        val task = _tasks[idx]
        _tasks[idx] = task.copy(isDone = !task.isDone)
        persist()
    }

    fun deleteTask(id: Long) {
        _tasks.removeAll { it.id == id }
        persist()
        toastMessage = "Task Deleted"
    }

    fun markAllDone() {
        if (_tasks.isEmpty()) {
            toastMessage = "There is no task available yet"
            return
        }
        val allDone = _tasks.all { it.isDone }
        if (allDone) {
            toastMessage = "All task has been completed!"
            return
        }
        for (i in _tasks.indices) {
            if (!_tasks[i].isDone) {
                _tasks[i] = _tasks[i].copy(isDone = true)
            }
        }
        persist()
        toastMessage = "All task completed!"
    }

    fun selectSortMode(mode: SortMode) {
        sortMode = mode
        toastMessage = "Sort: ${mode.label}"
    }

    fun clearToast() {
        toastMessage = null
    }

    private fun persist() {
        repo.saveAll(_tasks.toList())
    }
}

