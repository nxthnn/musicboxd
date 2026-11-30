package com.nathan.musicboxd.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nathan.musicboxd.data.local.AppDatabase
import com.nathan.musicboxd.data.repository.AlbumDetail
import com.nathan.musicboxd.data.repository.DiaryRepository
import com.nathan.musicboxd.data.repository.MusicRepository
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class AlbumDetailUiState(
    val isLoading: Boolean = false,
    val album: AlbumDetail? = null,
    val errorMessage: String? = null,
    val rating: Int = 0,
    val note: String = "",
    val isSaving: Boolean = false,
    val savedMessage: String? = null
)

class AlbumDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MusicRepository()
    private val diaryRepository = DiaryRepository(
        AppDatabase.getInstance(application).diaryDao()
    )

    private val _uiState = MutableStateFlow(AlbumDetailUiState())
    val uiState: StateFlow<AlbumDetailUiState> = _uiState.asStateFlow()

    private var loadedId: String? = null
    private var job: Job? = null

    fun load(albumId: String) {
        if (albumId == loadedId) return
        loadedId = albumId
        job?.cancel()
        job = viewModelScope.launch {
            delay(500)
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getAlbumDetail(albumId).fold(
                onSuccess = { album -> _uiState.update { it.copy(isLoading = false, album = album) } },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.toUserMessage())
                    }
                }
            )
        }
    }

    fun retry() {
        val id = loadedId ?: return
        loadedId = null
        load(id)
    }

    fun onRatingChange(rating: Int) {
        _uiState.update { it.copy(rating = rating, savedMessage = null) }
    }

    fun onNoteChange(note: String) {
        _uiState.update { it.copy(note = note, savedMessage = null) }
    }

    fun saveListen(albumId: String) {
        val state = _uiState.value
        val album = state.album ?: return

        if (state.rating == 0) {
            _uiState.update { it.copy(savedMessage = "Pick a rating first.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, savedMessage = null) }
            try {
                diaryRepository.logListen(
                    albumId = albumId,
                    albumTitle = album.title,
                    artist = album.artist,
                    rating = state.rating,
                    note = state.note.trim()
                )
                _uiState.update {
                    it.copy(isSaving = false, rating = 0, note = "", savedMessage = "Saved to your diary.")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSaving = false, savedMessage = "Couldn't save. Please try again.")
                }
            }
        }
    }

    private fun Throwable.toUserMessage(): String = when {
        this is IOException -> "No internet connection. Check your connection and try again."
        this is HttpException && code() == 503 -> "MusicBrainz is busy right now. Try again in a moment."
        else -> "Couldn't load this album. Please try again."
    }
}