package com.nathan.musicboxd.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nathan.musicboxd.data.repository.AlbumDetail
import com.nathan.musicboxd.data.repository.MusicRepository
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class AlbumDetailUiState(
    val isLoading: Boolean = false,
    val album: AlbumDetail? = null,
    val errorMessage: String? = null
)

class AlbumDetailViewModel : ViewModel() {

    private val repository = MusicRepository()

    private val _uiState = MutableStateFlow(AlbumDetailUiState())
    val uiState: StateFlow<AlbumDetailUiState> = _uiState.asStateFlow()

    private var loadedId: String? = null
    private var job: Job? = null

    // Safe to call again after rotation: it skips the request if this album is already loaded.
    fun load(albumId: String) {
        if (albumId == loadedId) return
        loadedId = albumId
        job?.cancel()
        job = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getAlbumDetail(albumId).fold(
                onSuccess = { album -> _uiState.value = AlbumDetailUiState(album = album) },
                onFailure = { error ->
                    _uiState.value = AlbumDetailUiState(errorMessage = error.toUserMessage())
                }
            )
        }
    }

    fun retry() {
        val id = loadedId ?: return
        loadedId = null
        load(id)
    }

    private fun Throwable.toUserMessage(): String = when {
        this is IOException -> "No internet connection. Check your connection and try again."
        this is HttpException && code() == 503 -> "MusicBrainz is busy right now. Try again in a moment."
        else -> "Couldn't load this album. Please try again."
    }
}