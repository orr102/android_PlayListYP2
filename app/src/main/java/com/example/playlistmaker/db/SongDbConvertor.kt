package com.example.playlistmaker.db

import com.example.playlistmaker.model.Song

class SongDbConvertor {

    fun transform(entity: SongEntity): Song {
        return Song(
            uid = entity.songId,
            title = entity.name,
            creator = entity.artist,
            length = entity.duration,
            image = entity.image,
            albumTitle = entity.album,
            year = entity.date,
            style = entity.style,
            region = entity.region,
            streamUrl = entity.url
        )
    }

    fun reverse(song: Song): SongEntity {
        return SongEntity(
            songId = song.uid,
            name = song.title,
            artist = song.creator,
            duration = song.length,
            image = song.image,
            album = song.albumTitle,
            date = song.year,
            style = song.style,
            region = song.region,
            url = song.streamUrl,
            timestamp = System.currentTimeMillis()
        )
    }
}