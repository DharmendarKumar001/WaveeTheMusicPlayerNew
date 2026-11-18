package com.dharmendar.waveethemusicplayer.data.repository
//
//import com.dharmendar.waveethemusicplayer.data.local.datastore.PlaybackPreferences
//import com.dharmendar.waveethemusicplayer.data.local.room.queue.QueueDao
//import com.dharmendar.waveethemusicplayer.data.local.room.queue.QueueItem
//import kotlinx.coroutines.flow.Flow
//import javax.inject.Inject
//
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.withContext
//
//class QueueRepositoryImpl @Inject constructor(
//    private val playbackPreferences: PlaybackPreferences,
//    private val queueDao: QueueDao
//) {
//
//    fun getLastPlayedMusicIndex(): Flow<Int> {
//        return playbackPreferences.lastPlayedMusicIndex
//    }
//
//    fun getLastPlayedMusicPosition(): Flow<Long>{
//        return playbackPreferences.lastPlayedMusicPosition
//    }
//
//    suspend fun setLastPlayedMusicIndex(index: Int){
//        playbackPreferences.setLastPlayedMusicIndex(index)
//    }
//
//    suspend fun setLastPlayedMusicPosition(position: Long){
//        playbackPreferences.setLastPlayedMusicPosition(position)
//    }
//
//    suspend fun insertQueueItem(queueItem: QueueItem) = withContext(Dispatchers.IO) {
//        queueDao.insetQueue(queueItem)
//    }
//
//    suspend fun updateQueue(queueItem: QueueItem) = withContext(Dispatchers.IO) {
//        queueDao.updateQueue(queueItem)
//    }
//
//    suspend fun removeFromQueue(queueItemId: Int) = withContext(Dispatchers.IO) {
//        queueDao.removeFromQueue(queueItemId)
//    }
//
//    fun getQueue(): Flow<List<QueueItem>>{
//        return queueDao.getQueueItems()
//    }
//
//    suspend fun clearQueue() = withContext(Dispatchers.IO) {
//        queueDao.clearQueue()
//    }
//}