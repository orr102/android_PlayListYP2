package com.example.playlistmaker.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(data: SongEntity)

    @Delete
    suspend fun removeFavorite(data: SongEntity)

    @Query("SELECT * FROM favorite_tracks_table ORDER BY timestamp DESC")
    fun loadFavorites(): Flow<List<SongEntity>>

    @Query("SELECT songId FROM favorite_tracks_table")
    fun loadFavoriteIds(): Flow<List<Long>>
}