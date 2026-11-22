package com.dharmendar.waveethemusicplayer.data.local.room.favourite

import androidx.room.Dao

import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
//import com.dharmendar.waveethemusicplayer.view.components.Result
import kotlinx.coroutines.flow.Flow

@Dao
interface FavouriteDao {

    @Query("SELECT * FROM favourite_songs")
    suspend fun getAllFavouriteItems(): List<FavouriteEntity>

    @Query("SELECT * FROM favourite_songs")
    fun observeAllFavouriteItems(): Flow<List<FavouriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insetFavouriteId(favouriteItem: FavouriteEntity)

//    @Query("SELECT * FROM favourite_songs WHERE musicId = :musicId")
//    suspend fun getFavouriteItem(musicId: Long): FavouriteEntity

    @Query("DELETE from favourite_songs where musicId = :musicId")
    suspend fun removeFavouriteItem(musicId: Long)

    @Query("SELECT EXISTS(SELECT 1 from favourite_songs where musicId = :musicId)")
    suspend fun isFavorite(musicId: Long): Boolean
}