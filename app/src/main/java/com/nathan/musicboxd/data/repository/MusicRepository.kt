package com.nathan.musicboxd.data.repository

import com.nathan.musicboxd.data.remote.MusicBrainzApi
import com.nathan.musicboxd.data.remote.dto.ReleaseGroupDto
import kotlinx.coroutines.CancellationException

// The app's own model, so screens never depend on the API's JSON shape.
data class AlbumSummary(
    val id: String,
    val title: String,
    val artist: String,
    val year: String?,
    val type: String?
)

class MusicRepository(
    private val api: MusicBrainzApi = MusicBrainzApi.create()
) {

    suspend fun searchAlbums(query: String): Result<List<AlbumSummary>> {
        if (query.isBlank()) return Result.success(emptyList())

        return try {
            val response = api.searchReleaseGroups(query.trim())
            Result.success(response.releaseGroups.orEmpty().map { it.toSummary() })
        } catch (e: CancellationException) {
            throw e // let coroutine cancellation through
        } catch (e: Exception) {
            Result.failure(e) // network errors, HTTP 503 rate limits, bad JSON
        }
    }
}

private fun ReleaseGroupDto.toSummary() = AlbumSummary(
    id = id,
    title = title,
    artist = artistCredit.orEmpty()
        .joinToString("") { it.name + (it.joinPhrase ?: "") }
        .ifBlank { "Unknown artist" },
    year = firstReleaseDate?.take(4)?.takeIf { it.isNotBlank() },
    type = primaryType
)