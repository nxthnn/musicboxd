package com.nathan.musicboxd.data.repository

import com.nathan.musicboxd.data.remote.MusicBrainzApi
import com.nathan.musicboxd.data.remote.dto.ArtistCreditDto
import com.nathan.musicboxd.data.remote.dto.ReleaseDto
import com.nathan.musicboxd.data.remote.dto.ReleaseGroupDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import retrofit2.HttpException

data class AlbumSummary(
    val id: String,
    val title: String,
    val artist: String,
    val year: String?,
    val type: String?
)

data class AlbumDetail(
    val title: String,
    val artist: String,
    val year: String?,
    val tracks: List<Track>
)

data class Track(
    val number: Int,
    val title: String,
    val lengthSeconds: Long?
)

class MusicRepository(
    private val api: MusicBrainzApi = MusicBrainzApi.create()
) {

    suspend fun searchAlbums(query: String): Result<List<AlbumSummary>> {
        if (query.isBlank()) return Result.success(emptyList())

        return try {
            val response = withRetryOnBusy { api.searchReleaseGroups(query.trim()) }
            Result.success(response.releaseGroups.orEmpty().map { it.toSummary() })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // The album ID from search is a release-group ID. Find its first release,
    // then load that release's tracks.
    suspend fun getAlbumDetail(releaseGroupId: String): Result<AlbumDetail> {
        return try {
            val release = api.getReleasesForGroup(releaseGroupId)
                .releases.orEmpty().firstOrNull()
                ?: return Result.failure(IllegalStateException("No release found for this album."))

            Result.success(api.getRelease(release.id).toAlbumDetail())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    private suspend fun <T> withRetryOnBusy(block: suspend () -> T): T {
        var attempt = 0
        while (true) {
            try {
                return block()
            } catch (e: HttpException) {
                if (e.code() != 503 || attempt >= 2) throw e
                attempt++
                delay(1500L * attempt)
            }
        }
    }
}

private fun ReleaseGroupDto.toSummary() = AlbumSummary(
    id = id,
    title = title,
    artist = artistCredit.orEmpty().toArtistName(),
    year = firstReleaseDate?.take(4)?.takeIf { it.isNotBlank() },
    type = primaryType
)

private fun ReleaseDto.toAlbumDetail() = AlbumDetail(
    title = title.orEmpty().ifBlank { "Untitled" },
    artist = artistCredit.orEmpty().toArtistName(),
    year = date?.take(4)?.takeIf { it.isNotBlank() },
    tracks = media.orEmpty()
        .flatMap { it.tracks.orEmpty() }
        .mapIndexed { index, track ->
            Track(
                number = track.position ?: (index + 1),
                title = track.title.orEmpty(),
                lengthSeconds = track.length?.div(1000)
            )
        }
)

private fun List<ArtistCreditDto>.toArtistName(): String =
    joinToString("") { it.name + (it.joinPhrase ?: "") }.ifBlank { "Unknown artist" }