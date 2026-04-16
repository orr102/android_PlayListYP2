package com.example.playlistmaker.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_tracks_table")
data class SongEntity(
    @PrimaryKey
    val songId: Long,
    val name: String,
    val artist: String,
    val duration: Long,
    val image: String,
    val album: String?,
    val date: String?,
    val style: String?,
    val region: String?,
    val url: String?,
    val timestamp: Long
)