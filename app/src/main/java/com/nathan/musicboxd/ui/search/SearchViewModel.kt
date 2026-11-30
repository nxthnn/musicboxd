package com.nathan.musicboxd.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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

class SearchViewModel : ViewModel() {

    private val repository = MusicRepository()

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    // Called on every keystroke. Waits 500 ms after typing stops, which also
    // keeps requests under MusicBrainz's rate limit.
    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(500)
            runSearch(newQuery)
        }
    }

    // Called by the Retry button after an error.
    fun retry() {
        val query = _uiState.value.query
        searchJob?.cancel()
        searchJob = viewModelScope.launch { runSearch(query) }
    }

    private suspend fun runSearch(query: String) {
        if (query.isBlank()) {
            _uiState.update {
                it.copy(results = emptyList(), hasSearched = false, isLoading = false, errorMessage = null)
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        repository.searchAlbums(query).fold(
            onSuccess = { albums ->
                _uiState.update {
                    it.copy(isLoading = false, results = albums, hasSearched = true)
                }
            },
            onFailure = { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        results = emptyList(),
                        hasSearched = true,
                        errorMessage = error.toUserMessage()
                    )
                }
            }
        )
    }

    private fun Throwable.toUserMessage(): String = when {
        this is IOException -> "No internet connection. Check your connection and try again."
        this is HttpException && code() == 503 -> "MusicBrainz is busy right now. Try again in a moment."
        else -> "Something went wrong. Please try again."
    }
}