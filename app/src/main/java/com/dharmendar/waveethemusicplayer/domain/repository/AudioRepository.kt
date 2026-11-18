package com.dharmendar.waveethemusicplayer.domain.repository

import com.dharmendar.waveethemusicplayer.common.Result
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import kotlinx.coroutines.flow.Flow

interface AudioRepository {
    fun getAllSongs(): Flow<Result<List<Audio>>>
}