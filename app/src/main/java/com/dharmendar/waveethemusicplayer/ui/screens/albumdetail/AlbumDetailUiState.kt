package com.dharmendar.waveethemusicplayer.ui.screens.albumdetail

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.domain.model.Audio
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.ui.screens.albums.model.AlbumUi

sealed interface AlbumDetailUiState {
    data object Loading : AlbumDetailUiState

    @Immutable
    data class Content(
        val album: AlbumUi,
        val songs: List<Audio>,
        val isFavorite: Boolean = false,
        val isSavedToLibrary: Boolean = true,
        val totalDurationFormatted: String = "0 min"
    ) : AlbumDetailUiState

    data object Empty : AlbumDetailUiState

    @Immutable
    data class Error(val message: String) : AlbumDetailUiState
}

sealed interface AlbumDetailAction {
    data class OnSongClick(val song: Audio) : AlbumDetailAction
    data class OnSongOptionsClick(val song: Audio) : AlbumDetailAction
    data object OnPlayAllClick : AlbumDetailAction
    data object OnShuffleClick : AlbumDetailAction
    data object OnToggleFavoriteClick : AlbumDetailAction
    data object OnToggleLibraryClick : AlbumDetailAction
    data object OnBackClick : AlbumDetailAction
    data object OnMoreOptionsClick : AlbumDetailAction
    data object OnProfileClick : AlbumDetailAction
    data object OnSortClick : AlbumDetailAction
    data class OnSortSelect(val selectedSort: SortOrder) : AlbumDetailAction
    data object OnMiniPlayerClick : AlbumDetailAction
    data object OnRetryClick : AlbumDetailAction
}

sealed interface AlbumDetailEvent {
    data class ShowToast(val message: String) : AlbumDetailEvent
    data object NavigateBack : AlbumDetailEvent
    data class NavigateTo(val route: String) : AlbumDetailEvent
}
