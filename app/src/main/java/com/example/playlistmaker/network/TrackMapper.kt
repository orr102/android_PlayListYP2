package com.example.playlistmaker.network

import com.example.playlistmaker.model.Song

object TrackMapper {
    fun convert(dto: ApiTrack): Song {
        return with(dto) {
            Song(
                uid = trackUid ?: 0L,
                title = trackLabel.orEmpty(),
                creator = performer.orEmpty(),
                length = durationMs ?: 0L,
                image = linkImage.orEmpty(),
                albumTitle = albumLabel,
                year = dateLabel,
                style = styleLabel,
                region = region,
                streamUrl = audioUrl
            )
        }
    }
}