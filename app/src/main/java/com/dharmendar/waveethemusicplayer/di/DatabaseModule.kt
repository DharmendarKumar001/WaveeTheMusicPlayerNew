package com.dharmendar.waveethemusicplayer.di

import android.content.Context
import androidx.room.Room
import com.dharmendar.waveethemusicplayer.data.local.room.WaveeDatabase
import com.dharmendar.waveethemusicplayer.data.local.room.favourite.FavouriteDao
import com.dharmendar.waveethemusicplayer.data.local.room.playlist.PlaylistDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideWaveeDatabase(@ApplicationContext context: Context): WaveeDatabase {
        return Room.databaseBuilder<WaveeDatabase>(
            context,
            "wavee_db"
        ).fallbackToDestructiveMigration(true)
            .build()
    }

    @Provides
    @Singleton
    fun providePlaylistDao(db: WaveeDatabase): PlaylistDao = db.playlistDao()

    @Provides
    @Singleton
    fun provideFavouriteDao(db: WaveeDatabase): FavouriteDao = db.favouriteDao()
}
