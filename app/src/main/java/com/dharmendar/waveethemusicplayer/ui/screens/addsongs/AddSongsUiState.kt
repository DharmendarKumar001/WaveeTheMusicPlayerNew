package com.dharmendar.waveethemusicplayer.ui.screens.addsongs

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.model.PlaylistDetailUi

enum class AddSongsFilter {
    ALL_TRACKS,
    RECENTLY_ADDED,
    FAVORITES,
    ALBUMS,
    ARTISTS,
    DOWNLOADS
}

sealed interface AddSongsUiState {
    data object Loading : AddSongsUiState

    @Immutable
    data class Content(
        val playlist: PlaylistDetailUi? = null,
        val allSongs: List<Audio> = emptyList(),
        val filteredSongs: List<Audio> = emptyList(),
        val existingSongIds: Set<Long> = emptySet(),
        val selectedSongIds: Set<Long> = emptySet(),
        val searchQuery: String = "",
        val selectedFilter: AddSongsFilter = AddSongsFilter.ALL_TRACKS,
        val isEmptyDevice: Boolean = false
    ) : AddSongsUiState {
        val selectedCount: Int get() = selectedSongIds.size

        val selectedDurationFormatted: String get() {
            val selectedSongs = allSongs.filter { selectedSongIds.contains(it.id) }
            val totalSeconds = selectedSongs.sumOf { it.durationMs } / 1000
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            return if (minutes > 0) {
                "$minutes mins $seconds secs"
            } else {
                "$seconds secs"
            }
        }
    }

    @Immutable
    data class Error(val message: String) : AddSongsUiState
}

sealed interface AddSongsAction {
    data class OnSearchQueryChange(val query: String) : AddSongsAction
    data object OnClearSearch : AddSongsAction
    data class OnFilterSelect(val filter: AddSongsFilter) : AddSongsAction
    data class OnToggleSongSelection(val song: Audio) : AddSongsAction
    data object OnClearSelection : AddSongsAction
    data object OnAddSelectedSongs : AddSongsAction
    data class OnAlphabetLetterClick(val letter: Char) : AddSongsAction
    data object OnScanAudioClick : AddSongsAction
    data object OnSelectStorageFolderClick : AddSongsAction
    data object OnDismiss : AddSongsAction
    data object OnProfileClick : AddSongsAction
}

sealed interface AddSongsEvent {
    data class SongsAdded(val count: Int, val songIds: List<Long>, val message: String = "") : AddSongsEvent
    data class ShowToast(val message: String) : AddSongsEvent
    data object Dismiss : AddSongsEvent
}
