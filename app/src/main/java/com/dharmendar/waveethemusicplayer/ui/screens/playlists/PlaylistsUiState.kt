package com.dharmendar.waveethemusicplayer.ui.screens.playlists

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.data.local.room.playlist.PlaylistEntity
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.ui.screens.playlistdetail.PlaylistDetailEvent
import com.dharmendar.waveethemusicplayer.ui.screens.playlists.model.PlaylistUi

sealed interface PlaylistsUiState {
    data object Loading : PlaylistsUiState

    @Immutable
    data class Content(
        val playlists: List<PlaylistUi>,
//        val songs: List<Audio>,
        val totalPlaylistCount: Int = 14,
        val syncErrorsCount: Int = 12
    ) : PlaylistsUiState

    data object Empty : PlaylistsUiState

    @Immutable
    data class Error(val message: String) : PlaylistsUiState
}

sealed interface PlaylistsAction {
    data class OnPlaylistClick(val playlist: PlaylistUi) : PlaylistsAction
    data class OnPlayPlaylistClick(val playlist: PlaylistUi) : PlaylistsAction
    data class OnPlaylistOptionsClick(val playlist: PlaylistUi) : PlaylistsAction
    data object ShowHideCreatePlaylistDialog : PlaylistsAction
    data class OnPlaylistNewValue(val playlistName: String) : PlaylistsAction
    data class OnCreateNewPlaylistClick(val playlistName: String) : PlaylistsAction
    data object OnSortClick : PlaylistsAction
    data class OnSortOrderSelect(val selectSortOrder: SortOrder) : PlaylistsAction
    data object OnFolderAutoSyncClick : PlaylistsAction
    data object OnSearchClick : PlaylistsAction
    data object OnSettingsClick : PlaylistsAction
    data class OnCategoryTabClick(val index: Int) : PlaylistsAction
    data object OnMiniPlayerClick : PlaylistsAction
    data object OnRetryClick : PlaylistsAction
}

sealed interface PlaylistsEvent {
    data class ShowToast(val message: String) : PlaylistsEvent
    data class NavigateTo(val route: String) : PlaylistsEvent
    data class NavigateToPlaylistDetail(val playlistId: Int) : PlaylistsEvent
}
