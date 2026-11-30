package com.nathan.musicboxd.ui.search

import com.nathan.musicboxd.data.repository.AlbumSummary

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val results: List<AlbumSummary> = emptyList(),
    val hasSearched: Boolean = false,
    val errorMessage: String? = null
)