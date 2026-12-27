package com.example.vynil.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.vynil.core.database.dao.PlaylistDao
import com.example.vynil.core.database.entity.PlaylistEntity
import com.example.vynil.core.database.entity.PlaylistSongEntity

@Database(
    entities = [
        PlaylistEntity::class,
        PlaylistSongEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VynilDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao
}
