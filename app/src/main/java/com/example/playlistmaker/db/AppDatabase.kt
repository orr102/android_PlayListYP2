package com.example.playlistmaker.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SongEntity::class, PlaylistEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun songData(): SongDao
    abstract fun playlistData(): PlaylistDao

    companion object {
        @Volatile
        private var dbInstance: AppDatabase? = null

        fun getInstance(ctx: Context): AppDatabase {
            return dbInstance ?: synchronized(this) {
                Room.databaseBuilder(
                    ctx.applicationContext,
                    AppDatabase::class.java,
                    "media_storage.db"
                ).fallbackToDestructiveMigration().build().also { dbInstance = it }
            }
        }
    }
}