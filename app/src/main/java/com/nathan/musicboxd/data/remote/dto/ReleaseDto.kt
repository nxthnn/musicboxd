package com.nathan.musicboxd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ReleaseListResponse(
    @SerializedName("releases") val releases: List<ReleaseDto>? = null
)

data class ReleaseDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String? = null,
    @SerializedName("date") val date: String? = null,
    @SerializedName("artist-credit") val artistCredit: List<ArtistCreditDto>? = null,
    @SerializedName("media") val media: List<MediumDto>? = null
)

data class MediumDto(
    @SerializedName("tracks") val tracks: List<TrackDto>? = null
)

data class TrackDto(
    @SerializedName("position") val position: Int? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("length") val length: Long? = null // milliseconds
)