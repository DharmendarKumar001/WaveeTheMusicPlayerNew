package com.dharmendar.waveethemusicplayer.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dharmendar.waveethemusicplayer.data.local.room.favourite.FavouriteDao
import com.dharmendar.waveethemusicplayer.data.local.room.favourite.FavouriteEntity
import com.dharmendar.waveethemusicplayer.data.local.room.playlist.PlaylistConverters
import com.dharmendar.waveethemusicplayer.data.local.room.playlist.PlaylistDao
import com.dharmendar.waveethemusicplayer.data.local.room.playlist.PlaylistEntity

@Database(
    entities = [
        FavouriteEntity::class,
        PlaylistEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(PlaylistConverters::class)
abstract class WaveeDatabase : RoomDatabase() {
    abstract fun favouriteDao(): FavouriteDao
    abstract fun playlistDao(): PlaylistDao
}
