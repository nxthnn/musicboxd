package com.nathan.musicboxd.data.repository

import com.nathan.musicboxd.data.local.DiaryDao
import com.nathan.musicboxd.data.local.DiaryEntry
import kotlinx.coroutines.flow.Flow

class DiaryRepository(private val dao: DiaryDao) {

    fun observeEntries(): Flow<List<DiaryEntry>> = dao.observeAll()

    suspend fun logListen(
        albumId: String,
        albumTitle: String,
        artist: String,
        rating: Int,
        note: String
    ): Long = dao.insert(
        DiaryEntry(
            albumId = albumId,
            albumTitle = albumTitle,
            artist = artist,
            rating = rating,
            note = note,
            loggedAt = System.currentTimeMillis()
        )
    )

    suspend fun updateEntry(entry: DiaryEntry) = dao.update(entry)

    suspend fun deleteEntry(entry: DiaryEntry) = dao.delete(entry)
}