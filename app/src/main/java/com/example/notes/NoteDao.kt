package com.example.notes

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY id DESC") // Ambil semua, urut dari yang terbaru [cite: 72]
    fun getAll(): Flow<List<Note>> // Menggunakan Flow agar UI update otomatis [cite: 73]

    @Insert
    suspend fun insert(note: Note)

    @Update
    suspend fun update(note: Note)

    @Delete
    suspend fun delete(note: Note)
}