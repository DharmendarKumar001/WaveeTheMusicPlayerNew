package com.dharmendar.waveethemusicplayer.domain.repository

import com.dharmendar.waveethemusicplayer.common.Result
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import kotlinx.coroutines.flow.Flow

interface AudioRepository {
    fun getAllSongs(sortOrder: SortOrder): Flow<Result<List<Audio>>>
}