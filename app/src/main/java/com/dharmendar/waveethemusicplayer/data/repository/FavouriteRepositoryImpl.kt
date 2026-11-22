package com.dharmendar.waveethemusicplayer.data.repository

import com.dharmendar.waveethemusicplayer.data.local.room.favourite.FavouriteDao
import com.dharmendar.waveethemusicplayer.data.local.room.favourite.FavouriteEntity
import com.dharmendar.waveethemusicplayer.data.mapper.toDomain
import com.dharmendar.waveethemusicplayer.data.source.MediaStoreDataSource
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.repository.FavouriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class FavouriteRepositoryImpl @Inject constructor(
    private val favouriteDao: FavouriteDao,
    private val mediaStoreDataSource: MediaStoreDataSource,
) : FavouriteRepository {

    override suspend fun insetFavouriteId(musicId: Long) {
        favouriteDao.insetFavouriteId(FavouriteEntity(musicId = musicId))
    }

    override suspend fun removeFavouriteItem(itemId: Long) {
        favouriteDao.removeFavouriteItem(itemId)
    }

    override suspend fun isFavorite(musicId: Long): Boolean {
        return favouriteDao.isFavorite(musicId)
    }

    override fun observeFavoriteIds(): Flow<Set<Long>> {
        return favouriteDao.observeAllFavouriteItems().map { list ->
            list.map { it.musicId }.toSet()
        }
    }

    override fun observeFavoriteSongs(): Flow<List<Audio>> = flow {
        val allSongs = mediaStoreDataSource.queryMediaStore().map { it.toDomain() }
        favouriteDao.observeAllFavouriteItems().collect { favourites ->
            val favIds = favourites.map { it.musicId }.toSet()
            val favSongs = allSongs.filter { it.id in favIds }.map { it.copy(isFavorite = true) }
            emit(favSongs)
        }
    }
}
