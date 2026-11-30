package com.nathan.musicboxd.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diary_entries")
data class DiaryEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val albumId: String,
    val albumTitle: String,
    val artist: String,
    val rating: Int,      // 1 to 5 stars
    val note: String,
    val loggedAt: Long    // epoch milliseconds
)