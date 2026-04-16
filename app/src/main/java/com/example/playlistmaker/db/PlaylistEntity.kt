package com.example.playlistmaker.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlists_table")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true)
    val pid: Int = 0,
    val title: String,
    val note: String?,
    val imageLocation: String?,
    val contentIds: String,
    val size: Int
)