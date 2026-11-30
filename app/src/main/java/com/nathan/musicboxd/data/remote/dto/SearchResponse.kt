package com.nathan.musicboxd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ReleaseGroupSearchResponse(
    @SerializedName("count") val count: Int = 0,
    @SerializedName("release-groups") val releaseGroups: List<ReleaseGroupDto>? = null
)