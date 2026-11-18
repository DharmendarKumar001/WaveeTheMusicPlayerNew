package com.dharmendar.waveethemusicplayer.di

import android.content.Context
import com.dharmendar.waveethemusicplayer.data.source.MediaStoreDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MediaSourceModule {

    @Provides
    @Singleton
    fun provideMediaStoreDataSource(@ApplicationContext context: Context): MediaStoreDataSource {
        return MediaStoreDataSource(context)
    }
}
