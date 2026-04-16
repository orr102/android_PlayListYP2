package com.example.playlistmaker.network

import com.google.gson.annotations.SerializedName

data class SearchResponse(
    @SerializedName("resultCount")
    val total: Int,
    @SerializedName("results")
    val entries: List<ApiTrack>
)

data class ApiTrack(
    @SerializedName("trackId")
    val trackUid: Long?,
    @SerializedName("trackName")
    val trackLabel: String?,
    @SerializedName("artistName")
    val performer: String?,
    @SerializedName("trackTimeMillis")
    val durationMs: Long?,
    @SerializedName("artworkUrl100")
    val linkImage: String?,
    @SerializedName("collectionName")
    val albumLabel: String?,
    @SerializedName("releaseDate")
    val dateLabel: String?,
    @SerializedName("primaryGenreName")
    val styleLabel: String?,
    @SerializedName("country")
    val region: String?,
    @SerializedName("previewUrl")
    val audioUrl: String?
)