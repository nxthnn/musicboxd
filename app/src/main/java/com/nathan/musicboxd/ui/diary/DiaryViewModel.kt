package com.nathan.musicboxd.ui.diary

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nathan.musicboxd.data.local.AppDatabase
import com.nathan.musicboxd.data.local.DiaryEntry
import com.nathan.musicboxd.data.repository.DiaryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DiaryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DiaryRepository(AppDatabase.getInstance(application).diaryDao())

    val entries: StateFlow<List<DiaryEntry>> = repository.observeEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun changeRating(entry: DiaryEntry, rating: Int) {
        viewModelScope.launch { repository.updateEntry(entry.copy(rating = rating)) }
    }

    fun delete(entry: DiaryEntry) {
        viewModelScope.launch { repository.deleteEntry(entry) }
    }
}