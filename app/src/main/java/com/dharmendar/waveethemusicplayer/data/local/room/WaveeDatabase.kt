package com.dharmendar.waveethemusicplayer.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dharmendar.waveethemusicplayer.data.local.room.favourite.FavouriteDao
import com.dharmendar.waveethemusicplayer.data.local.room.favourite.FavouriteEntity
import com.dharmendar.waveethemusicplayer.data.local.room.playlist.PlaylistDao
import com.dharmendar.waveethemusicplayer.data.local.room.playlist.PlaylistEntity
import com.dharmendar.waveethemusicplayer.data.local.room.playlist.PlaylistSongEntity

@Database(entities = [
//    WaveeEntity::class,
    FavouriteEntity::class,
    PlaylistEntity::class,
    PlaylistSongEntity::class,
//    QueueItem::class
], version = 1, exportSchema = true)
@TypeConverters
abstract class WaveeDatabase : RoomDatabase() {
//    abstract fun waveeDao(): WaveeDao
    abstract fun favouriteDao(): FavouriteDao
    abstract fun playlistDao(): PlaylistDao
//    abstract fun queueDao(): QueueDao
}