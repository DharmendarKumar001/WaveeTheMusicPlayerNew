package com.dharmendar.waveethemusicplayer.ui.screens.queue

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.domain.model.Audio

@Immutable
data class QueueUiState(
    val upNextSongs: List<Audio> = emptyList(),
    val sourcePlaylistTitle: String = "Synthwave Mix",
    val isFavorite: Boolean = false,
    val isAutoplayEnabled: Boolean = true,
    val qualityTag: String = "Lossless 24-bit"
) {
    val upNextCount: Int get() = upNextSongs.size

    val upNextDurationFormatted: String
        get() {
            val totalSeconds = upNextSongs.sumOf { it.durationMs } / 1000
            val minutes = totalSeconds / 60
            val hours = minutes / 60
            val remainingMinutes = minutes % 60
            return when {
                hours > 0 -> "${hours}h ${remainingMinutes}m"
                minutes > 0 -> "$minutes min"
                else -> "$totalSeconds sec"
            }
        }
}

sealed interface QueueAction {
    data object OnDismiss : QueueAction
    data object OnMoreOptions : QueueAction
    data object OnToggleFavorite : QueueAction
    data class OnToggleAutoplay(val enabled: Boolean) : QueueAction
    data class OnMoveSong(val from: Int, val to: Int) : QueueAction
    data class OnRemoveSong(val index: Int) : QueueAction
    data class OnPlaySongAt(val index: Int) : QueueAction
    data object OnShuffleQueue : QueueAction
    data object OnClearQueue : QueueAction
}

sealed interface QueueEvent {
    data object Dismiss : QueueEvent
    data class ShowToast(val message: String) : QueueEvent
}
