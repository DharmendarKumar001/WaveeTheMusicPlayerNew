package com.dharmendar.waveethemusicplayer.di

import com.dharmendar.waveethemusicplayer.data.repository.AudioRepositoryImpl
import com.dharmendar.waveethemusicplayer.data.repository.FavouriteRepositoryImpl
import com.dharmendar.waveethemusicplayer.data.repository.HomeRepositoryImpl
import com.dharmendar.waveethemusicplayer.data.repository.PlaylistRepositoryImpl
import com.dharmendar.waveethemusicplayer.domain.repository.AudioRepository
import com.dharmendar.waveethemusicplayer.domain.repository.FavouriteRepository
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
import com.dharmendar.waveethemusicplayer.domain.repository.PlaylistRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindHomeRepository(impl: HomeRepositoryImpl): HomeRepository

    @Binds
    @Singleton
    abstract fun bindAudioRepository(impl: AudioRepositoryImpl): AudioRepository

    @Binds
    @Singleton
    abstract fun bindPlaylistRepository(impl: PlaylistRepositoryImpl): PlaylistRepository

    @Binds
    @Singleton
    abstract fun bindFavouriteRepository(impl: FavouriteRepositoryImpl): FavouriteRepository
}
