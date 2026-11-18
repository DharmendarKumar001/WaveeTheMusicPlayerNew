package com.dharmendar.waveethemusicplayer.data.repository
//
//import com.dharmendar.waveethemusicplayer.data.local.room.favourite.FavouriteDao
//import com.dharmendar.waveethemusicplayer.data.local.room.favourite.FavouriteEntity
//import com.dharmendar.waveethemusicplayer.domain.model.Song
//import com.dharmendar.waveethemusicplayer.domain.repository.FavouriteRepository
//import kotlinx.coroutines.flow.Flow
//import javax.inject.Inject
//
////import com.dharmendar.waveethemusicplayer.view.components.Result
//
//class FavouriteRepositoryImpl @Inject constructor(
//    private val favouriteDao: FavouriteDao
//) : FavouriteRepository{
//
//
//    override fun observeFavoriteSongs(): Flow<Result<List<Song>>> {
//        return try {
//            val favouriteItems = favouriteDao.getAllFavouriteItems()
//            val songs =
//            Result.success(favouriteItems)
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }
//
//    override fun getAllFavouriteItems(): Flow<Result<List<Song>>> {
//        return try {
//            val favouriteItems = favouriteDao.getAllFavouriteItems()
//            Result.success(favouriteItems)
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }
//
////    suspend fun getFavouriteById(musicId: Long): Result<Boolean>{
////        return try {
////            val isFavourite = favouriteDao.isFavorite(musicId)
////            Result.success(isFavourite)
////        }catch (e: Exception){
////            Result.failure(e)
////        }
////    }
//
//
//
//    override suspend fun insetFavouriteId(musicId: Long) {
//        favouriteDao.insetFavouriteId(
//            FavouriteEntity(musicId = musicId)
//        )
//    }
//
//    override suspend fun removeFavouriteItem(itemId: Long) {
//        favouriteDao.removeFavouriteItem(itemId)
//    }
//}