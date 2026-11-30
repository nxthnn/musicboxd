package com.nathan.musicboxd.ui.navigation

object Routes {
    const val SEARCH = "search"
    const val ALBUM = "album/{albumId}"
    const val DIARY = "diary"

    fun album(albumId: String) = "album/$albumId"
}