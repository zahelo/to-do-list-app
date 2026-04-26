package com.example.todolist.data

/**
 * Model data untuk satu Task
 *
 * @param id         unique identifier (pakai System.currentTimeMillis saat create)
 * @param title      judul task (wajib diisi)
 * @param location   lokasi (opsional)
 * @param deadline   deadline dalam bentuk timestamp
 * @param rewards  jumlah reward  (20, 40, 60, atau 100)
 * @param difficulty 1 = Easy, 2 = Medium, 3 = Hard
 * @param isDone     status selesai atau belum
 */

data class Task(
    val id         : Long,
    val title      : String,
    val location   : String = "",
    val deadline   : Long   = 0L,
    val rewards    : Int    = 60,
    val difficulty : Int    = 2,
    val isDone     : Boolean = false
)

