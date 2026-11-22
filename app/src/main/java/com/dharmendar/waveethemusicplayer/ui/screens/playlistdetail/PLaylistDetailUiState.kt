package com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.model.PlaylistDetailUi

sealed interface PlaylistDetailUiState {
    data object Loading : PlaylistDetailUiState

    @Immutable
    data class Content(
        val playlist: PlaylistDetailUi,
        val songs: List<Audio> = emptyList(),
        val isFavorite: Boolean = false,
        val totalDurationFormatted: String = "",
        val isEditMode: Boolean = false,
        val editableTitle: String = "",
        val quickAddSongs: List<Audio> = emptyList(),
        val selectedSongForOptions: Audio? = null
    ) : PlaylistDetailUiState

    data object Empty : PlaylistDetailUiState

    @Immutable
    data class Error(val message: String) : PlaylistDetailUiState
}

sealed interface PlaylistDetailAction {
    data class OnSongClick(val song: Audio) : PlaylistDetailAction
    data class OnSongOptionsClick(val song: Audio) : PlaylistDetailAction
    data object OnDismissSongOptions : PlaylistDetailAction
    data object OnPlayAllClick : PlaylistDetailAction
    data object OnShuffleClick : PlaylistDetailAction
    data object OnToggleFavoriteClick : PlaylistDetailAction
    data object OnBackClick : PlaylistDetailAction
    data object OnMoreOptionsClick : PlaylistDetailAction
    data object OnProfileClick : PlaylistDetailAction
    data object OnSortClick : PlaylistDetailAction
    data class OnSortSelect(val selectedSort: SortOrder) : PlaylistDetailAction
    data object OnMiniPlayerClick : PlaylistDetailAction
    data object OnRetryClick : PlaylistDetailAction

    // Edit Mode Actions
    data object OnEnterEditMode : PlaylistDetailAction
    data object OnExitEditMode : PlaylistDetailAction
    data class OnPlaylistNameChange(val newName: String) : PlaylistDetailAction
    data object OnSavePlaylistName : PlaylistDetailAction
    data class OnRemoveSongFromPlaylist(val song: Audio) : PlaylistDetailAction
    data object OnDeletePlaylistClick : PlaylistDetailAction

    // Empty View Actions
    data object OnAddSongsClick : PlaylistDetailAction
    data class OnQuickAddSong(val song: Audio) : PlaylistDetailAction
    data object OnScanAudioClick : PlaylistDetailAction

    // Bottom Sheet Actions
    data class OnPlayNextClick(val song: Audio) : PlaylistDetailAction
    data class OnAddToQueueClick(val song: Audio) : PlaylistDetailAction
    data class OnAddToOtherPlaylistClick(val song: Audio) : PlaylistDetailAction
    data class OnSongInfoClick(val song: Audio) : PlaylistDetailAction
    data class OnSetAsRingtoneClick(val song: Audio) : PlaylistDetailAction
    data class OnShareSongClick(val song: Audio) : PlaylistDetailAction
}

sealed interface PlaylistDetailEvent {
    data class ShowToast(val message: String) : PlaylistDetailEvent
    data object NavigateBack : PlaylistDetailEvent
    data class NavigateTo(val route: String) : PlaylistDetailEvent
    data class NavigateToAddSongs(val playlistId: Int) : PlaylistDetailEvent
}
