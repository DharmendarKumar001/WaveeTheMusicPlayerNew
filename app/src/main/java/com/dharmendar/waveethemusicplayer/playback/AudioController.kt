package com.dharmendar.waveethemusicplayer.playback

import android.content.ComponentName
import android.content.Context
import android.os.SystemClock
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

@Singleton
class AudioController @Inject constructor(@ApplicationContext context: Context) {

    companion object {
        private const val TAG = "AudioController"
    }

    private val appContext = context.applicationContext

    private val sessionToken = SessionToken(appContext, ComponentName(appContext, PlaybackService::class.java))

    private val _playbackState = MutableStateFlow(AudioPlaybackState())
    val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    private var _queueSongs = MutableStateFlow<List<Audio>>(emptyList())
    val queueSongs: StateFlow<List<Audio>> = _queueSongs.asStateFlow()

    private val _isQueueLoaded = MutableStateFlow(false)
    val isQueueLoaded: StateFlow<Boolean> = _isQueueLoaded.asStateFlow()

    private var mediaController: MediaController? = null

    private var isReleased = false

    // AudioController
    private val _positionTrigger = MutableStateFlow(0)


    @OptIn(ExperimentalCoroutinesApi::class)
    val positionMs: Flow<Long> = combine(
        _playbackState.map { it.isPlaying }.distinctUntilChanged(),
        _positionTrigger,
    ) { isPlaying, _ -> isPlaying }
        .flatMapLatest { isPlaying ->
            flow {
                emit(currentPositionNow())
                while (isPlaying) {
                    delay(500.milliseconds)
                    emit(currentPositionNow())
                }
            }
        }
        .distinctUntilChanged()

    private fun currentPositionNow(): Long =
        mediaController?.currentPosition?.coerceAtLeast(0L) ?: 0L

    private val playerLister = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            Log.d(TAG, "onIsPlayingChanged: isPlaying = $isPlaying")
            updatePlaybackState()
        }

        override fun onTimelineChanged(timeline: Timeline, reason: Int) {
            super.onTimelineChanged(timeline, reason)
//            updateQueue()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            Log.d(TAG, "onPlaybackStateChanged: playbackState = $playbackState")
            updatePlaybackState()
        }

        override fun onPositionDiscontinuity(
            oldPosition: Player.PositionInfo,
            newPosition: Player.PositionInfo,
            reason: Int
        ) {
            _positionTrigger.update { it + 1 }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            Log.d(
                TAG,
                "onMediaItemTransition: title = ${mediaItem?.mediaMetadata?.title}, reason = $reason"
            )
            updatePlaybackState()
            mediaController?.mediaItemCount?.let {
                val isLastSong = mediaController?.currentPeriodIndex == (it - 1)
                if (isLastSong) {
                    mediaController?.repeatMode = Player.REPEAT_MODE_ALL
                }
            }
        }


        override fun onPlayerError(error: PlaybackException) {
            Log.e(TAG, "onPlayerError: ${error.message}", error)
            _playbackState.update {
                it.copy(error = error.message ?: "Playback Error")
            }

        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            super.onRepeatModeChanged(repeatMode)
            _playbackState.update {
                it.copy(repeatMode = repeatMode)
            }
            Log.d(TAG, "Repeat mode: $repeatMode")
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            super.onShuffleModeEnabledChanged(shuffleModeEnabled)
            updatePlaybackState()
        }

    }

//    private fun updateQueue() {
//        val controller = mediaController ?: return
//        _queueSongs.value = List(controller.mediaItemCount) { i ->
//            val item = controller.getMediaItemAt(i)
//            Audio(
//                id = item.mediaId.toLongOrNull() ?: -1L,
//                title = item.mediaMetadata.title?.toString().orEmpty(),
//                size = 0L,
//                uri = null,
//                artist = item.mediaMetadata.artist?.toString().orEmpty(),
//                duration = item.mediaMetadata.durationMs ?: 0L,
//                artworkUri = item.mediaMetadata.artworkUri,
//            )
//        }
//        _isQueueLoaded.value = true
//    }

