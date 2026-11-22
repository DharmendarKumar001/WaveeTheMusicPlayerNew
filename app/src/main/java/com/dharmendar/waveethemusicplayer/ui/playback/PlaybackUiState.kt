package com.dharmendar.waveethemusicplayer.ui.playback

import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.playback.AudioPlaybackState
import com.dharmendar.waveethemusicplayer.ui.screens.songs.SongsAction

//sealed class PlaybackUiState {
//}


data class PlaybackUiState(
    val playback: AudioPlaybackState = AudioPlaybackState(),
    val queue: List<Audio> = emptyList(),
    val positionMs: Long = 0L,                 // from the ticker
    val dragPositionMs: Long? = null,          // non-null while the user drags the slider
    val isQueueSheetVisible: Boolean = false,
) {
    val displayPositionMs: Long get() = dragPositionMs ?: positionMs
    val progress: Float
        get() = if (playback.duration > 0)
            (displayPositionMs.toFloat() / playback.duration).coerceIn(0f, 1f) else 0f
}
sealed interface PlaybackAction {
    data object OnPlayPauseClick : PlaybackAction
    data object OnNextClick : PlaybackAction
    data object OnPreviousClick : PlaybackAction
    data object ToggleShuffle : PlaybackAction
    data object RepeatToggle : PlaybackAction
    data class SeekChange(val positionMs: Long) : PlaybackAction   // while dragging
    data object SeekFinished : PlaybackAction                      // on release
    data class PlayFromList(val audios: List<Audio>, val index: Int) : PlaybackAction
    data class PlayAudio(val audio: Audio) : PlaybackAction
    data class MoveMusicIndex(val from:Int, val to: Int): PlaybackAction
    data class RemoveFromQueue(val index: Int): PlaybackAction
    data class SeekToQueueIndex(val index: Int) : PlaybackAction
    data object ClearQueue : PlaybackAction
    data class ToggleQueueSheet(val visible: Boolean) : PlaybackAction
}

data class LocalUiState(
    val dragPositionMs: Long? = null,
    val isQueueSheetVisible: Boolean = false,
)
