package com.example.playlistmaker.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(item: PlaylistEntity)

    @Update
    suspend fun update(item: PlaylistEntity)

    @Query("SELECT * FROM playlists_table")
    fun fetchAll(): Flow<List<PlaylistEntity>>
}