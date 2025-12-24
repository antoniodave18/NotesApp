package com.example.notes

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes") // Nama tabel di database [cite: 60]
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L, // ID otomatis [cite: 63]
    val title: String // Isi catatan [cite: 64]
)