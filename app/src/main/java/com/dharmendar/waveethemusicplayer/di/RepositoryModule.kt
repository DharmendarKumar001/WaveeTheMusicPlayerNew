package com.dharmendar.waveethemusicplayer.di

import com.dharmendar.waveethemusicplayer.data.repository.FakeHomeRepository
import com.dharmendar.waveethemusicplayer.domain.repository.HomeRepository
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
    abstract fun bindHomeRepository(
        fakeHomeRepository: FakeHomeRepository
    ): HomeRepository
}
