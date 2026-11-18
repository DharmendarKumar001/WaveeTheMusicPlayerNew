package com.dharmendar.waveethemusicplayer.data.repository

import android.content.Context
import com.dharmendar.waveethemusicplayer.common.AppError
import com.dharmendar.waveethemusicplayer.data.mapper.toDomain
import com.dharmendar.waveethemusicplayer.data.source.MediaStoreDataSource
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.repository.AudioRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import com.dharmendar.waveethemusicplayer.common.Result

class AudioRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val mediaStoreDataSource: MediaStoreDataSource
) : AudioRepository {

    override fun getAllSongs(): Flow<Result<List<Audio>>> {
        return flow {
            try {
                val audios = mediaStoreDataSource.queryMediaStore()
                emit(Result.Success(audios.map { it.toDomain() }))
            } catch (e: CancellationException) {
//                throw e
                emit(Result.Error(AppError.Cancel))
            } catch (e: Exception) {
                emit(Result.Error(AppError.Unknown("Unknown Error")))
            }
        }
    }
}