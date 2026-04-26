package com.example.todolist.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Format deadline untuk ditampilkan di card task
 * Return Pair<text, isUrgent>
 *  - null jika deadline = 0 (tidak ada)
 *  - "OVERDUE" kalau sudah lewat
 *  - "15m left" kalau < 1 jam
 *  - "3h left" kalau < 24 jam
 *  - "28 Apr 14:30" kalau > 24 jam
 */
fun formatDeadline(deadlineMillis: Long): Pair<String, Boolean>? {
    if (deadlineMillis == 0L) return null

    val now = System.currentTimeMillis()
    val diff = deadlineMillis - now

    return when {
        diff < 0 -> "OVERDUE" to true
        diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)}m left" to true
        diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)}h left" to (diff < 2 * 60 * 60 * 1000)
        else -> {
            val fmt = SimpleDateFormat("dd MMM HH:mm", Locale("id", "ID"))
            fmt.format(Date(deadlineMillis)) to false
        }
    }
}