//    fun seekingFinished(){
//        _playbackState.update { state ->
//            state.copy(
//                isSeeking = false
//            )
//        }
//    }


    private var controllerFuture =
        MediaController.Builder(context.applicationContext, sessionToken).buildAsync()

    init {
        mediaController?.let { controller ->
            updatePlaybackState()

        }
        //
        Log.d("Perf", "connect start: ${SystemClock.elapsedRealtime()}")
        controllerFuture.addListener(
            {
                runCatching { controllerFuture.get() }
                    .onSuccess { controller ->
                        Log.d("Perf", "connected: ${SystemClock.elapsedRealtime()}")
                        if (isReleased) {
                            controller.release()
                            return@onSuccess
                        }
                        mediaController = controller
                        controller.addListener(playerLister)
//                        updateQueue()
                        updatePlaybackState()
                    }
                    .onFailure { error ->
                        Log.e(TAG, "Failed to connect: ${error.message}", error)
                        if (!isReleased) {
                            _playbackState.update {
                                it.copy(
                                    error = error.message ?: "Could not connect to music service"
                                )
                            }
                        }
                    }
            },
            ContextCompat.getMainExecutor(context)   // guaranteed main thread
        )
    }

    // 7. Update our playback state
    fun updatePlaybackState() {
        val controller = mediaController ?: return
        Log.d(
            TAG,
            "updatePlaybackState: isPlaying = ${controller.isPlaying}, song = ${controller.currentMediaItem?.mediaMetadata?.title}"
        )

        _playbackState.update { currentState ->
            currentState.copy(
                currentSongId = controller.currentMediaItem?.mediaId?.toLongOrNull(),

                isPlaying = controller.isPlaying,

                isBuffering =
                    controller.playbackState == Player.STATE_BUFFERING,

                currentSongThumbnail = controller.currentMediaItem?.mediaMetadata?.artworkUri,

                isShuffle = controller.shuffleModeEnabled,

                currentSong = controller.currentMediaItem
                    ?.mediaMetadata?.title?.toString(),

                artist = controller.currentMediaItem
                    ?.mediaMetadata?.artist?.toString(),

//                currentPosition = controller.currentPosition.coerceAtLeast(0),

                duration = controller.duration.coerceAtLeast(0)
                    .takeIf { it != C.TIME_UNSET } ?: 0L,

                error = null
            )
        }
    }

    // 8. Playback controls

    fun moveMusicIndex(currentIndex: Int, newIndex: Int) {
        val controller = mediaController ?: return
        val count = controller.mediaItemCount
        if (currentIndex !in 0 until count || newIndex !in 0 until count || currentIndex == newIndex) return
        controller.moveMediaItem(currentIndex, newIndex)
        if (currentIndex in _queueSongs.value.indices && newIndex in _queueSongs.value.indices) {
            val list = _queueSongs.value.toMutableList()
            val item = list.removeAt(currentIndex)
            list.add(newIndex, item)
            _queueSongs.value = list
        }
    }

    fun removeMusicFromQueue(removeIndex: Int) {
        mediaController?.removeMediaItem(removeIndex)
        if (removeIndex in _queueSongs.value.indices) {
            val list = _queueSongs.value.toMutableList()
            list.removeAt(removeIndex)
            _queueSongs.value = list
        }
    }

    fun clearQueue() {
        mediaController?.clearMediaItems()
        _queueSongs.value = emptyList()
        updatePlaybackState()
    }

//    suspend fun updateCurrentPositionFrequently() {
//        mediaController?.let { controller ->
//            while (controller.isPlaying) {
//                _playbackState.update { currentState ->
//                    currentState.copy(
//                        currentPosition = controller.currentPosition.coerceAtLeast(0)
//                    )
//                }
//                delay(500.milliseconds)
//            }
//        }
//    }

    fun setRepeatMode(mode: Int) {
        mediaController?.repeatMode = mode
    }

    fun playPauseToggle() {
        mediaController?.let { controller ->
            if (controller.isPlaying) {
                controller.pause()
            } else {
                controller.play()
            }
        }
    }

    fun toggleRepeatMode() {
        val controller = mediaController ?: return

        controller.repeatMode = when (controller.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ONE
            Player.REPEAT_MODE_ONE -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_OFF
            else -> Player.REPEAT_MODE_OFF
        }
    }


    fun seekTo(position: Long) {
//        _playbackState.update { state ->
//            state.copy(
//                isSeeking = true
//            )
//        }
        mediaController?.seekTo(position)
    }

    fun seekToQueueItem(index: Int) {
        mediaController?.let { controller ->
            val count = controller.mediaItemCount
            if (index in 0 until count) {
                controller.seekToDefaultPosition(index)
                controller.play()
                updatePlaybackState()
            }
        }
    }

    fun skipToNext() {
        mediaController?.seekToNext()
    }

    fun seekToPrevious() {
        Log.d(TAG, "skipToPrevious() called")
        mediaController?.seekToPrevious()
    }

    fun playMusicsFromQueue() {
        mediaController?.let { controller ->
            if (!controller.isPlaying) {

                mediaController?.clearMediaItems()
            }
        }
    }

    fun playMediaItem(audio: Audio) {
        Log.d(TAG, "playMediaItem() called: audio = $audio")
        mediaController?.let { controller ->
            controller.setMediaItem(
                MediaItem.Builder().apply {
                    setUri(audio.uri)
                    setMediaMetadata(
                        MediaMetadata.Builder().apply {
                            setArtworkUri(audio.artworkUri)
                            setMediaId("${audio.id}")
                            setTitle(audio.title)
                            setArtist(audio.artist)
                        }.build()
                    )
                }.build()
            )
            controller.prepare()
            controller.play()
        }

    }

    fun addMedia(audio: Audio) {
        Log.d(TAG, "addMedia() called: audioUri = ${audio.uri}")
        mediaController?.let { controller ->
            controller.addMediaItem(
                MediaItem.Builder().apply {
                    setUri(audio.uri)
                    setMediaMetadata(
                        MediaMetadata.Builder().apply {
                            setArtworkUri(audio.artworkUri)
                            setMediaId("${audio.id}")
                            setTitle(audio.title)
                            setArtist(audio.artist)
                        }.build()
                    )
                }.build()
            )
        }
    }

    fun playFromList(audios: List<Audio>, startIndex: Int) {
        Log.d(TAG, "playFromList() called: size = ${audios.size}, startIndex = $startIndex")
        _queueSongs.value = audios
        mediaController?.let { controller ->
            val mediaItems = audios.map { audio ->
                MediaItem.Builder().apply {
                    setUri(audio.uri)
                    setMediaMetadata(
                        MediaMetadata.Builder().apply {
                            setArtworkUri(audio.artworkUri)
                            setMediaId("${audio.id}")
                            setTitle(audio.title)
                            setArtist(audio.artist)
                            Log.d(TAG, "Artist Name: ${audio.artist}")
                        }.build()
                    )
                }.build()
            }


            controller.setMediaItems(
                mediaItems,
                startIndex,
                0L
            )
            controller.prepare()
            controller.play()

            updatePlaybackState()
        }
    }

    fun toggleShuffleMode() {
        mediaController?.let { controller ->
            controller.shuffleModeEnabled = !controller.shuffleModeEnabled
        }
    }

}
