package com.dharmendar.waveethemusicplayer.ui.screens.nowplaying

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.domain.model.Audio

@Immutable
data class NowPlayingUiState(
    val currentSong: Audio? = null,
    val albumTitle: String = "Hurry Up, We're Dreaming",
    val isFavorite: Boolean = false,
    val audioQualityTag: String = "• FLAC • 24-bit / 96kHz • Lossless",
)

sealed interface NowPlayingAction {
    data object OnCollapseClick : NowPlayingAction
    data object OnQueueClick : NowPlayingAction
    data object OnToggleFavorite : NowPlayingAction
}

sealed interface NowPlayingEvent {
    data object Collapse : NowPlayingEvent
    data object OpenQueue : NowPlayingEvent
    data class ShowToast(val message: String) : NowPlayingEvent
}
