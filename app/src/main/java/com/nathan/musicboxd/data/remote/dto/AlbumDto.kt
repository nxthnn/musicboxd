package com.nathan.musicboxd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ReleaseGroupDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("primary-type") val primaryType: String? = null,
    @SerializedName("first-release-date") val firstReleaseDate: String? = null,
    @SerializedName("artist-credit") val artistCredit: List<ArtistCreditDto>? = null
)

data class ArtistCreditDto(
    @SerializedName("name") val name: String,
    @SerializedName("joinphrase") val joinPhrase: String? = null
)