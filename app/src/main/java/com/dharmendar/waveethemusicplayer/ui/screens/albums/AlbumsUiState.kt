package com.dharmendar.waveethemusicplayer.ui.screens.albums

import androidx.compose.runtime.Immutable
import com.dharmendar.waveethemusicplayer.domain.model.SortOrder
import com.dharmendar.waveethemusicplayer.ui.screens.albums.model.AlbumUi

sealed interface AlbumsUiState {
    data object Loading : AlbumsUiState

    @Immutable
    data class Content(
        val albums: List<AlbumUi>,
        val totalAlbumCount: Int = 38
    ) : AlbumsUiState

    data object Empty : AlbumsUiState

    @Immutable
    data class Error(val message: String) : AlbumsUiState
}

sealed interface AlbumsAction {
    data class OnAlbumClick(val album: AlbumUi) : AlbumsAction
    data object OnSortClick : AlbumsAction
    data class OnSortSelectClick(val sortOrder: SortOrder) : AlbumsAction
    data object OnSearchClick : AlbumsAction
    data object OnSettingsClick : AlbumsAction
    data class OnCategoryTabClick(val index: Int) : AlbumsAction
    data object OnMiniPlayerClick : AlbumsAction
    data object OnRetryClick : AlbumsAction
}

sealed interface AlbumsEvent {
    data class ShowToast(val message: String) : AlbumsEvent
    data class NavigateTo(val route: String) : AlbumsEvent
    data class NavigateToAlbumDetail(val albumId: String) : AlbumsEvent
}
