package com.dharmendar.waveethemusicplayer.domain.repository

import com.dharmendar.waveethemusicplayer.domain.model.Audio
import kotlinx.coroutines.flow.Flow

interface FavouriteRepository {
    suspend fun insetFavouriteId(musicId: Long)
    fun observeFavoriteSongs(): Flow<List<Audio>>
    suspend fun removeFavouriteItem(itemId: Long)
    suspend fun isFavorite(musicId: Long): Boolean
    fun observeFavoriteIds(): Flow<Set<Long>>
}